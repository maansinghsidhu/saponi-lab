package com.northfield.saponilab.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.saponilab.BuildConfig
import com.northfield.saponilab.data.local.AtelierPreferencesStore
import com.northfield.saponilab.domain.model.AppTier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProOfferDisplay(
    val productId: String,
    val title: String,
    val subtitle: String,
    val formattedPrice: String,
    val isBestValue: Boolean = false,
    val isSubscription: Boolean = true,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val activeProductId: String? = null,
    val pendingPurchase: Boolean = false,
    val billingConnected: Boolean = false,
    val debugProPreviewEnabled: Boolean = false,
    val offers: List<ProOfferDisplay> = defaultFallbackOffers(),
    val statusMessage: String = "Free Forever Studio · Local unlimited batches",
) {
    companion object {
        const val PRODUCT_MONTHLY = "saponilab_pro_monthly"
        const val PRODUCT_YEARLY = "saponilab_pro_yearly"
        const val PRODUCT_LIFETIME = "saponilab_pro_lifetime"

        fun defaultFallbackOffers(): List<ProOfferDisplay> = listOf(
            ProOfferDisplay(
                productId = PRODUCT_YEARLY,
                title = "Atelier Pro Annual",
                subtitle = "Gemini SDS/IFRA scanner, INCI PDFs & cloud backup",
                formattedPrice = "$24.99/yr",
                isBestValue = true,
                isSubscription = true,
            ),
            ProOfferDisplay(
                productId = PRODUCT_MONTHLY,
                title = "Atelier Pro Monthly",
                subtitle = "Flexible month-to-month studio pass",
                formattedPrice = "$3.99/mo",
                isBestValue = false,
                isSubscription = true,
            ),
            ProOfferDisplay(
                productId = PRODUCT_LIFETIME,
                title = "Atelier Pro Lifetime",
                subtitle = "One-time perpetual license unlock",
                formattedPrice = "$49.99",
                isBestValue = false,
                isSubscription = false,
            ),
        )
    }
}

/**
 * Play Billing Library v8.0.0 entitlement controller with ON_RESUME purchase reconciliation,
 * pending-purchase safety, Restore Purchases, and Debug-only Pro Preview fallback.
 */
class BillingEntitlementRepository(
    context: Context,
    private val prefsStore: AtelierPreferencesStore,
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(EntitlementState())
    val state: StateFlow<EntitlementState> = _state.asStateFlow()

    private var hasPlayPurchase: Boolean = false
    private var activePlayProductId: String? = null
    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchaseList(purchases.orEmpty(), fromUserAction = true)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled — Free tier remains active.") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = "Play Billing unavailable (${result.debugMessage.ifBlank { "offline" }}).")
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    init {
        scope.launch {
            prefsStore.preferencesFlow.collect { prefs ->
                val debugEnabled = BuildConfig.DEBUG && prefs.debugProPreviewEnabled
                recomputeTier(debugEnabled = debugEnabled)
            }
        }
        connectIfPossible()
    }

    fun onResumeRefresh() {
        if (!billingClient.isReady) {
            connectIfPossible()
        } else {
            queryActivePurchases()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            _state.update { it.copy(statusMessage = "Reconnecting to Google Play Billing...") }
            connectIfPossible()
            return
        }
        queryActivePurchases(userRequested = true)
    }

    fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        scope.launch {
            prefsStore.setDebugProPreview(enabled)
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsMap[productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = if (BuildConfig.DEBUG) {
                        "Play Store catalog offline in debug — use Debug Pro Preview below to test Pro features."
                    } else {
                        "Google Play Store is currently unreachable. Check network and retry."
                    },
                )
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    private fun connectIfPossible() {
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(billingConnected = true) }
                            queryCatalog()
                            queryActivePurchases()
                        } else {
                            _state.update {
                                it.copy(
                                    billingConnected = false,
                                    statusMessage = "Offline mode · Free unlimited local workspace active",
                                )
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(billingConnected = false) }
                    }
                },
            )
        }
    }

    private fun queryCatalog() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(EntitlementState.PRODUCT_YEARLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(EntitlementState.PRODUCT_MONTHLY)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                ),
            )
            .build()

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(EntitlementState.PRODUCT_LIFETIME)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()

        billingClient.queryProductDetailsAsync(subsParams) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                refreshOffersFromCatalog()
            }
        }
        billingClient.queryProductDetailsAsync(inAppParams) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                detailsResult.productDetailsList.forEach { productDetailsMap[it.productId] = it }
                refreshOffersFromCatalog()
            }
        }
    }

    private fun refreshOffersFromCatalog() {
        val updated = EntitlementState.defaultFallbackOffers().map { fallback ->
            val live = productDetailsMap[fallback.productId] ?: return@map fallback
            val price = if (live.productType == BillingClient.ProductType.SUBS) {
                live.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
            } else {
                live.oneTimePurchaseOfferDetails?.formattedPrice
            }
            if (price.isNullOrBlank()) fallback else fallback.copy(formattedPrice = price)
        }
        _state.update { it.copy(offers = updated) }
    }

    private fun queryActivePurchases(userRequested: Boolean = false) {
        val collected = mutableListOf<Purchase>()
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        ) { subsResult, subsPurchases ->
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(),
            ) { inAppResult, inAppPurchases ->
                val bothSucceeded = subsResult.responseCode == BillingClient.BillingResponseCode.OK &&
                    inAppResult.responseCode == BillingClient.BillingResponseCode.OK
                if (bothSucceeded) {
                    collected += subsPurchases
                    collected += inAppPurchases
                    handlePurchaseList(collected, fromUserAction = userRequested)
                } else if (userRequested) {
                    _state.update {
                        it.copy(statusMessage = "Unable to verify Play purchases right now; keeping current status.")
                    }
                }
            }
        }
    }

    private fun handlePurchaseList(purchases: List<Purchase>, fromUserAction: Boolean) {
        val purchasedItems = purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val purchased = purchasedItems.firstOrNull()
        val pending = purchases.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        if (purchased != null) {
            hasPlayPurchase = true
            activePlayProductId = purchased.products.firstOrNull()
            purchasedItems.filter { !it.isAcknowledged }.forEach { item ->
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(item.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { }
            }
        } else {
            hasPlayPurchase = false
            activePlayProductId = null
        }

        val currentDebug = _state.value.debugProPreviewEnabled
        recomputeTier(debugEnabled = currentDebug, pendingPurchase = pending)
        if (fromUserAction && purchased == null && !pending) {
            _state.update { it.copy(statusMessage = "No active Play purchases found for this account.") }
        }
    }

    private fun recomputeTier(
        debugEnabled: Boolean,
        pendingPurchase: Boolean = _state.value.pendingPurchase,
    ) {
        val effectivePro = hasPlayPurchase || debugEnabled
        val tier = if (effectivePro) AppTier.PRO else AppTier.FREE
        val msg = when {
            hasPlayPurchase -> "Atelier Pro active via Google Play (${activePlayProductId ?: "verified"})"
            debugEnabled -> "Debug Pro Preview Active (QA Sandbox)"
            pendingPurchase -> "Payment pending confirmation — Pro unlocks once settled."
            else -> "Free Forever Studio · Local unlimited batches"
        }
        _state.update {
            it.copy(
                tier = tier,
                activeProductId = activePlayProductId ?: if (debugEnabled) "debug_pro_preview" else null,
                pendingPurchase = pendingPurchase,
                debugProPreviewEnabled = debugEnabled,
                statusMessage = msg,
            )
        }
    }
}
