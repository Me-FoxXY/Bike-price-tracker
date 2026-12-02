package com.bikeprice.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bikeprice.tracker.data.Bike
import com.bikeprice.tracker.data.Graph
import com.bikeprice.tracker.data.LatestPrice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavouritesState(
    val tracked: List<LatestPrice> = emptyList(),
    val untracked: List<Bike> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val empty: Boolean = false,
)

class FavouritesViewModel : ViewModel() {
    private val repo = Graph.repository
    private val _state = MutableStateFlow(FavouritesState())
    val state: StateFlow<FavouritesState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // Re-resolve whenever the favourites set changes.
            repo.favourites.collectLatest { favIds -> load(favIds) }
        }
    }

    private suspend fun load(favIds: Set<String>) {
        if (favIds.isEmpty()) {
            _state.update { FavouritesState(loading = false, empty = true) }
            return
        }
        _state.update { it.copy(loading = true, error = null, empty = false) }
        runCatching {
            val latest = repo.latest().filter { it.bikeId in favIds }
            val trackedIds = latest.map { it.bikeId }.toSet()
            val untrackedIds = favIds - trackedIds
            val untracked = untrackedIds.mapNotNull { id -> runCatching { repo.bike(id) }.getOrNull() }
            latest to untracked
        }.onSuccess { (latest, untracked) ->
            _state.update { FavouritesState(tracked = latest, untracked = untracked, loading = false) }
        }.onFailure { e ->
            _state.update { it.copy(loading = false, error = e.message ?: "Couldn't load favourites") }
        }
    }

    fun refresh() {
        viewModelScope.launch { load(repo.prefs.favouritesSnapshot()) }
    }
}
