package com.example.enarah.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.enarah.data.EnarahRepository
import com.example.enarah.data.ParentReview
import com.example.enarah.data.School
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewFormState(
    val showAddDialog: Boolean = false,
    val newComment: String = "",
    val selectedStars: Int = 5,
    val selectedChildLevel: String = "Level 1"
)

data class ReviewsUiState(
    val school: School? = null,
    val reviews: List<ParentReview> = emptyList(),
    val form: ReviewFormState = ReviewFormState()
)

class ReviewsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: EnarahRepository
) : ViewModel() {

    private val schoolId: String = savedStateHandle.get<String>(SCHOOL_ID_ARG) ?: DEFAULT_SCHOOL_ID

    private val form = MutableStateFlow(ReviewFormState())

    val uiState: StateFlow<ReviewsUiState> = combine(
        repository.school(schoolId),
        repository.reviews(schoolId),
        form
    ) { school, reviews, formState ->
        ReviewsUiState(school = school, reviews = reviews, form = formState)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ReviewsUiState()
    )

    fun openAddDialog() {
        form.update { it.copy(showAddDialog = true) }
    }

    fun dismissAddDialog() {
        form.update { it.copy(showAddDialog = false) }
    }

    fun onCommentChange(comment: String) {
        form.update { it.copy(newComment = comment) }
    }

    fun onStarsSelected(stars: Int) {
        form.update { it.copy(selectedStars = stars) }
    }

    fun onChildLevelSelected(level: String) {
        form.update { it.copy(selectedChildLevel = level) }
    }

    // The author is the parent's name from the saved profile (or "Parent" if there is none).
    // The stars are saved separately in rating, not inside the name.
    fun submitReview(defaultAuthorName: String, childLevelLabel: String) {
        val current = form.value
        if (current.newComment.isNotBlank()) {
            val comment = current.newComment.trim()
            val stars = current.selectedStars
            viewModelScope.launch {
                val authorName = repository.getUserProfile()?.name?.trim()
                    ?.takeIf { it.isNotEmpty() } ?: defaultAuthorName
                repository.addReview(
                    schoolId = schoolId,
                    authorName = authorName,
                    childLevelLabel = childLevelLabel,
                    comment = comment,
                    rating = stars
                )
            }
            form.update { it.copy(newComment = "", showAddDialog = false) }
        } else {
            form.update { it.copy(showAddDialog = false) }
        }
    }
}
