package com.example.enarah.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enarah.data.EnarahRepository
import com.example.enarah.data.School
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val ANY_OPTION = "Any"

data class SearchFilters(
    val query: String = "",
    val city: String = "Dammam",
    val level: String = "Level 2",
    val type: String = ANY_OPTION
)

// Shared by Search Schools, Filters and Search Results, so the search text and filters stay the same on the three screens.
class SearchViewModel(private val repository: EnarahRepository) : ViewModel() {

    private val _filters = MutableStateFlow(SearchFilters())
    val filters: StateFlow<SearchFilters> = _filters.asStateFlow()

    // null = still loading from Room
    val results: StateFlow<List<School>?> = combine(repository.schools, _filters) { schools, filters ->
        schools.filter { school ->
            val matchesName = filters.query.isBlank() || school.name.contains(filters.query, ignoreCase = true)
            val matchesCity = filters.city == ANY_OPTION || school.city.equals(filters.city, ignoreCase = true)
            val matchesLevel = filters.level == ANY_OPTION || school.levels.contains(filters.level)
            val matchesType = filters.type == ANY_OPTION || school.type.equals(filters.type, ignoreCase = true)
            matchesName && matchesCity && matchesLevel && matchesType
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = null
    )

    fun onQueryChange(query: String) {
        _filters.update { it.copy(query = query) }
    }

    fun clearCity() {
        _filters.update { it.copy(city = ANY_OPTION) }
    }

    fun clearLevel() {
        _filters.update { it.copy(level = ANY_OPTION) }
    }

    fun clearType() {
        _filters.update { it.copy(type = ANY_OPTION) }
    }

    fun applyFilters(city: String, level: String, type: String) {
        _filters.update { it.copy(city = city, level = level, type = type) }
    }

    fun clearAllFilters() {
        _filters.value = SearchFilters(query = "", city = ANY_OPTION, level = ANY_OPTION, type = ANY_OPTION)
    }

    fun selectLevel(level: String) {
        _filters.update { it.copy(level = level) }
    }

    // Uses the parent's preferred city from the profile as the city filter.
    fun usePreferredCity(city: String) {
        if (city.isNotBlank()) {
            _filters.update { it.copy(city = city) }
        }
    }

    fun toggleFavorite(schoolId: String) {
        viewModelScope.launch { repository.toggleFavorite(schoolId) }
    }
}
