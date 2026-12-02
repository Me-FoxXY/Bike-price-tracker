package com.bikeprice.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bikeprice.tracker.data.Bike
import com.bikeprice.tracker.data.Graph
import com.bikeprice.tracker.data.PricePoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailState(
    val bike: Bike? = null,
    val points: List<PricePoint> = emptyList(),
    val isFavourite: Boolean = false,
    val loading: Boolean = true,
    val tracking: Boolean = false,
    val error: String? = null,
) {
    val isTracked: Boolean get() = points.isNotEmpty()
    val current: PricePoint? get() = points.lastOrNull()
}

class DetailViewModel : ViewModel() {
    private val repo = Graph.repository
    private val _state = MutableStateFlow(DetailState())
    val state: StateFlow<DetailState> = _state.asStateFlow()

    private var bikeId: String? = null

    fun load(id: String) {
        if (bikeId == id && !_state.value.loading) return
        bikeId = id
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            repo.favourites.collectLatest { favs ->
                _state.update { it.copy(isFavourite = id in favs) }
            }
        }
        viewModelScope.launch {
            runCatching { repo.history(id) }
                .onSuccess { h ->
                    _state.update { it.copy(bike = h.bike, points = h.points, loading = false) }
                }
                .onFailure { e ->
                    // History may be empty for an untracked bike; still show the bike.
                    val bike = runCatching { repo.bike(id) }.getOrNull()
                    _state.update {
                        it.copy(bike = bike, points = emptyList(), loading = false, error = if (bike == null) e.message else null)
                    }
                }
        }
    }

    fun toggleFavourite() {
        val id = bikeId ?: return
        viewModelScope.launch { repo.toggleFavourite(id) }
    }

    fun requestTracking() {
        val id = bikeId ?: return
        _state.update { it.copy(tracking = true) }
        viewModelScope.launch {
            runCatching { repo.track(id) }
            // Give the background first-scrape a moment, then reload history.
            runCatching { repo.history(id) }.onSuccess { h ->
                _state.update { it.copy(bike = h.bike, points = h.points, tracking = false) }
            }.onFailure {
                _state.update { it.copy(tracking = false) }
            }
        }
    }
}
