package com.bikeprice.tracker.data

import android.content.Context
import com.bikeprice.tracker.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/**
 * The single source ViewModels talk to. Wraps the API + local prefs and adds a
 * little in-memory caching for rarely-changing filter lists and the geo config.
 */
class Repository(
    val api: BikeApi,
    val prefs: PrefsStore,
    private val appContext: Context,
) {
    private val brandsCache = mutableMapOf<String, List<String>>()
    private val segmentsCache = mutableMapOf<String, List<String>>()
    private var geoCache: GeoConfig? = null
    private val geoMutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true }

    val favourites: Flow<Set<String>> = prefs.favourites
    val theme: Flow<ThemeSettings> = prefs.theme
    val city: Flow<SelectedCity> = prefs.city

    suspend fun setTheme(settings: ThemeSettings) = prefs.setTheme(settings)
    suspend fun toggleFavourite(bikeId: String) = prefs.toggleFavourite(bikeId)
    suspend fun setCity(name: String, state: String) = prefs.setCity(name, state)
    suspend fun citySnapshot(): SelectedCity = prefs.citySnapshot()

    suspend fun catalog(
        q: String? = null,
        brand: String? = null,
        segment: String? = null,
        min: Int? = null,
        max: Int? = null,
        sort: SortOrder = SortOrder.POPULARITY,
        page: Int = 1,
        type: String? = null,
    ): CatalogPage = api.catalog(q, brand, segment, min, max, sort, page, type = type)

    suspend fun brands(type: String? = null): List<String> =
        brandsCache[type ?: "all"] ?: api.brands(type).also { brandsCache[type ?: "all"] = it }
    suspend fun segments(type: String? = null): List<String> =
        segmentsCache[type ?: "all"] ?: api.segments(type).also { segmentsCache[type ?: "all"] = it }

    suspend fun latest(): List<LatestPrice> = api.latest()
    suspend fun bike(id: String): Bike = api.bike(id)
    suspend fun history(id: String, city: String? = null, variant: String? = null): HistoryResponse =
        api.history(id, city, variant)

    suspend fun compare(ids: List<String>, city: String? = null): CompareResponse = api.compare(ids, city)
    suspend fun track(bikeId: String, variant: String? = null, city: String? = null): TrackResponse =
        api.track(bikeId, variant, city)

    // --- Geo / on-road estimation ------------------------------------------

    /** Fetches the geo config once (network), falling back to the bundled copy. */
    suspend fun geo(): GeoConfig = geoCache ?: geoMutex.withLock {
        geoCache ?: (runCatching { api.geo() }.getOrNull() ?: loadFallbackGeo()).also { geoCache = it }
    }

    private fun loadFallbackGeo(): GeoConfig {
        val raw = appContext.resources.openRawResource(R.raw.geo_fallback)
            .bufferedReader().use { it.readText() }
        return json.decodeFromString(raw)
    }

    /** Indicative on-road for a vehicle in a given state, or null if ex-showroom is unknown. */
    suspend fun estimate(exShowroom: Int?, state: String, type: String = "bike"): Int? =
        exShowroom?.let { estimateOnRoad(it, state, geo(), type) }
}
