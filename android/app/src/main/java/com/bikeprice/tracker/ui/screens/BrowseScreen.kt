package com.bikeprice.tracker.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bikeprice.tracker.data.Bike
import com.bikeprice.tracker.data.GeoConfig
import com.bikeprice.tracker.data.Graph
import com.bikeprice.tracker.data.SortOrder
import com.bikeprice.tracker.data.estimateOnRoad
import com.bikeprice.tracker.ui.noir.BikeCard
import com.bikeprice.tracker.ui.noir.BikeCardSkeleton
import com.bikeprice.tracker.ui.noir.BikeColors
import com.bikeprice.tracker.ui.noir.BikeEmptyState
import com.bikeprice.tracker.ui.noir.BikeErrorState
import com.bikeprice.tracker.ui.noir.BikePill
import com.bikeprice.tracker.ui.noir.BikeSectionLabel
import com.bikeprice.tracker.ui.noir.BikeTextField
import com.bikeprice.tracker.ui.noir.BikeThumb
import com.bikeprice.tracker.ui.noir.BikeType
import com.bikeprice.tracker.ui.noir.rupeeCompact
import com.bikeprice.tracker.ui.viewmodel.BrowseViewModel
import kotlinx.coroutines.launch

@Composable
fun BrowseScreen(onOpenBike: (String) -> Unit) {
    val vm: BrowseViewModel = viewModel()
    val state by vm.state.collectAsState()
    val listState = rememberLazyListState()
    val colors = BikeColors.current
    val favourites by Graph.repository.favourites.collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()

    val reachedEnd by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 4
        }
    }
    LaunchedEffect(reachedEnd) { if (reachedEnd) vm.loadMore() }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        // Vehicle-type toggle — lives in the browsing flow, not in Settings.
        Row(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BikePill("Bikes", selected = state.type == "bike") { vm.setType("bike") }
            BikePill("Cars", selected = state.type == "car") { vm.setType("car") }
        }
        BikeTextField(
            value = state.query,
            onValueChange = vm::onQueryChange,
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            placeholder = if (state.type == "car") "Search cars or brands" else "Search bikes or brands",
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
        )

        // Sort pills
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SortOrder.entries.forEach { order ->
                BikePill(order.label, selected = state.sort == order) { vm.setSort(order) }
            }
        }

        // Segment pills
        if (state.segments.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BikePill("All", selected = state.segment == null) { vm.setSegment(null) }
                state.segments.forEach { seg ->
                    BikePill(seg, selected = state.segment == seg) { vm.setSegment(if (state.segment == seg) null else seg) }
                }
            }
        }

        when {
            state.loading -> LazyColumn(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) { items(6) { BikeCardSkeleton() } }

            state.error != null -> BikeErrorState(state.error!!) { vm.reload() }

            state.items.isEmpty() -> BikeEmptyState(if (state.type == "car") "No cars match" else "No bikes match", "Try a different search or clear the filters.")

            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
            ) {
                items(state.items, key = { it.id }) { bike ->
                    BikeRow(
                        bike = bike,
                        favourite = bike.id in favourites,
                        geo = state.geo,
                        cityName = state.cityName,
                        cityState = state.cityState,
                        onClick = { onOpenBike(bike.id) },
                        onToggleFavourite = { scope.launch { Graph.repository.toggleFavourite(bike.id) } },
                    )
                }
                if (state.loadingMore) {
                    item { BikeCardSkeleton() }
                }
            }
        }
    }
}

@Composable
private fun BikeRow(
    bike: Bike,
    favourite: Boolean,
    geo: GeoConfig?,
    cityName: String,
    cityState: String,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit,
) {
    val colors = BikeColors.current
    val ex = bike.indicativeExShowroom
    val hasCity = cityName.isNotBlank() && geo != null && ex != null
    val price = if (hasCity) estimateOnRoad(ex!!, cityState, geo!!, bike.type) else ex
    val priceLabel = if (hasCity) "EST. ON-ROAD" else "EX-SHOWROOM"
    BikeCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BikeThumb(bike.image, size = 56)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                androidx.compose.material3.Text(bike.displayName, style = BikeType.bodyLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), color = colors.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val sub = bike.segment.orEmpty()
                if (sub.isNotBlank()) BikeSectionLabel(sub, color = colors.secondaryText)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(Modifier.size(28.dp).clickable(onClick = onToggleFavourite), contentAlignment = Alignment.Center) {
                    if (favourite) Icon(Icons.Filled.Favorite, contentDescription = "Unsave", tint = colors.accent, modifier = Modifier.size(20.dp))
                    else Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Save", tint = colors.secondaryText, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(3.dp))
                androidx.compose.material3.Text(rupeeCompact(price), style = BikeType.amount, color = colors.text)
                BikeSectionLabel(priceLabel, color = colors.mutedText)
            }
        }
    }
}
