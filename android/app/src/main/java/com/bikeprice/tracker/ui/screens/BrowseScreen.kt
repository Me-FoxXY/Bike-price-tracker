package com.bikeprice.tracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bikeprice.tracker.data.SortOrder
import com.bikeprice.tracker.ui.components.BikeListItem
import com.bikeprice.tracker.ui.components.CenterBox
import com.bikeprice.tracker.ui.components.ErrorState
import com.bikeprice.tracker.ui.viewmodel.BrowseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(onOpenBike: (String) -> Unit) {
    val vm: BrowseViewModel = viewModel()
    val state by vm.state.collectAsState()
    val listState = rememberLazyListState()

    // Infinite scroll: load the next page when within 4 of the end. Derives only
    // from listState (a stable remembered object) to avoid capturing a stale state.
    val reachedEnd by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 4
        }
    }
    androidx.compose.runtime.LaunchedEffect(reachedEnd) {
        if (reachedEnd) vm.loadMore()
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = state.query,
            onValueChange = vm::onQueryChange,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            placeholder = { Text("Search bikes or brands") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
        )

        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SortOrder.entries.forEach { order ->
                FilterChip(
                    selected = state.sort == order,
                    onClick = { vm.setSort(order) },
                    label = { Text(order.label) },
                )
            }
        }

        when {
            state.loading -> CenterBox { CircularProgressIndicator() }
            state.error != null -> ErrorState(state.error!!) { vm.reload() }
            state.items.isEmpty() -> CenterBox { Text("No bikes match.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp),
            ) {
                items(state.items, key = { it.id }) { bike ->
                    BikeListItem(
                        title = bike.displayName,
                        subtitle = listOfNotNull(bike.segment, bike.variants.firstOrNull()).joinToString(" · "),
                        price = bike.indicativeExShowroom,
                        priceLabel = "Ex-showroom",
                        imageUrl = bike.image,
                        onClick = { onOpenBike(bike.id) },
                    )
                }
                if (state.loadingMore) {
                    item { CenterBox(height = 56) { CircularProgressIndicator(Modifier.padding(8.dp)) } }
                }
            }
        }
    }
}
