package com.example.enarah.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enarah.data.AutismLevelInfo
import com.example.enarah.data.EnarahRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AutismLevelGuideViewModel(repository: EnarahRepository) : ViewModel() {

    val levels: StateFlow<List<AutismLevelInfo>> = repository.autismLevels.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )
}
