package com.bikeprice.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bikeprice.tracker.data.Bike
import com.bikeprice.tracker.data.GeoConfig
import com.bikeprice.tracker.data.Graph
import com.bikeprice.tracker.data.SortOrder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BrowseState(
    val query: String = "",
    val brand: String? = null,
    val segment: String? = null,
    val type: String = "bike", // "bike" | "car"
    val sort: SortOrder = SortOrder.POPULARITY,
    val brands: List<String> = emptyList(),
    val segments: List<String> = emptyList(),
    val items: List<Bike> = emptyList(),
    val page: Int = 1,
    val total: Int = 0,
    val loading: Boolean = true,
    val loadingMore: Boolean = false,
    val error: String? = null,
    val cityName: String = "",
    val cityState: String = "",
    val geo: GeoConfig? = null,
) {
    val endReached: Boolean get() = items.size >= total
}

class BrowseViewModel : ViewModel() {
    private val repo = Graph.repository
    private val _state = MutableStateFlow(BrowseState())
    val state: StateFlow<BrowseState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadFilters("bike")
        viewModelScope.launch {
            val g = runCatching { repo.geo() }.getOrNull()
            _state.update { it.copy(geo = g) }
        }
        viewModelScope.launch {
            repo.city.collect { c -> _state.update { it.copy(cityName = c.name, cityState = c.state) } }
        }
        reload()
    }

    /** Brands + segments differ between bikes and cars, so they're loaded per type. */
    private fun loadFilters(type: String) {
        viewModelScope.launch {
            runCatching { repo.brands(type) to repo.segments(type) }
                .onSuccess { (b, s) -> _state.update { it.copy(brands = b, segments = s) } }
        }
    }

    fun setType(t: String) {
        if (_state.value.type == t) return
        // Switching vehicle type: the brand/segment filters no longer apply.
        _state.update { it.copy(type = t, brand = null, segment = null) }
        loadFilters(t)
        reload()
    }

    fun onQueryChange(q: String) {
        _state.update { it.copy(query = q) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300) // debounce
            reload()
        }
    }

    fun setBrand(b: String?) { _state.update { it.copy(brand = b) }; reload() }
    fun setSegment(s: String?) { _state.update { it.copy(segment = s) }; reload() }
    fun setSort(s: SortOrder) { _state.update { it.copy(sort = s) }; reload() }

    fun reload() {
        val s = _state.value
        _state.update { it.copy(loading = true, error = null, page = 1) }
        viewModelScope.launch {
            runCatching {
                repo.catalog(q = s.query, brand = s.brand, segment = s.segment, sort = s.sort, page = 1, type = s.type)
            }.onSuccess { pageData ->
                _state.update {
                    it.copy(items = pageData.items, total = pageData.total, page = 1, loading = false)
                }
            }.onFailure { e ->
                _state.update { it.copy(loading = false, error = e.message ?: "Couldn't load bikes") }
            }
        }
    }

    fun loadMore() {
        val s = _state.value
        if (s.loading || s.loadingMore || s.endReached) return
        _state.update { it.copy(loadingMore = true) }
        viewModelScope.launch {
            runCatching {
                repo.catalog(q = s.query, brand = s.brand, segment = s.segment, sort = s.sort, page = s.page + 1, type = s.type)
            }.onSuccess { pageData ->
                _state.update {
                    it.copy(items = it.items + pageData.items, page = it.page + 1, loadingMore = false)
                }
            }.onFailure {
                _state.update { it.copy(loadingMore = false) }
            }
        }
    }
}
