package com.bikeprice.tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bikeprice.tracker.data.Bike
import com.bikeprice.tracker.data.CompareItem
import com.bikeprice.tracker.data.GeoConfig
import com.bikeprice.tracker.data.Graph
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val MAX_COMPARE = 4

data class CompareState(
    val ids: List<String> = emptyList(),
    val items: List<CompareItem> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val query: String = "",
    val suggestions: List<Bike> = emptyList(),
    val cityName: String = "",
    val cityState: String = "",
    val geo: GeoConfig? = null,
)

class CompareViewModel : ViewModel() {
    private val repo = Graph.repository
    private val _state = MutableStateFlow(CompareState())
    val state: StateFlow<CompareState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            val g = runCatching { repo.geo() }.getOrNull()
            _state.update { it.copy(geo = g) }
        }
        viewModelScope.launch {
            repo.city.collect { c ->
                _state.update { it.copy(cityName = c.name, cityState = c.state) }
                reload()
            }
        }
    }

    fun onQueryChange(q: String) {
        _state.update { it.copy(query = q) }
        searchJob?.cancel()
        if (q.isBlank()) {
            _state.update { it.copy(suggestions = emptyList()) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(300)
            runCatching { repo.catalog(q = q, page = 1) }
                .onSuccess { page -> _state.update { it.copy(suggestions = page.items.take(6)) } }
        }
    }

    fun add(id: String) {
        val cur = _state.value.ids
        if (id in cur || cur.size >= MAX_COMPARE) return
        _state.update { it.copy(ids = cur + id, query = "", suggestions = emptyList()) }
        reload()
    }

    fun remove(id: String) {
        _state.update { it.copy(ids = it.ids - id) }
        reload()
    }

    private fun reload() {
        val ids = _state.value.ids
        if (ids.isEmpty()) {
            _state.update { it.copy(items = emptyList(), loading = false) }
            return
        }
        _state.update { it.copy(loading = true, error = null) }
        val city = _state.value.cityName.ifBlank { null }
        viewModelScope.launch {
            runCatching { repo.compare(ids, city) }
                .onSuccess { r -> _state.update { it.copy(items = r.items, loading = false) } }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
        }
    }
}
