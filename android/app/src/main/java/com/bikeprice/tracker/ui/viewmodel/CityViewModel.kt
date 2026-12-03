package com.bikeprice.tracker.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bikeprice.tracker.data.City
import com.bikeprice.tracker.data.Graph
import com.bikeprice.tracker.data.LocationResolver
import com.bikeprice.tracker.data.SelectedCity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CityPickerState(
    val query: String = "",
    val cities: List<City> = emptyList(),
    val current: SelectedCity = SelectedCity(),
    val loading: Boolean = true,
    val locating: Boolean = false,
    val message: String? = null,
) {
    /** Cities matching the query, grouped by state (state -> cities), both sorted.
     *  Each state is led by an "All of <state>" row so a town that isn't listed can
     *  still be priced by its state (the on-road estimate depends only on the state). */
    val grouped: List<Pair<String, List<City>>>
        get() {
            val q = query.trim().lowercase()
            val matched = if (q.isEmpty()) cities
            else cities.filter { it.name.lowercase().contains(q) || it.state.lowercase().contains(q) }
            return matched.groupBy { it.state }
                .toSortedMap()
                .map { (state, list) ->
                    val whole = City(name = CityViewModel.allOfLabel(state), state = state, lat = 0.0, lng = 0.0)
                    state to (listOf(whole) + list.sortedBy { it.name })
                }
        }
}

class CityViewModel : ViewModel() {
    private val repo = Graph.repository
    private val _state = MutableStateFlow(CityPickerState())
    val state: StateFlow<CityPickerState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val geo = runCatching { repo.geo() }.getOrNull()
            _state.update { it.copy(cities = geo?.cities ?: emptyList(), loading = false) }
        }
        viewModelScope.launch {
            repo.city.collect { c -> _state.update { it.copy(current = c) } }
        }
    }

    fun onQueryChange(q: String) = _state.update { it.copy(query = q) }

    fun select(city: City, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.setCity(city.name, city.state)
            onDone()
        }
    }

    /** Resolve the nearest city from a fresh coarse fix. Requires the permission already granted. */
    fun useMyLocation(context: Context, onDone: () -> Unit) {
        _state.update { it.copy(locating = true, message = null) }
        viewModelScope.launch {
            val geo = runCatching { repo.geo() }.getOrNull()
            val nearest = geo?.let { LocationResolver.nearestCity(context, it.cities) }
            if (nearest != null) {
                repo.setCity(nearest.name, nearest.state)
                _state.update { it.copy(locating = false) }
                onDone()
            } else {
                _state.update {
                    it.copy(locating = false, message = "Couldn't read your location. Pick a city below.")
                }
            }
        }
    }

    companion object {
        /** Display name for a whole-state ("any district") selection. */
        fun allOfLabel(state: String) = "All of $state"
        fun isWholeState(name: String) = name.startsWith("All of ")
    }
}
