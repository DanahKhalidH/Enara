package com.example.enarah.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enarah.data.EnarahRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val city: String = ""
)

class ProfileViewModel(private val repository: EnarahRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        // Load the saved profile from Room so the fields are filled when the parent edits it.
        viewModelScope.launch {
            val saved = repository.getUserProfile() ?: return@launch
            _uiState.update { current ->
                if (current == ProfileUiState()) {
                    ProfileUiState(name = saved.name, email = saved.email, city = saved.city)
                } else {
                    current
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun onEmailChange(value: String) {
        // Spaces are removed while typing
        _uiState.update { it.copy(email = value.replace(" ", "")) }
    }

    fun onCityChange(value: String) {
        _uiState.update { it.copy(city = value) }
    }

    // Saves the profile in Room and returns the trimmed values.
    fun saveProfile(): ProfileUiState {
        val trimmed = _uiState.value.let {
            ProfileUiState(name = it.name.trim(), email = it.email.trim(), city = it.city.trim())
        }
        _uiState.value = trimmed
        viewModelScope.launch {
            // NonCancellable: the save finishes even if the screen closes right after the click.
            withContext(NonCancellable) {
                repository.saveUserProfile(trimmed.name, trimmed.email, trimmed.city)
            }
        }
        return trimmed
    }
}
