package com.example.enarah.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enarah.data.EnarahRepository
import com.example.enarah.data.School
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(private val repository: EnarahRepository) : ViewModel() {

    // null = still loading from Room
    val favoriteSchools: StateFlow<List<School>?> = repository.favoriteSchools.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = null
    )

    fun removeFavorite(schoolId: String) {
        viewModelScope.launch { repository.toggleFavorite(schoolId) }
    }
}
