package com.bikeprice.tracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bikeprice.tracker.ui.components.ChangeChip
import com.bikeprice.tracker.ui.components.ChartSeries
import com.bikeprice.tracker.ui.components.ErrorState
import com.bikeprice.tracker.ui.components.PriceChart
import com.bikeprice.tracker.ui.components.rupee
import com.bikeprice.tracker.ui.viewmodel.DetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(bikeId: String, onBack: () -> Unit) {
    val vm: DetailViewModel = viewModel()
    val state by vm.state.collectAsState()
    LaunchedEffect(bikeId) { vm.load(bikeId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.bike?.displayName ?: "Bike") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = vm::toggleFavourite) {
                        if (state.isFavourite) {
                            Icon(Icons.Filled.Favorite, contentDescription = "Unfavourite", tint = MaterialTheme.colorScheme.primary)
                        } else {
                            Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Favourite")
                        }
                    }
                },
            )
        },
    ) { pad ->
        Column(
            Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when {
                state.loading -> Column(Modifier.fillMaxWidth().height(240.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(80.dp)); CircularProgressIndicator()
                }
                state.bike == null && state.error != null -> ErrorState(state.error!!) { vm.load(bikeId) }
                else -> {
                    val bike = state.bike
                    val current = state.current
                    // Price card
                    Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(bike?.displayName ?: "", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            val sub = listOfNotNull(current?.variant?.ifBlank { null }, current?.city?.ifBlank { null }, bike?.segment)
                                .joinToString(" · ")
                            if (sub.isNotBlank()) Text(sub, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            if (state.isTracked && current != null) {
                                Text("On-road price", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                                Text(rupee(current.onRoad), fontWeight = FontWeight.Bold, fontSize = 34.sp)
                                ChangeChip(current.onRoad?.let { on -> state.points.getOrNull(state.points.size - 2)?.onRoad?.let { on - it } })
                                Spacer(Modifier.height(4.dp))
                                Text("Ex-showroom ${rupee(current.exShowroom)}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                            } else {
                                Text("Indicative ex-showroom", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                                Text(rupee(bike?.indicativeExShowroom), fontWeight = FontWeight.Bold, fontSize = 30.sp)
                            }
                        }
                    }

                    if (state.isTracked) {
                        Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                            Column(Modifier.padding(20.dp)) {
                                Text("On-road price history", fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(12.dp))
                                val series = ChartSeries(
                                    label = bike?.displayName ?: "",
                                    color = MaterialTheme.colorScheme.primary,
                                    points = state.points.mapNotNull { p -> p.onRoad?.let { p.date to it } },
                                )
                                PriceChart(listOf(series), Modifier.fillMaxWidth().height(200.dp))
                                Spacer(Modifier.height(8.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(state.points.firstOrNull()?.date.orEmpty(), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(state.points.lastOrNull()?.date.orEmpty(), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        val onRoads = state.points.mapNotNull { it.onRoad }
                        if (onRoads.isNotEmpty()) {
                            Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                                Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Stat("Lowest", rupee(onRoads.min()))
                                    Stat("Highest", rupee(onRoads.max()))
                                    Stat("Days", state.points.size.toString())
                                }
                            }
                        }
                    } else {
                        Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Not tracked yet", fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Start daily price tracking so you get a history graph and a drop alert for this bike.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(onClick = vm::requestTracking, enabled = !state.tracking) {
                                    Text(if (state.tracking) "Starting…" else "Track this bike")
                                }
                            }
                        }
                    }

                    Text(
                        "Prices from BikeWale & BikeDekho. Confirm the final on-road quote with your dealer before booking.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}
