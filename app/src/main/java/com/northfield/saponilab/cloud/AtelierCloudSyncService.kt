package com.northfield.saponilab.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.saponilab.BuildConfig
import com.northfield.saponilab.data.local.AtelierPreferences
import com.northfield.saponilab.data.local.SavedBatchEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await

data class CloudSyncState(
    val isFirebaseReady: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String = "Offline-first local vault · Cloud sync optional",
)

/**
 * Optional Google Credential Manager + Identity Platform tenant-scoped FirebaseAuth +
 * Named Cloud Firestore sync service (`saponi-lab`). Never blocks cold start or offline usage.
 */
class AtelierCloudSyncService(private val context: Context) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    init {
        refreshAuthSnapshot()
    }

    fun refreshAuthSnapshot() {
        val ready = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (!ready) {
            _state.update {
                it.copy(
                    isFirebaseReady = false,
                    statusMessage = "Local preview mode (Firebase unprovisioned in this build)",
                )
            }
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        _state.update {
            it.copy(
                isFirebaseReady = true,
                signedInEmail = user?.email,
                signedInUid = user?.uid,
                statusMessage = if (user != null) {
                    "Synced to tenant ${BuildConfig.FIREBASE_TENANT_ID} (${user.email ?: user.uid})"
                } else {
                    "Ready for optional Google Sign-In (${BuildConfig.FIRESTORE_DATABASE_ID})"
                },
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> {
        val ready = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (!ready) {
            return Result.failure(IllegalStateException("Firebase is not configured in this build."))
        }
        val webClientResId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        val serverClientId = if (webClientResId != 0) appContext.getString(webClientResId) else ""
        if (serverClientId.isBlank()) {
            val msg = "Google Web OAuth client ID is not yet configured in google-services.json."
            _state.update { it.copy(statusMessage = msg) }
            return Result.failure(IllegalStateException(msg))
        }

        return runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val googleIdCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val authCred = GoogleAuthProvider.getCredential(googleIdCred.idToken, null)
            val auth = getTenantAuth() ?: error("FirebaseAuth unavailable")
            val authResult = auth.signInWithCredential(authCred).await()
            val uid = authResult.user?.uid ?: error("Missing signed-in UID")
            refreshAuthSnapshot()
            uid
        }.onFailure { err ->
            _state.update { it.copy(statusMessage = "Sign-in paused: ${err.message ?: "cancelled"}") }
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        refreshAuthSnapshot()
    }

    suspend fun pushBatchesAndPreferences(
        batches: List<SavedBatchEntity>,
        prefs: AtelierPreferences,
    ): Result<Int> {
        val ready = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (!ready) {
            return Result.failure(IllegalStateException("Cloud sync unavailable without google-services.json."))
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        if (user == null) {
            _state.update { it.copy(statusMessage = "Sign in with Google first to sync batches to Firestore.") }
            return Result.failure(IllegalStateException("Not signed in"))
        }

        _state.update { it.copy(isSyncing = true, statusMessage = "Syncing ${batches.size} formulations...") }
        return runCatching {
            val db = FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
            val userRoot = db.collection("users").document(user.uid)

            userRoot.collection("preferences").document("studio")
                .set(
                    mapOf(
                        "studioName" to prefs.studioName,
                        "massUnit" to prefs.massUnit.name,
                        "tempUnit" to prefs.tempUnit.name,
                        "updatedAtEpochMs" to System.currentTimeMillis(),
                    ),
                    SetOptions.merge(),
                ).await()

            val itemsCollection = userRoot
                .collection("records")
                .document("soap_candle_batches")
                .collection("items")

            batches.forEach { batch ->
                itemsCollection.document(batch.id)
                    .set(
                        mapOf(
                            "id" to batch.id,
                            "title" to batch.title,
                            "mode" to batch.mode,
                            "primarySummary" to batch.primarySummary,
                            "totalBatchGrams" to batch.totalBatchGrams,
                            "lyeOrWaxGrams" to batch.lyeOrWaxGrams,
                            "waterOrFragranceGrams" to batch.waterOrFragranceGrams,
                            "superfatOrLoadPct" to batch.superfatOrLoadPct,
                            "unitCount" to batch.unitCount,
                            "unitCogs" to batch.unitCogs,
                            "cureStartEpochMs" to batch.cureStartEpochMs,
                            "cureDays" to batch.cureDays,
                            "notes" to batch.notes,
                            "inciCsv" to batch.inciCsv,
                            "updatedAtEpochMs" to batch.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = "Synced ${batches.size} batches to ${BuildConfig.FIRESTORE_DATABASE_ID}",
                )
            }
            batches.size
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = "Cloud sync error: ${err.message ?: "offline"}",
                )
            }
        }
    }

    private fun getTenantAuth(): FirebaseAuth? = runCatching {
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()
}
