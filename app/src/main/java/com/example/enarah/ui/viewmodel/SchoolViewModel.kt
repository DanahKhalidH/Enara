package com.example.enarah.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enarah.data.EnarahRepository
import com.example.enarah.data.School
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

const val SCHOOL_ID_ARG = "schoolId"
const val DEFAULT_SCHOOL_ID = "al_noor"

// One school, read from Room using the schoolId in the route.
// Used by School Details, Services & Specialists, Contact School and School Location.
class SchoolViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: EnarahRepository
) : ViewModel() {

    private val schoolId: String = savedStateHandle.get<String>(SCHOOL_ID_ARG) ?: DEFAULT_SCHOOL_ID

    // null = still loading from Room
    val school: StateFlow<School?> = repository.school(schoolId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = null
    )

    fun toggleFavorite() {
        viewModelScope.launch { repository.toggleFavorite(schoolId) }
    }
}
