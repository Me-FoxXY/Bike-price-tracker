package com.bikeprice.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bikeprice.tracker.data.Bike
import com.bikeprice.tracker.data.GeoConfig
import com.bikeprice.tracker.data.Graph
import com.bikeprice.tracker.data.LatestPrice
import com.bikeprice.tracker.data.SelectedCity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavouritesState(
    val tracked: List<LatestPrice> = emptyList(),
    val untracked: List<Bike> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val empty: Boolean = false,
    val cityName: String = "",
    val cityState: String = "",
    val geo: GeoConfig? = null,
)

class FavouritesViewModel : ViewModel() {
    private val repo = Graph.repository
    private val _state = MutableStateFlow(FavouritesState())
    val state: StateFlow<FavouritesState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val geo = runCatching { repo.geo() }.getOrNull()
            _state.update { it.copy(geo = geo) }
            // Re-resolve whenever favourites OR the selected city changes.
            combine(repo.favourites, repo.city) { favs, city -> favs to city }
                .collectLatest { (favs, city) -> load(favs, city) }
        }
    }

    private suspend fun load(favIds: Set<String>, city: SelectedCity) {
        if (favIds.isEmpty()) {
            _state.update { it.copy(tracked = emptyList(), untracked = emptyList(), loading = false, empty = true, cityName = city.name, cityState = city.state) }
            return
        }
        _state.update { it.copy(loading = true, error = null, empty = false, cityName = city.name, cityState = city.state) }
        runCatching {
            val all = repo.latest().filter { it.bikeId in favIds }
            // Real data for the selected city (all tracked rows if no city is set yet).
            val tracked = if (city.name.isBlank()) all else all.filter { it.city == city.name }
            val trackedIds = tracked.map { it.bikeId }.toSet()
            val untrackedIds = favIds - trackedIds
            val untracked = untrackedIds.mapNotNull { id -> runCatching { repo.bike(id) }.getOrNull() }
            tracked to untracked
        }.onSuccess { (tracked, untracked) ->
            _state.update { it.copy(tracked = tracked, untracked = untracked, loading = false) }
        }.onFailure { e ->
            _state.update { it.copy(loading = false, error = e.message ?: "Couldn't load favourites") }
        }
    }

    fun refresh() {
        viewModelScope.launch { load(repo.prefs.favouritesSnapshot(), repo.citySnapshot()) }
    }
}
