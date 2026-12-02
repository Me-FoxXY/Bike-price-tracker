package com.bikeprice.tracker.data

import kotlinx.coroutines.flow.Flow

/**
 * The single source ViewModels talk to. Wraps the API + local prefs and adds a
 * little in-memory caching for rarely-changing filter lists.
 */
class Repository(
    val api: BikeApi,
    val prefs: PrefsStore,
) {
    private var brandsCache: List<String>? = null
    private var segmentsCache: List<String>? = null

    val favourites: Flow<Set<String>> = prefs.favourites
    val theme: Flow<ThemeSettings> = prefs.theme

    suspend fun setTheme(settings: ThemeSettings) = prefs.setTheme(settings)
    suspend fun toggleFavourite(bikeId: String) = prefs.toggleFavourite(bikeId)

    suspend fun catalog(
        q: String? = null,
        brand: String? = null,
        segment: String? = null,
        min: Int? = null,
        max: Int? = null,
        sort: SortOrder = SortOrder.POPULARITY,
        page: Int = 1,
    ): CatalogPage = api.catalog(q, brand, segment, min, max, sort, page)

    suspend fun brands(): List<String> = brandsCache ?: api.brands().also { brandsCache = it }
    suspend fun segments(): List<String> = segmentsCache ?: api.segments().also { segmentsCache = it }

    suspend fun latest(): List<LatestPrice> = api.latest()
    suspend fun bike(id: String): Bike = api.bike(id)
    suspend fun history(id: String, city: String? = null, variant: String? = null): HistoryResponse =
        api.history(id, city, variant)

    suspend fun compare(ids: List<String>): CompareResponse = api.compare(ids)
    suspend fun track(bikeId: String, variant: String? = null, city: String? = null): TrackResponse =
        api.track(bikeId, variant, city)
}
