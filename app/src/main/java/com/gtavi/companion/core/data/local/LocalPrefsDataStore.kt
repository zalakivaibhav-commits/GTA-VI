package com.gtavi.companion.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gtavi_prefs")

@Singleton
class LocalPrefsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val store = context.dataStore

    companion object {
        private val DAILY_MODAL_SHOWN_DATE = stringPreferencesKey("daily_modal_shown_date")
        private val IS_PRO_CACHED = booleanPreferencesKey("is_pro_cached")
        private val LAST_NOTIF_TOKEN = stringPreferencesKey("last_notif_token")
        private val CACHED_USERNAME = stringPreferencesKey("cached_username")
        private val CACHED_COIN_BALANCE = stringPreferencesKey("cached_coin_balance")
    }

    /** Returns true if the daily modal has already been shown today */
    val isDailyModalShownToday: Flow<Boolean> = store.data.map { prefs ->
        val saved = prefs[DAILY_MODAL_SHOWN_DATE] ?: ""
        saved == LocalDate.now().toString()
    }

    suspend fun markDailyModalShownToday() {
        store.edit { prefs ->
            prefs[DAILY_MODAL_SHOWN_DATE] = LocalDate.now().toString()
        }
    }

    suspend fun clearDailyModalFlag() {
        store.edit { prefs ->
            prefs.remove(DAILY_MODAL_SHOWN_DATE)
        }
    }

    val isProCached: Flow<Boolean> = store.data.map { prefs ->
        prefs[IS_PRO_CACHED] ?: false
    }

    suspend fun setProCached(isPro: Boolean) {
        store.edit { prefs ->
            prefs[IS_PRO_CACHED] = isPro
        }
    }

    val cachedUsername: Flow<String> = store.data.map { prefs ->
        prefs[CACHED_USERNAME] ?: "Agent"
    }

    suspend fun setCachedUsername(name: String) {
        store.edit { prefs -> prefs[CACHED_USERNAME] = name }
    }

    val cachedCoinBalance: Flow<Long> = store.data.map { prefs ->
        prefs[CACHED_COIN_BALANCE]?.toLongOrNull() ?: 0L
    }

    suspend fun setCachedCoinBalance(balance: Long) {
        store.edit { prefs -> prefs[CACHED_COIN_BALANCE] = balance.toString() }
    }

    suspend fun saveNotifToken(token: String) {
        store.edit { prefs -> prefs[LAST_NOTIF_TOKEN] = token }
    }
}
