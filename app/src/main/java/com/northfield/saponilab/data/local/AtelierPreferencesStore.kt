package com.northfield.saponilab.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.saponilab.domain.model.MassUnit
import com.northfield.saponilab.domain.model.TempUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.atelierDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "saponilab_atelier_prefs",
)

data class AtelierPreferences(
    val massUnit: MassUnit = MassUnit.GRAMS,
    val tempUnit: TempUnit = TempUnit.CELSIUS,
    val dynamicColorEnabled: Boolean = false,
    val debugProPreviewEnabled: Boolean = false,
    val studioName: String = "Northfield Botanical Studio",
    val currencySymbol: String = "$",
    val lastSyncedEpochMs: Long = 0L,
)

class AtelierPreferencesStore(private val context: Context) {
    private object Keys {
        val MASS_UNIT = stringPreferencesKey("mass_unit")
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val STUDIO_NAME = stringPreferencesKey("studio_name")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val LAST_SYNCED_MS = longPreferencesKey("last_synced_ms")
    }

    val preferencesFlow: Flow<AtelierPreferences> = context.atelierDataStore.data.map { prefs ->
        AtelierPreferences(
            massUnit = prefs[Keys.MASS_UNIT]?.let { runCatching { MassUnit.valueOf(it) }.getOrNull() }
                ?: MassUnit.GRAMS,
            tempUnit = prefs[Keys.TEMP_UNIT]?.let { runCatching { TempUnit.valueOf(it) }.getOrNull() }
                ?: TempUnit.CELSIUS,
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            debugProPreviewEnabled = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            studioName = prefs[Keys.STUDIO_NAME]?.takeIf { it.isNotBlank() }
                ?: "Northfield Botanical Studio",
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL]?.takeIf { it.isNotBlank() } ?: "$",
            lastSyncedEpochMs = prefs[Keys.LAST_SYNCED_MS] ?: 0L,
        )
    }

    suspend fun getSnapshot(): AtelierPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setMassUnit(unit: MassUnit) {
        withContext(Dispatchers.IO) {
            context.atelierDataStore.edit { it[Keys.MASS_UNIT] = unit.name }
        }
    }

    suspend fun setTempUnit(unit: TempUnit) {
        withContext(Dispatchers.IO) {
            context.atelierDataStore.edit { it[Keys.TEMP_UNIT] = unit.name }
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.atelierDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.atelierDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setStudioName(name: String) {
        withContext(Dispatchers.IO) {
            context.atelierDataStore.edit {
                it[Keys.STUDIO_NAME] = name.trim().take(80).ifBlank { "Northfield Botanical Studio" }
            }
        }
    }

    suspend fun setLastSyncedEpochMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.atelierDataStore.edit { it[Keys.LAST_SYNCED_MS] = epochMs }
        }
    }
}
