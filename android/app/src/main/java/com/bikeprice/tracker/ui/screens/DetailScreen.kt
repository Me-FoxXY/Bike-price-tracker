package com.bikeprice.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bikeprice.tracker.ui.noir.AmbientGlowSpec
import com.bikeprice.tracker.ui.noir.BikeAmbientGlow
import com.bikeprice.tracker.ui.noir.BikeCard
import com.bikeprice.tracker.ui.noir.BikeCardSkeleton
import com.bikeprice.tracker.ui.noir.BikeChangeChip
import com.bikeprice.tracker.ui.noir.BikeColors
import com.bikeprice.tracker.ui.noir.BikeErrorState
import com.bikeprice.tracker.ui.noir.BikeGradientButton
import com.bikeprice.tracker.ui.noir.BikeHeroMotif
import com.bikeprice.tracker.ui.noir.BikeMetricItem
import com.bikeprice.tracker.ui.noir.BikeMetricSummary
import com.bikeprice.tracker.ui.noir.BikePill
import com.bikeprice.tracker.ui.noir.BikePriceChart
import com.bikeprice.tracker.ui.noir.BikeSeal
import com.bikeprice.tracker.ui.noir.BikeSectionLabel
import com.bikeprice.tracker.ui.noir.BikeType
import com.bikeprice.tracker.ui.noir.ChartSeries
import com.bikeprice.tracker.ui.noir.rememberBikeReveal
import com.bikeprice.tracker.ui.noir.rememberCountUp
import com.bikeprice.tracker.ui.noir.rupee
import com.bikeprice.tracker.ui.viewmodel.DetailViewModel

@Composable
fun DetailScreen(bikeId: String) {
    val vm: DetailViewModel = viewModel()
    val state by vm.state.collectAsState()
    val colors = BikeColors.current
    val scroll = rememberScrollState()
    LaunchedEffect(bikeId) { vm.load(bikeId) }

    Column(
        Modifier.fillMaxSize().background(colors.canvas).verticalScroll(scroll).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(4.dp))
        when {
            state.loading -> {
                BikeCardSkeleton(); BikeCardSkeleton()
            }
            state.bike == null && state.error != null -> BikeErrorState(state.error!!) { vm.load(bikeId) }
            else -> {
                val bike = state.bike
                val current = state.current
                val price = if (state.showsRealPrice) (current?.onRoad ?: 0) else (state.estimatedOnRoad ?: bike?.indicativeExShowroom ?: 0)
                val shownPrice by rememberCountUp(price)
                val citySuffix = state.cityName.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""
                val enter by rememberBikeReveal(key = bikeId)

                // Hero — parallax + fade on scroll, identity motif + ambient glow behind.
                val heroAlpha = (1f - scroll.value / 900f).coerceIn(0.45f, 1f) * (0.4f + 0.6f * enter)
                val heroShiftY = scroll.value * 0.28f + (1f - enter) * 26f
                Box(
                    Modifier.fillMaxWidth()
                        .graphicsLayer { alpha = heroAlpha; translationY = heroShiftY }
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.card)
                        .border(1.dp, colors.border, RoundedCornerShape(24.dp)),
                ) {
                    BikeHeroMotif(Modifier.matchParentSize())
                    BikeAmbientGlow(Modifier.matchParentSize(), AmbientGlowSpec.Hero)
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                BikeSectionLabel(bike?.brand ?: "")
                                Text(bike?.model ?: "", style = BikeType.headline, color = colors.text)
                            }
                            BikeSeal(Modifier.size(56.dp))
                        }
                        Spacer(Modifier.height(18.dp))
                        if (state.showsRealPrice) {
                            BikeSectionLabel("ON-ROAD$citySuffix")
                        } else if (state.estimatedOnRoad != null) {
                            BikeSectionLabel("ESTIMATED ON-ROAD$citySuffix")
                        } else {
                            BikeSectionLabel("INDICATIVE EX-SHOWROOM")
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(rupee(shownPrice), style = BikeType.balance, color = colors.text)
                        if (state.showsRealPrice) {
                            Spacer(Modifier.height(8.dp))
                            val prev = state.points.getOrNull(state.points.size - 2)?.onRoad
                            BikeChangeChip(current?.onRoad?.let { on -> prev?.let { on - it } })
                            Spacer(Modifier.height(8.dp))
                            Text("Ex-showroom ${rupee(current?.exShowroom)}", style = BikeType.body, color = colors.secondaryText)
                        } else if (state.estimatedOnRoad != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Estimated · ex-showroom ${rupee(bike?.indicativeExShowroom)} + ${state.cityState} road tax & insurance",
                                style = BikeType.micro, color = colors.mutedText,
                            )
                        }
                        // Variant chips
                        val variants = bike?.variants ?: emptyList()
                        if (variants.isNotEmpty()) {
                            Spacer(Modifier.height(14.dp))
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                variants.forEach { v -> BikePill(v, selected = false) {} }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            Modifier.background(colors.recess, RoundedCornerShape(50)).clickable { vm.toggleFavourite() }.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (state.isFavourite) Icon(Icons.Filled.Favorite, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                            else Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(18.dp))
                            Text(if (state.isFavourite) "Saved" else "Save", style = BikeType.micro, color = if (state.isFavourite) colors.text else colors.secondaryText)
                        }
                    }
                }

                if (state.isTracked) {
                    BikeCard(Modifier.fillMaxWidth(), padding = 20.dp, entranceDelayMillis = 90) {
                        Column(Modifier.fillMaxWidth()) {
                            Text("On-road price history", style = BikeType.title, color = colors.text)
                            Spacer(Modifier.height(16.dp))
                            val series = ChartSeries(
                                label = bike?.displayName ?: "",
                                color = colors.accent,
                                points = state.points.mapNotNull { p -> p.onRoad?.let { p.date to it } },
                            )
                            BikePriceChart(listOf(series), Modifier.fillMaxWidth().height(200.dp), revealKey = bikeId, fill = true)
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                BikeSectionLabel(state.points.firstOrNull()?.date.orEmpty())
                                BikeSectionLabel(state.points.lastOrNull()?.date.orEmpty())
                            }
                        }
                    }

                    val onRoads = state.points.mapNotNull { it.onRoad }
                    if (onRoads.isNotEmpty()) {
                        BikeCard(Modifier.fillMaxWidth(), padding = 16.dp, entranceDelayMillis = 160) {
                            BikeMetricSummary(listOf(
                                BikeMetricItem("LOWEST", rupee(onRoads.min()), colors.down),
                                BikeMetricItem("HIGHEST", rupee(onRoads.max()), colors.up),
                                BikeMetricItem("DAYS", state.points.size.toString(), colors.text),
                            ))
                        }
                    }
                } else if (bike?.isCar == true) {
                    BikeCard(Modifier.fillMaxWidth(), padding = 20.dp, entranceDelayMillis = 90) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Estimated on-road", style = BikeType.title, color = colors.text)
                            Text(
                                "This is an indicative estimate — ex-showroom plus ${state.cityState.ifBlank { "your state" }} road tax, insurance and registration. Track it to pull real on-road prices from CarWale & CarDekho for your city, refreshed daily.",
                                style = BikeType.body, color = colors.secondaryText,
                            )
                            BikeGradientButton(
                                if (state.tracking) "Starting…" else "Track this car",
                                Modifier.fillMaxWidth(),
                                enabled = !state.tracking,
                            ) { vm.requestTracking() }
                        }
                    }
                } else {
                    BikeCard(Modifier.fillMaxWidth(), padding = 20.dp, entranceDelayMillis = 90) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Not tracked yet", style = BikeType.title, color = colors.text)
                            Text(
                                "Start daily price tracking to get a history graph and a drop alert for this bike.",
                                style = BikeType.body, color = colors.secondaryText,
                            )
                            BikeGradientButton(
                                if (state.tracking) "Starting…" else "Track this bike",
                                Modifier.fillMaxWidth(),
                                enabled = !state.tracking,
                            ) { vm.requestTracking() }
                        }
                    }
                }

                Text(
                    if (bike?.isCar == true)
                        "Tracked cars pull real on-road prices from CarWale & CarDekho; otherwise this is an indicative estimate that varies by variant, fuel and city. Confirm the final quote with your dealer."
                    else
                        "Prices from BikeWale & BikeDekho. Confirm the final on-road quote with your dealer before booking.",
                    style = BikeType.micro, color = colors.mutedText,
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
