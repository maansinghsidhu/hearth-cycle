package com.northfield.hearthcycle.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.hearthCycleDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "hearthcycle_prefs",
)

data class UserPreferences(
    val activePropertyId: String = SeedCatalog.DEFAULT_PROPERTY_ID,
    val notificationsEnabled: Boolean = true,
    val dynamicColorEnabled: Boolean = false,
    val debugProPreview: Boolean = false,
    val signedInUid: String? = null,
    val signedInEmail: String? = null,
    val lastSyncEpochMs: Long? = null,
)

class PreferencesRepository(
    context: Context,
) {
    private val dataStore = context.applicationContext.hearthCycleDataStore

    private object Keys {
        val ACTIVE_PROPERTY_ID = stringPreferencesKey("active_property_id")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val SIGNED_IN_UID = stringPreferencesKey("signed_in_uid")
        val SIGNED_IN_EMAIL = stringPreferencesKey("signed_in_email")
        val LAST_SYNC_EPOCH_MS = longPreferencesKey("last_sync_epoch_ms")
    }

    val preferencesFlow: Flow<UserPreferences> =
        dataStore.data.map { prefs ->
            UserPreferences(
                activePropertyId = prefs[Keys.ACTIVE_PROPERTY_ID] ?: SeedCatalog.DEFAULT_PROPERTY_ID,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR_ENABLED] ?: false,
                debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
                signedInUid = prefs[Keys.SIGNED_IN_UID],
                signedInEmail = prefs[Keys.SIGNED_IN_EMAIL],
                lastSyncEpochMs = prefs[Keys.LAST_SYNC_EPOCH_MS],
            )
        }

    suspend fun snapshot(): UserPreferences =
        withContext(Dispatchers.IO) {
            preferencesFlow.first()
        }

    suspend fun setActivePropertyId(propertyId: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.ACTIVE_PROPERTY_ID] = propertyId }
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DYNAMIC_COLOR_ENABLED] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setCloudAccount(
        uid: String?,
        email: String?,
    ) {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                if (uid == null) {
                    prefs.remove(Keys.SIGNED_IN_UID)
                } else {
                    prefs[Keys.SIGNED_IN_UID] = uid
                }
                if (email == null) {
                    prefs.remove(Keys.SIGNED_IN_EMAIL)
                } else {
                    prefs[Keys.SIGNED_IN_EMAIL] = email
                }
            }
        }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.LAST_SYNC_EPOCH_MS] = epochMs }
        }
    }
}
