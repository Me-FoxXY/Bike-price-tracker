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
) {
    val displayName: String get() = "$brand $model"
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
data class TrackResponse(
    val tracked: Boolean = false,
    val bikeId: String = "",
    val variant: String = "",
    val city: String = "",
)
