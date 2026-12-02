package com.bikeprice.tracker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bikeprice.tracker.data.Bike
import com.bikeprice.tracker.data.GeoConfig
import com.bikeprice.tracker.data.LatestPrice
import com.bikeprice.tracker.data.estimateOnRoad
import com.bikeprice.tracker.ui.noir.BikeCard
import com.bikeprice.tracker.ui.noir.BikeCardSkeleton
import com.bikeprice.tracker.ui.noir.BikeChangeChip
import com.bikeprice.tracker.ui.noir.BikeColors
import com.bikeprice.tracker.ui.noir.BikeEmptyState
import com.bikeprice.tracker.ui.noir.BikeErrorState
import com.bikeprice.tracker.ui.noir.BikeSectionLabel
import com.bikeprice.tracker.ui.noir.BikeThumb
import com.bikeprice.tracker.ui.noir.BikeType
import com.bikeprice.tracker.ui.noir.rupeeCompact
import com.bikeprice.tracker.ui.viewmodel.FavouritesViewModel

@Composable
fun FavouritesScreen(onOpenBike: (String) -> Unit, onBrowse: () -> Unit = {}) {
    val vm: FavouritesViewModel = viewModel()
    val state by vm.state.collectAsState()
    val colors = BikeColors.current

    when {
        state.loading -> Column(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(4) { BikeCardSkeleton() }
        }
        state.error != null -> BikeErrorState(state.error!!) { vm.refresh() }
        state.empty -> BikeEmptyState("No saved bikes yet", "Browse the catalogue and tap the heart on any bike to save it here and track its price.", "Browse bikes", onBrowse)
        else -> LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
        ) {
            if (state.tracked.isNotEmpty()) {
                item { SectionHeader("TRACKED") }
                items(state.tracked, key = { it.bikeId }) { lp ->
                    TrackedRow(lp) { onOpenBike(lp.bikeId) }
                }
            }
            if (state.untracked.isNotEmpty()) {
                val header = if (state.cityName.isNotBlank()) "ESTIMATED · ${state.cityName}" else "SAVED · NOT TRACKED"
                item { SectionHeader(header) }
                items(state.untracked, key = { it.id }) { bike ->
                    SavedRow(bike, state.geo, state.cityName, state.cityState) { onOpenBike(bike.id) }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    BikeSectionLabel(text, color = BikeColors.current.accent, modifier = Modifier.padding(top = 8.dp, bottom = 2.dp))
}

@Composable
private fun TrackedRow(lp: LatestPrice, onClick: () -> Unit) {
    val colors = BikeColors.current
    BikeCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BikeThumb(null, size = 56)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(lp.displayName, style = BikeType.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val sub = listOf(lp.variant, lp.city).filter { it.isNotBlank() }.joinToString(" · ")
                if (sub.isNotBlank()) BikeSectionLabel(sub)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(rupeeCompact(lp.onRoad), style = BikeType.amount, color = colors.text)
                BikeChangeChip(lp.delta)
            }
        }
    }
}

@Composable
private fun SavedRow(bike: Bike, geo: GeoConfig?, cityName: String, cityState: String, onClick: () -> Unit) {
    val colors = BikeColors.current
    val ex = bike.indicativeExShowroom
    val hasCity = cityName.isNotBlank() && geo != null && ex != null
    val price = if (hasCity) estimateOnRoad(ex!!, cityState, geo!!, bike.type) else ex
    BikeCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BikeThumb(bike.image, size = 56)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(bike.displayName, style = BikeType.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                BikeSectionLabel(bike.segment.orEmpty())
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(rupeeCompact(price), style = BikeType.amount, color = colors.text)
                BikeSectionLabel(if (hasCity) "EST. ON-ROAD" else "EX-SHOWROOM", color = colors.mutedText)
            }
        }
    }
}
