package com.bikeprice.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bikeprice.tracker.data.Bike
import com.bikeprice.tracker.data.Graph
import com.bikeprice.tracker.data.PricePoint
import com.bikeprice.tracker.data.SelectedCity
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
    val cityName: String = "",
    val cityState: String = "",
    val estimatedOnRoad: Int? = null,
) {
    /** True when we have real scraped history for the selected city. */
    val isTracked: Boolean get() = points.isNotEmpty()
    val current: PricePoint? get() = points.lastOrNull()
    /** Show the real on-road if we have it for this city, otherwise the estimate. */
    val showsRealPrice: Boolean get() = isTracked && current?.onRoad != null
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
        // Re-fetch whenever the selected city changes.
        viewModelScope.launch {
            repo.city.collectLatest { city -> fetch(id, city) }
        }
    }

    private suspend fun fetch(id: String, city: SelectedCity) {
        val cityName = city.name.ifBlank { null }
        runCatching { repo.history(id, city = cityName) }
            .onSuccess { h ->
                val est = repo.estimate(h.bike.indicativeExShowroom, city.state, h.bike.type)
                _state.update {
                    it.copy(
                        bike = h.bike, points = h.points, loading = false, error = null,
                        cityName = city.name, cityState = city.state, estimatedOnRoad = est,
                    )
                }
            }
            .onFailure { e ->
                // History can be absent for an untracked bike; still show the bike + estimate.
                val bike = runCatching { repo.bike(id) }.getOrNull()
                val est = repo.estimate(bike?.indicativeExShowroom, city.state, bike?.type ?: "bike")
                _state.update {
                    it.copy(
                        bike = bike, points = emptyList(), loading = false,
                        cityName = city.name, cityState = city.state, estimatedOnRoad = est,
                        error = if (bike == null) e.message else null,
                    )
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
            val city = repo.citySnapshot().name.ifBlank { null }
            runCatching { repo.track(id, city = city) }
            // Give the background first-scrape a moment, then reload history for this city.
            runCatching { repo.history(id, city = city) }.onSuccess { h ->
                _state.update { it.copy(bike = h.bike, points = h.points, tracking = false) }
            }.onFailure {
                _state.update { it.copy(tracking = false) }
            }
        }
    }
}
