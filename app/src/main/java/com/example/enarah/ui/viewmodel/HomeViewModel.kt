package com.example.enarah.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enarah.data.EnarahRepository
import com.example.enarah.data.School
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val userName: String = "",
    val schools: List<School> = emptyList()
)

class HomeViewModel(private val repository: EnarahRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.userProfile,
        repository.schools
    ) { profile, schools ->
        HomeUiState(userName = profile?.name.orEmpty(), schools = schools)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HomeUiState()
    )

    fun toggleFavorite(schoolId: String) {
        viewModelScope.launch { repository.toggleFavorite(schoolId) }
    }
}

const val STOP_TIMEOUT_MILLIS = 5_000L
