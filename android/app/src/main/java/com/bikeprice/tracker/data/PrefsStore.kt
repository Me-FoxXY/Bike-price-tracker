package com.bikeprice.tracker.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bikeprice")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** User theme choices — applied app-wide and persisted. */
data class ThemeSettings(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val dynamic: Boolean = true,   // Material You (Android 12+)
    val amoled: Boolean = false,   // true-black dark surfaces
    val seedColor: Int = DEFAULT_SEED,
) {
    companion object {
        const val DEFAULT_SEED: Int = 0xFF2563EB.toInt() // a confident blue
    }
}

/** Single DataStore wrapper for favourites, theme, and the notifier's baselines. */
class PrefsStore(private val context: Context) {

    private object Keys {
        val FAVOURITES = stringSetPreferencesKey("favourites")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC = booleanPreferencesKey("theme_dynamic")
        val AMOLED = booleanPreferencesKey("theme_amoled")
        val SEED = intPreferencesKey("theme_seed")
        fun seen(bikeId: String) = intPreferencesKey("seen_$bikeId")
    }

    // --- Favourites ---------------------------------------------------------

    val favourites: Flow<Set<String>> = context.dataStore.data.map { it[Keys.FAVOURITES] ?: emptySet() }

    suspend fun toggleFavourite(bikeId: String) {
        context.dataStore.edit { prefs ->
            val cur = prefs[Keys.FAVOURITES] ?: emptySet()
            prefs[Keys.FAVOURITES] = if (bikeId in cur) cur - bikeId else cur + bikeId
        }
    }

    suspend fun favouritesSnapshot(): Set<String> = favourites.first()

    // --- Theme --------------------------------------------------------------

    val theme: Flow<ThemeSettings> = context.dataStore.data.map { p ->
        ThemeSettings(
            mode = p[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            dynamic = p[Keys.DYNAMIC] ?: true,
            amoled = p[Keys.AMOLED] ?: false,
            seedColor = p[Keys.SEED] ?: ThemeSettings.DEFAULT_SEED,
        )
    }

    suspend fun setTheme(settings: ThemeSettings) {
        context.dataStore.edit { p ->
            p[Keys.THEME_MODE] = settings.mode.name
            p[Keys.DYNAMIC] = settings.dynamic
            p[Keys.AMOLED] = settings.amoled
            p[Keys.SEED] = settings.seedColor
        }
    }

    // --- Notifier baselines (last on-road price we alerted on, per bike) -----

    suspend fun lastSeen(bikeId: String): Int? =
        context.dataStore.data.map { it[Keys.seen(bikeId)] }.first()

    suspend fun setLastSeen(bikeId: String, onRoad: Int) {
        context.dataStore.edit { it[Keys.seen(bikeId)] = onRoad }
    }
}
