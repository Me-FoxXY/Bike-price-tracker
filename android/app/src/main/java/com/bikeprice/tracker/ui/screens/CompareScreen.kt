package com.bikeprice.tracker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bikeprice.tracker.ui.components.ChartSeries
import com.bikeprice.tracker.ui.components.PriceChart
import com.bikeprice.tracker.ui.components.rupeeCompact
import com.bikeprice.tracker.ui.viewmodel.CompareViewModel
import com.bikeprice.tracker.ui.viewmodel.MAX_COMPARE

@Composable
fun CompareScreen(onOpenBike: (String) -> Unit) {
    val vm: CompareViewModel = viewModel()
    val state by vm.state.collectAsState()
    val palette = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary,
        Color(0xFFEA580C),
        Color(0xFF0891B2),
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Compare bikes", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text(
            "Add up to $MAX_COMPARE bikes to overlay their price history.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Selected chips
        if (state.items.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.items.forEachIndexed { i, item ->
                    InputChip(
                        selected = true,
                        onClick = { onOpenBike(item.bike.id) },
                        label = { Text(item.bike.model, maxLines = 1) },
                        leadingIcon = { Dot(palette[i % palette.size]) },
                        trailingIcon = {
                            Icon(
                                Icons.Outlined.Close,
                                contentDescription = "Remove",
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { vm.remove(item.bike.id) },
                            )
                        },
                    )
                }
            }
        }

        // Add picker
        if (state.ids.size < MAX_COMPARE) {
            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Add a bike to compare") },
                leadingIcon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                singleLine = true,
            )
            state.suggestions.forEach { bike ->
                AssistChip(
                    onClick = { vm.add(bike.id) },
                    label = { Text(bike.displayName) },
                    modifier = Modifier.padding(end = 6.dp),
                )
            }
        }

        // Overlaid chart
        if (state.items.isNotEmpty()) {
            Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(16.dp)) {
                    val series = state.items.mapIndexed { i, item ->
                        ChartSeries(
                            label = item.bike.model,
                            color = palette[i % palette.size],
                            points = item.points.mapNotNull { p -> p.onRoad?.let { p.date to it } },
                        )
                    }
                    PriceChart(series, Modifier.fillMaxWidth().height(220.dp))
                }
            }

            // Comparison table
            Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.items.forEachIndexed { i, item ->
                        val last = item.points.lastOrNull()
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Dot(palette[i % palette.size]); Spacer(Modifier.size(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.bike.displayName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                                Text(item.bike.segment.orEmpty(), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(rupeeCompact(last?.onRoad ?: item.bike.indicativeExShowroom), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            Text(
                "No bikes selected yet.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 24.dp),
            )
        }
    }
}

@Composable
private fun Dot(color: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(12.dp)) { drawCircle(color) }
}
