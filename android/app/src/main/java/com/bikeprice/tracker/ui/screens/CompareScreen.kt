package com.bikeprice.tracker.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bikeprice.tracker.data.estimateOnRoad
import com.bikeprice.tracker.ui.noir.BikeCard
import com.bikeprice.tracker.ui.noir.BikeColors
import com.bikeprice.tracker.ui.noir.BikeEmptyState
import com.bikeprice.tracker.ui.noir.BikePill
import com.bikeprice.tracker.ui.noir.BikePriceChart
import com.bikeprice.tracker.ui.noir.BikeSectionLabel
import com.bikeprice.tracker.ui.noir.BikeTextField
import com.bikeprice.tracker.ui.noir.BikeType
import com.bikeprice.tracker.ui.noir.ChartSeries
import com.bikeprice.tracker.ui.noir.rupeeCompact
import com.bikeprice.tracker.ui.viewmodel.CompareViewModel
import com.bikeprice.tracker.ui.viewmodel.MAX_COMPARE

@Composable
fun CompareScreen(onOpenBike: (String) -> Unit) {
    val vm: CompareViewModel = viewModel()
    val state by vm.state.collectAsState()
    val colors = BikeColors.current
    val palette = listOf(colors.accent, colors.accentEnd, colors.warning, colors.down)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(4.dp))
        BikeSectionLabel("OVERLAY UP TO $MAX_COMPARE BIKES")

        // Selected chips
        if (state.items.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.items.forEachIndexed { i, item ->
                    BikePill(item.bike.model + "  ✕", selected = true, markerColor = palette[i % palette.size]) { vm.remove(item.bike.id) }
                }
            }
        }

        // Add picker
        if (state.ids.size < MAX_COMPARE) {
            BikeTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = "Add a bike to compare",
                leadingIcon = { Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(20.dp)) },
            )
            if (state.suggestions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.suggestions.forEach { bike ->
                        BikePill(bike.displayName, selected = false, modifier = Modifier.fillMaxWidth()) { vm.add(bike.id) }
                    }
                }
            }
        }

        if (state.items.isNotEmpty()) {
            // Overlaid chart
            BikeCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Text("Price history", style = BikeType.title, color = colors.text)
                    Spacer(Modifier.height(16.dp))
                    val series = state.items.mapIndexed { i, item ->
                        ChartSeries(
                            label = item.bike.model,
                            color = palette[i % palette.size],
                            points = item.points.mapNotNull { p -> p.onRoad?.let { p.date to it } },
                        )
                    }
                    BikePriceChart(series, Modifier.fillMaxWidth().height(220.dp), revealKey = state.ids)
                }
            }

            // Comparison rows
            BikeCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    state.items.forEachIndexed { i, item ->
                        val last = item.points.lastOrNull()
                        val ex = item.bike.indicativeExShowroom
                        val est = if (state.cityName.isNotBlank() && state.geo != null && ex != null)
                            estimateOnRoad(ex, state.cityState, state.geo!!, item.bike.type) else ex
                        Row(Modifier.fillMaxWidth().clickable { onOpenBike(item.bike.id) }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Dot(palette[i % palette.size])
                            Column(Modifier.weight(1f)) {
                                Text(item.bike.displayName, style = BikeType.bodyLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                BikeSectionLabel(item.bike.segment.orEmpty())
                            }
                            Text(rupeeCompact(last?.onRoad ?: est), style = BikeType.amount, color = colors.text)
                        }
                    }
                }
            }
        } else {
            BikeEmptyState("Nothing to compare yet", "Add two or more bikes above to overlay their price history.")
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun Dot(color: Color) {
    Canvas(Modifier.size(10.dp)) { drawCircle(color) }
}
