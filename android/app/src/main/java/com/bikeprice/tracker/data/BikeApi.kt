package com.bikeprice.tracker.data

import com.bikeprice.tracker.Config
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.Cache
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

@Serializable
private data class LatestResponse(val items: List<LatestPrice> = emptyList())

/** Sort options the catalog endpoint understands. */
enum class SortOrder(val api: String, val label: String) {
    POPULARITY("popularity", "Popular"),
    PRICE_LOW("priceAsc", "Price ↑"),
    PRICE_HIGH("priceDesc", "Price ↓"),
    BRAND("brand", "Brand"),
}

/**
 * Thin typed client over the Cloudflare Worker API. OkHttp gives connection
 * pooling, gzip and an on-disk response cache; kotlinx.serialization decodes.
 */
class BikeApi(cache: Cache) {

    private val client = OkHttpClient.Builder()
        .cache(cache)
        .retryOnConnectionFailure(true)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val base = Config.API_BASE
    private val jsonMedia = "application/json".toMediaType()

    private suspend inline fun <reified T> get(
        path: String,
        params: Map<String, String?> = emptyMap(),
    ): T = withContext(Dispatchers.IO) {
        val url = (base + path).toHttpUrl().newBuilder().apply {
            params.forEach { (k, v) -> if (!v.isNullOrBlank()) addQueryParameter(k, v) }
        }.build()
        val req = Request.Builder().url(url).header("Accept", "application/json").build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) throw IOException("HTTP ${res.code} for $path")
            json.decodeFromString(res.body?.string() ?: "")
        }
    }

    suspend fun catalog(
        q: String? = null,
        brand: String? = null,
        segment: String? = null,
        min: Int? = null,
        max: Int? = null,
        sort: SortOrder = SortOrder.POPULARITY,
        page: Int = 1,
        pageSize: Int = 20,
        type: String? = null,
    ): CatalogPage = get(
        "/api/catalog",
        mapOf(
            "q" to q,
            "brand" to brand,
            "segment" to segment,
            "type" to type,
            "min" to min?.toString(),
            "max" to max?.toString(),
            "sort" to sort.api,
            "page" to page.toString(),
            "pageSize" to pageSize.toString(),
        ),
    )

    suspend fun brands(type: String? = null): List<String> =
        get<StringList>("/api/brands", mapOf("type" to type)).items
    suspend fun segments(type: String? = null): List<String> =
        get<StringList>("/api/segments", mapOf("type" to type)).items
    suspend fun geo(): GeoConfig = get("/api/geo")
    suspend fun latest(): List<LatestPrice> = get<LatestResponse>("/api/latest").items
    suspend fun bike(id: String): Bike = get("/api/bikes/$id")

    suspend fun history(id: String, city: String? = null, variant: String? = null): HistoryResponse =
        get("/api/bikes/$id/history", mapOf("city" to city, "variant" to variant))

    suspend fun compare(ids: List<String>, city: String? = null): CompareResponse =
        get("/api/compare", mapOf("ids" to ids.joinToString(","), "city" to city))

    suspend fun track(bikeId: String, variant: String? = null, city: String? = null): TrackResponse =
        withContext(Dispatchers.IO) {
            val payload = buildJsonObject {
                put("bikeId", bikeId)
                if (variant != null) put("variant", variant)
                if (city != null) put("city", city)
            }.toString()
            val req = Request.Builder()
                .url(base + "/api/track")
                .post(payload.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) throw IOException("HTTP ${res.code} for /api/track")
                json.decodeFromString(res.body?.string() ?: "")
            }
        }
}
