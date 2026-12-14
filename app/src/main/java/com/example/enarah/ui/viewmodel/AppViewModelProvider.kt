package com.example.enarah.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.enarah.EnarahApplication

// Creates every ViewModel in the app and gives it the repository (and the navigation arguments when needed).
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { ProfileViewModel(enarahApplication().repository) }
        initializer { HomeViewModel(enarahApplication().repository) }
        initializer { SearchViewModel(enarahApplication().repository) }
        initializer { FavoritesViewModel(enarahApplication().repository) }
        initializer { AutismLevelGuideViewModel(enarahApplication().repository) }
        initializer { SchoolViewModel(createSavedStateHandle(), enarahApplication().repository) }
        initializer { ReviewsViewModel(createSavedStateHandle(), enarahApplication().repository) }
        initializer { MapViewModel(createSavedStateHandle(), enarahApplication().repository) }
    }
}

fun CreationExtras.enarahApplication(): EnarahApplication =
    this[APPLICATION_KEY] as EnarahApplication
