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

/** The app's visual identity — each is a full palette + gradient + motif + motion flavour. */
enum class AppIdentity { VELOCITY, SHOWROOM, ELECTRIC }

/** The city prices are shown for. `chosen` is false until the user/location sets it. */
data class SelectedCity(
    val name: String = "",
    val state: String = "",
    val chosen: Boolean = false,
) {
    val isSet: Boolean get() = name.isNotBlank()
}

/** User theme choices — applied app-wide and persisted. */
data class ThemeSettings(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val dynamic: Boolean = true,   // Material You (Android 12+); unused in the Noir system
    val amoled: Boolean = false,   // true-black dark surfaces
    val seedColor: Int = DEFAULT_SEED,
    val reducedMotion: Boolean = false, // disable ambient glow / reveals / press springs
    val identity: AppIdentity = AppIdentity.VELOCITY, // primary visual style
    val customAccent: Boolean = false, // when true, seedColor overrides the identity's accent
) {
    companion object {
        const val DEFAULT_SEED: Int = 0xFFFF4D3D.toInt() // Velocity accent (red-orange)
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
        val REDUCED_MOTION = booleanPreferencesKey("theme_reduced_motion")
        val IDENTITY = stringPreferencesKey("theme_identity")
        val CUSTOM_ACCENT = booleanPreferencesKey("theme_custom_accent")
        val CITY_NAME = stringPreferencesKey("city_name")
        val CITY_STATE = stringPreferencesKey("city_state")
        val CITY_CHOSEN = booleanPreferencesKey("city_chosen")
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
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            identity = p[Keys.IDENTITY]?.let { runCatching { AppIdentity.valueOf(it) }.getOrNull() } ?: AppIdentity.VELOCITY,
            customAccent = p[Keys.CUSTOM_ACCENT] ?: false,
        )
    }

    suspend fun setTheme(settings: ThemeSettings) {
        context.dataStore.edit { p ->
            p[Keys.THEME_MODE] = settings.mode.name
            p[Keys.DYNAMIC] = settings.dynamic
            p[Keys.AMOLED] = settings.amoled
            p[Keys.SEED] = settings.seedColor
            p[Keys.REDUCED_MOTION] = settings.reducedMotion
            p[Keys.IDENTITY] = settings.identity.name
            p[Keys.CUSTOM_ACCENT] = settings.customAccent
        }
    }

    // --- Selected city ------------------------------------------------------

    val city: Flow<SelectedCity> = context.dataStore.data.map { p ->
        SelectedCity(
            name = p[Keys.CITY_NAME] ?: "",
            state = p[Keys.CITY_STATE] ?: "",
            chosen = p[Keys.CITY_CHOSEN] ?: false,
        )
    }

    suspend fun citySnapshot(): SelectedCity = city.first()

    suspend fun setCity(name: String, state: String) {
        context.dataStore.edit { p ->
            p[Keys.CITY_NAME] = name
            p[Keys.CITY_STATE] = state
            p[Keys.CITY_CHOSEN] = true
        }
    }

    // --- Notifier baselines (last on-road price we alerted on, per bike) -----

    suspend fun lastSeen(bikeId: String): Int? =
        context.dataStore.data.map { it[Keys.seen(bikeId)] }.first()

    suspend fun setLastSeen(bikeId: String, onRoad: Int) {
        context.dataStore.edit { it[Keys.seen(bikeId)] = onRoad }
    }
}
