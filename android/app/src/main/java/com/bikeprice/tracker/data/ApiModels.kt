package com.bikeprice.tracker.data

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

// DTOs mirror the Cloudflare Worker's `src/types.ts` contract exactly (camelCase),
// so kotlinx.serialization maps them with no @SerialName overrides.
// @Immutable lets Compose skip recomposition even though they hold List fields.

@Serializable
@Immutable
data class BikeSources(
    val bikewale: String? = null,
    val bikedekho: String? = null,
)

@Serializable
@Immutable
data class Bike(
    val id: String,
    val brand: String,
    val model: String,
    val segment: String? = null,
    val image: String? = null,
    val variants: List<String> = emptyList(),
    val popularity: Int = 0,
    val indicativeExShowroom: Int? = null,
    val sources: BikeSources = BikeSources(),
    val updatedAt: String? = null,
    val type: String = "bike", // "bike" | "car"
) {
    val displayName: String get() = "$brand $model"
    val isCar: Boolean get() = type == "car"
}

@Serializable
@Immutable
data class PricePoint(
    val date: String,
    val onRoad: Int? = null,
    val exShowroom: Int? = null,
    val city: String = "",
    val variant: String = "",
)

@Serializable
@Immutable
data class LatestPrice(
    val bikeId: String,
    val brand: String,
    val model: String,
    val variant: String,
    val city: String,
    val onRoad: Int? = null,
    val exShowroom: Int? = null,
    val prevOnRoad: Int? = null,
    val date: String,
) {
    val displayName: String get() = "$brand $model"

    /** Positive = rose, negative = dropped, null = no prior point. */
    val delta: Int? get() = if (onRoad != null && prevOnRoad != null) onRoad - prevOnRoad else null
}

@Serializable
data class HistoryResponse(
    val bike: Bike,
    val city: String = "",
    val variant: String = "",
    val points: List<PricePoint> = emptyList(),
)

@Serializable
data class CatalogPage(
    val items: List<Bike> = emptyList(),
    val page: Int = 1,
    val pageSize: Int = 20,
    val total: Int = 0,
)

@Serializable
@Immutable
data class CompareItem(
    val bike: Bike,
    val points: List<PricePoint> = emptyList(),
)

@Serializable
data class CompareResponse(
    val items: List<CompareItem> = emptyList(),
)

@Serializable
data class StringList(
    val items: List<String> = emptyList(),
)

@Serializable
@Immutable
data class City(
    val name: String,
    val state: String,
    val lat: Double,
    val lng: Double,
)

/** On-road estimation config from `/api/geo` (or the bundled fallback). */
@Serializable
@Immutable
data class GeoConfig(
    val cities: List<City> = emptyList(),
    // Two-wheeler assumptions.
    val tax: Map<String, Double> = emptyMap(),
    val defaultTax: Double = 9.0,
    val insurancePct: Double = 6.0,
    val fixedCharges: Int = 7000,
    // Car assumptions (higher road tax, lower insurance %, higher fixed charges).
    val carTax: Map<String, Double> = emptyMap(),
    val carDefaultTax: Double = 11.0,
    val carInsurancePct: Double = 3.5,
    val carFixedCharges: Int = 18000,
)

/**
 * Indicative on-road price for an ex-showroom in a given state. Mirrors the
 * worker's `estimateOnRoad` so client estimates match the server's assumptions.
 * Cars use a separate, higher tax regime; `type` selects which to apply.
 */
fun estimateOnRoad(exShowroom: Int, state: String, geo: GeoConfig, type: String = "bike"): Int {
    val isCar = type == "car"
    val pct = (if (isCar) geo.carTax[state] else geo.tax[state]) ?: (if (isCar) geo.carDefaultTax else geo.defaultTax)
    val insPct = if (isCar) geo.carInsurancePct else geo.insurancePct
    val fixed = if (isCar) geo.carFixedCharges else geo.fixedCharges
    val roadTax = Math.round(exShowroom * pct / 100.0).toInt()
    val insurance = Math.round(exShowroom * insPct / 100.0).toInt()
    return exShowroom + roadTax + insurance + fixed
}

@Serializable
data class TrackResponse(
    val tracked: Boolean = false,
    val bikeId: String = "",
    val variant: String = "",
    val city: String = "",
)
