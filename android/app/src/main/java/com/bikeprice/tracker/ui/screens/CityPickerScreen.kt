package com.bikeprice.tracker.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bikeprice.tracker.data.City
import com.bikeprice.tracker.data.LocationResolver
import com.bikeprice.tracker.ui.noir.BikeColors
import com.bikeprice.tracker.ui.noir.BikeGradientButton
import com.bikeprice.tracker.ui.noir.BikeSectionLabel
import com.bikeprice.tracker.ui.noir.BikeTextField
import com.bikeprice.tracker.ui.noir.BikeType
import com.bikeprice.tracker.ui.viewmodel.CityViewModel

@Composable
fun CityPickerScreen(onDone: () -> Unit) {
    val vm: CityViewModel = viewModel()
    val state by vm.state.collectAsState()
    val colors = BikeColors.current
    val ctx = LocalContext.current

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) vm.useMyLocation(ctx, onDone) }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(4.dp))
        BikeGradientButton(
            if (state.locating) "Locating…" else "Use my location",
            Modifier.fillMaxWidth(),
            enabled = !state.locating,
        ) {
            if (LocationResolver.hasPermission(ctx)) vm.useMyLocation(ctx, onDone)
            else permLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        state.message?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, style = BikeType.body, color = colors.down)
        }
        Spacer(Modifier.height(14.dp))
        BikeTextField(
            value = state.query,
            onValueChange = vm::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = "Search city or state",
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            state.grouped.forEach { (stateName, cities) ->
                item(key = "hdr_$stateName") {
                    BikeSectionLabel(stateName, color = colors.accent, modifier = Modifier.padding(top = 14.dp, bottom = 4.dp))
                }
                items(cities, key = { it.name + "·" + it.state }) { c ->
                    CityRow(c, selected = c.name == state.current.name && c.state == state.current.state) {
                        vm.select(c, onDone)
                    }
                }
            }
            if (state.grouped.isEmpty() && !state.loading) {
                item {
                    Text(
                        "No city matches “${state.query}”.\n\nTip: search your state (e.g. Kerala) and tap “All of <state>” — prices are the same across a state.",
                        style = BikeType.body, color = colors.secondaryText,
                        modifier = Modifier.padding(top = 20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CityRow(city: City, selected: Boolean, onClick: () -> Unit) {
    val colors = BikeColors.current
    val wholeState = CityViewModel.isWholeState(city.name)
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) colors.recess else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            if (wholeState) Icons.Outlined.Map else Icons.Outlined.Place,
            contentDescription = null,
            tint = if (selected) colors.accent else colors.secondaryText,
            modifier = Modifier.size(18.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                city.name,
                style = BikeType.bodyLarge.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
                color = colors.text,
            )
            if (wholeState) {
                Text("Estimate for any district", style = BikeType.micro, color = colors.secondaryText)
            }
        }
        if (selected) Icon(Icons.Outlined.Check, contentDescription = "Selected", tint = colors.accent, modifier = Modifier.size(20.dp))
    }
}
