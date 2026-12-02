package com.bikeprice.tracker.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bikeprice.tracker.ui.screens.BrowseScreen
import com.bikeprice.tracker.ui.screens.CompareScreen
import com.bikeprice.tracker.ui.screens.DetailScreen
import com.bikeprice.tracker.ui.screens.FavouritesScreen
import com.bikeprice.tracker.ui.screens.SettingsScreen

private sealed class Dest(val route: String, val label: String, val icon: ImageVector) {
    data object Browse : Dest("browse", "Browse", Icons.Outlined.Search)
    data object Favourites : Dest("favourites", "Favourites", Icons.Outlined.FavoriteBorder)
    data object Compare : Dest("compare", "Compare", Icons.AutoMirrored.Outlined.CompareArrows)
    data object Settings : Dest("settings", "Settings", Icons.Outlined.Settings)
}

private val tabs = listOf(Dest.Browse, Dest.Favourites, Dest.Compare, Dest.Settings)

@Composable
fun BikeApp() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            // Hide the bar on the detail screen for an immersive view.
            if (currentRoute != "detail/{bikeId}") {
                NavigationBar {
                    val dest = backStack?.destination
                    tabs.forEach { tab ->
                        val selected = dest?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = Dest.Browse.route,
            modifier = Modifier.padding(pad),
        ) {
            composable(Dest.Browse.route) {
                BrowseScreen(onOpenBike = { nav.navigate("detail/$it") })
            }
            composable(Dest.Favourites.route) {
                FavouritesScreen(onOpenBike = { nav.navigate("detail/$it") })
            }
            composable(Dest.Compare.route) {
                CompareScreen(onOpenBike = { nav.navigate("detail/$it") })
            }
            composable(Dest.Settings.route) {
                SettingsScreen()
            }
            composable("detail/{bikeId}") { entry ->
                val id = entry.arguments?.getString("bikeId").orEmpty()
                DetailScreen(bikeId = id, onBack = { nav.popBackStack() })
            }
        }
    }
}
