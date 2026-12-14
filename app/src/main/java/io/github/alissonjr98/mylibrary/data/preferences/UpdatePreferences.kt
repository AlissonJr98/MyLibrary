package io.github.alissonjr98.mylibrary.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.updateDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "update_preferences"
)

@Singleton
class UpdatePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val LAST_CHECK_MS = longPreferencesKey("last_check_ms")
        val IGNORED_TAG = stringPreferencesKey("ignored_tag")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only")
    }

    suspend fun getLastCheckMs(): Long =
        context.updateDataStore.data.map { it[Keys.LAST_CHECK_MS] ?: 0L }.first()

    suspend fun setLastCheckMs(epochMs: Long) {
        context.updateDataStore.edit { it[Keys.LAST_CHECK_MS] = epochMs }
    }

    suspend fun getIgnoredTag(): String? =
        context.updateDataStore.data.map { it[Keys.IGNORED_TAG] }.first()

    suspend fun setIgnoredTag(tag: String) {
        context.updateDataStore.edit { it[Keys.IGNORED_TAG] = tag }
    }

    suspend fun isWifiOnly(): Boolean =
        context.updateDataStore.data.map { it[Keys.WIFI_ONLY] ?: false }.first()

    suspend fun setWifiOnly(enabled: Boolean) {
        context.updateDataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    }
}
