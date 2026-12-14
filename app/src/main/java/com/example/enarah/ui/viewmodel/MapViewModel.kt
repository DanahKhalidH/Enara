package com.example.enarah.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enarah.data.EnarahRepository
import com.example.enarah.data.School
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MapUiState(
    val isLoading: Boolean = true,
    val schools: List<School> = emptyList(),
    val query: String = "",
    val selectedIndex: Int = 0
)

class MapViewModel(
    savedStateHandle: SavedStateHandle,
    repository: EnarahRepository
) : ViewModel() {

    // Optional schoolId: when the map is opened for one school, its pin is selected first.
    private val initialSchoolId: String = savedStateHandle.get<String>(SCHOOL_ID_ARG).orEmpty()

    private val query = MutableStateFlow("")
    private val selectedIndex = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<MapUiState> = combine(
        repository.schools,
        query,
        selectedIndex
    ) { schools, currentQuery, selected ->
        val filtered = if (currentQuery.isBlank()) {
            schools
        } else {
            // No match = empty list, so the screen shows "No schools found" (not all schools).
            schools.filter {
                it.name.contains(currentQuery.trim(), ignoreCase = true) ||
                    it.city.contains(currentQuery.trim(), ignoreCase = true)
            }
        }
        val startIndex = filtered.indexOfFirst { it.id == initialSchoolId }.coerceAtLeast(0)
        val index = (selected ?: startIndex).coerceIn(0, (filtered.size - 1).coerceAtLeast(0))
        MapUiState(
            isLoading = false,
            schools = filtered,
            query = currentQuery,
            selectedIndex = index
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = MapUiState()
    )

    fun onQueryChange(value: String) {
        query.value = value
        selectedIndex.value = 0
    }

    fun onSelectSchool(index: Int) {
        selectedIndex.value = index
    }
}
