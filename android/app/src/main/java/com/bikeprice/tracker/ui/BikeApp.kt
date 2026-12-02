package com.bikeprice.tracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bikeprice.tracker.ui.noir.BikeColors
import com.bikeprice.tracker.ui.noir.BikeSeal
import com.bikeprice.tracker.ui.noir.BikeType
import com.bikeprice.tracker.ui.screens.BrowseScreen
import com.bikeprice.tracker.ui.screens.CompareScreen
import com.bikeprice.tracker.ui.screens.DetailScreen
import com.bikeprice.tracker.ui.screens.FavouritesScreen
import com.bikeprice.tracker.ui.screens.SettingsScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("favourites", "SAVED", Icons.Outlined.FavoriteBorder),
    Tab("browse", "BROWSE", Icons.Outlined.Search),
    Tab("compare", "COMPARE", Icons.AutoMirrored.Outlined.CompareArrows),
    Tab("settings", "SETTINGS", Icons.Outlined.Tune),
)

@Composable
fun BikeApp() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route.orEmpty()
    val isMainTab = tabs.any { it.route == route }
    val colors = BikeColors.current

    val heading = when (route) {
        "browse" -> "Browse"; "favourites" -> "Saved"; "compare" -> "Compare"; "settings" -> "Settings"
        else -> "Details"
    }

    fun openTab(destination: String) {
        nav.navigate(destination) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = colors.canvas,
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(colors.canvas).statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isMainTab) {
                    BikeSeal(Modifier.size(34.dp))
                    Text(heading, style = BikeType.title, color = colors.text, modifier = Modifier.weight(1f))
                } else {
                    Box(
                        Modifier.size(38.dp).clickable { nav.popBackStack() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = colors.text, modifier = Modifier.size(22.dp))
                    }
                    Text(heading, style = BikeType.title, color = colors.text, modifier = Modifier.weight(1f))
                }
            }
        },
        bottomBar = {
            if (isMainTab) {
                Row(
                    Modifier.fillMaxWidth().background(colors.recess).navigationBarsPadding().padding(top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    tabs.forEach { tab ->
                        val selected = route == tab.route
                        Column(
                            Modifier.weight(1f).clickable { openTab(tab.route) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(tab.icon, contentDescription = tab.label, tint = if (selected) colors.accent else colors.secondaryText, modifier = Modifier.size(22.dp))
                            Text(tab.label, style = BikeType.micro, color = if (selected) colors.accent else colors.secondaryText)
                            Box(Modifier.size(4.dp).background(if (selected) colors.accent else colors.recess, CircleShape))
                        }
                    }
                }
            }
        },
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = "favourites",
            modifier = Modifier.padding(pad).consumeWindowInsets(pad),
        ) {
            composable("browse") { BrowseScreen(onOpenBike = { nav.navigate("detail/$it") }) }
            composable("favourites") { FavouritesScreen(onOpenBike = { nav.navigate("detail/$it") }, onBrowse = { openTab("browse") }) }
            composable("compare") { CompareScreen(onOpenBike = { nav.navigate("detail/$it") }) }
            composable("settings") { SettingsScreen() }
            composable("detail/{bikeId}") { entry ->
                val id = entry.arguments?.getString("bikeId").orEmpty()
                DetailScreen(bikeId = id)
            }
        }
    }
}
