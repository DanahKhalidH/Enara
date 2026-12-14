package com.example.enarah.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.enarah.R
import com.example.enarah.data.ParentReview
import com.example.enarah.data.SampleData
import com.example.enarah.data.School
import com.example.enarah.ui.components.*
import com.example.enarah.ui.theme.*
import com.example.enarah.ui.viewmodel.AppViewModelProvider
import com.example.enarah.ui.viewmodel.ReviewFormState
import com.example.enarah.ui.viewmodel.ReviewsViewModel

// Route: reads the school and its reviews from Room through the ViewModel and passes events to it.
@Composable
fun ReviewsRoute(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: ReviewsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val school = uiState.school
    if (school == null) {
        EnarahLoading()
        return
    }

    // Texts saved with a new review come from strings.xml
    val defaultAuthorName = stringResource(R.string.reviews_default_author)
    val childLevelLabel = stringResource(
        R.string.reviews_parent_of_level_child,
        optionLabel(uiState.form.selectedChildLevel).lowercase()
    )

    ReviewsScreen(
        school = school,
        reviews = uiState.reviews,
        form = uiState.form,
        onBack = onBack,
        onNavigate = onNavigate,
        onWriteReview = viewModel::openAddDialog,
        onDismissDialog = viewModel::dismissAddDialog,
        onCommentChange = viewModel::onCommentChange,
        onStarsSelected = viewModel::onStarsSelected,
        onChildLevelSelected = viewModel::onChildLevelSelected,
        onSubmitReview = { viewModel.submitReview(defaultAuthorName = defaultAuthorName, childLevelLabel = childLevelLabel) }
    )
}

// Screen: draws the reviews and the "Write a Review" dialog from the state it receives.
@Composable
fun ReviewsScreen(
    school: School,
    reviews: List<ParentReview>,
    form: ReviewFormState,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onWriteReview: () -> Unit,
    onDismissDialog: () -> Unit,
    onCommentChange: (String) -> Unit,
    onStarsSelected: (Int) -> Unit,
    onChildLevelSelected: (String) -> Unit,
    onSubmitReview: () -> Unit
) {
    Scaffold(
        containerColor = BackgroundLight,
        topBar = { EnarahTopBar(title = stringResource(R.string.reviews_title), onBack = onBack) },
        bottomBar = { EnarahBottomNavBar(currentRoute = "", onNavigate = onNavigate) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 20.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                schoolTitle(school.name, R.string.school_name_inclusive_school),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                stringResource(R.string.reviews_based_on, school.reviewCount),
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = AmberAccent)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(school.rating, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TealPrimary)
                        }
                    }
                }
            }

            if (reviews.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.reviews_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }

            items(reviews, key = { it.id }) { review ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        LevelBadge(review.childLevelLabel)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(review.comment, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        // Author name and star rating are shown separately
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(review.authorName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TealPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            val starsDescription = stringResource(R.string.reviews_stars_cd, review.rating)
                            Row(modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = starsDescription }) {
                                (1..5).forEach { star ->
                                    Icon(
                                        imageVector = if (star <= review.rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = null,
                                        tint = AmberAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                EnarahPrimaryButton(text = stringResource(R.string.reviews_write), onClick = onWriteReview)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (form.showAddDialog) {
        AlertDialog(
            onDismissRequest = onDismissDialog,
            title = { Text(stringResource(R.string.reviews_write)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { onStarsSelected(star) }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = if (star <= form.selectedStars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = pluralStringResource(R.plurals.cd_stars, star, star),
                                    tint = AmberAccent
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AUTISM_LEVEL_OPTIONS.forEach { lvl ->
                            FilterChip(
                                selected = form.selectedChildLevel == lvl,
                                onClick = { onChildLevelSelected(lvl) },
                                label = { Text(optionLabel(lvl), fontSize = 12.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = form.newComment,
                        onValueChange = onCommentChange,
                        placeholder = { Text(stringResource(R.string.reviews_comment_placeholder, school.name)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onSubmitReview) {
                    Text(stringResource(R.string.reviews_submit), color = TealPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDialog) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ReviewsScreenPreview() {
    EnarahTheme {
        ReviewsScreen(
            school = SampleData.schools.first(),
            reviews = SampleData.reviews,
            form = ReviewFormState(),
            onBack = {},
            onNavigate = {},
            onWriteReview = {},
            onDismissDialog = {},
            onCommentChange = {},
            onStarsSelected = {},
            onChildLevelSelected = {},
            onSubmitReview = {}
        )
    }
}
