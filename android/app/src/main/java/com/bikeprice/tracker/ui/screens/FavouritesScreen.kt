package com.bikeprice.tracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bikeprice.tracker.ui.components.BikeListItem
import com.bikeprice.tracker.ui.components.CenterBox
import com.bikeprice.tracker.ui.components.ChangeChip
import com.bikeprice.tracker.ui.components.ErrorState
import com.bikeprice.tracker.ui.components.rupeeCompact
import com.bikeprice.tracker.ui.viewmodel.FavouritesViewModel

@Composable
fun FavouritesScreen(onOpenBike: (String) -> Unit) {
    val vm: FavouritesViewModel = viewModel()
    val state by vm.state.collectAsState()

    when {
        state.loading -> CenterBox { CircularProgressIndicator() }
        state.error != null -> ErrorState(state.error!!) { vm.refresh() }
        state.empty -> CenterBox {
            Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                Text("No favourites yet", fontWeight = FontWeight.Bold)
                Text(
                    "Tap the heart on any bike to track it here.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                )
            }
        }
        else -> LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp),
        ) {
            if (state.tracked.isNotEmpty()) {
                item { SectionHeader("Tracked") }
                items(state.tracked, key = { it.bikeId }) { lp ->
                    BikeListItem(
                        title = lp.displayName,
                        subtitle = listOf(lp.variant, lp.city).filter { it.isNotBlank() }.joinToString(" · "),
                        price = lp.onRoad,
                        priceLabel = "On-road",
                        imageUrl = null,
                        onClick = { onOpenBike(lp.bikeId) },
                        trailing = {
                            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                                Text(rupeeCompact(lp.onRoad), fontWeight = FontWeight.Bold)
                                ChangeChip(lp.delta)
                            }
                        },
                    )
                }
            }
            if (state.untracked.isNotEmpty()) {
                item { SectionHeader("Not tracked yet") }
                items(state.untracked, key = { it.id }) { bike ->
                    BikeListItem(
                        title = bike.displayName,
                        subtitle = bike.segment.orEmpty(),
                        price = bike.indicativeExShowroom,
                        priceLabel = "Ex-showroom",
                        imageUrl = bike.image,
                        onClick = { onOpenBike(bike.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
    )
}
