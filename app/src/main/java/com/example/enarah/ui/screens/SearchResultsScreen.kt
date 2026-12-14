package com.example.enarah.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.enarah.R
import com.example.enarah.data.SampleData
import com.example.enarah.data.School
import com.example.enarah.ui.components.*
import com.example.enarah.ui.theme.*
import com.example.enarah.ui.viewmodel.ANY_OPTION
import com.example.enarah.ui.viewmodel.SearchViewModel

// Route: uses the shared SearchViewModel. The filtering is done in the ViewModel, not in the screen.
@Composable
fun SearchResultsRoute(
    viewModel: SearchViewModel,
    onBack: () -> Unit,
    onModifyFilters: () -> Unit,
    onOpenSchoolDetails: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()

    val loadedResults = results
    if (loadedResults == null) {
        EnarahLoading()
        return
    }

    SearchResultsScreen(
        schools = loadedResults,
        query = filters.query,
        selectedCity = filters.city,
        selectedLevel = filters.level,
        selectedType = filters.type,
        onClearCity = viewModel::clearCity,
        onClearLevel = viewModel::clearLevel,
        onClearType = viewModel::clearType,
        onBack = onBack,
        onModifyFilters = onModifyFilters,
        onClearFilters = viewModel::clearAllFilters,
        onOpenSchoolDetails = onOpenSchoolDetails,
        onToggleFavorite = viewModel::toggleFavorite,
        onNavigate = onNavigate
    )
}

// Screen: shows the results it receives (already filtered) and sends events through callbacks.
@Composable
fun SearchResultsScreen(
    schools: List<School>,
    query: String,
    selectedCity: String,
    selectedLevel: String,
    selectedType: String,
    onClearCity: () -> Unit,
    onClearLevel: () -> Unit,
    onClearType: () -> Unit,
    onBack: () -> Unit,
    onModifyFilters: () -> Unit,
    onClearFilters: () -> Unit,
    onOpenSchoolDetails: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    // The list is already filtered by SearchViewModel (search text + city + level + type).
    val filtered = schools

    Scaffold(
        containerColor = BackgroundLight,
        topBar = { EnarahTopBar(title = stringResource(R.string.results_title), onBack = onBack) },
        bottomBar = { EnarahBottomNavBar(currentRoute = "", onNavigate = onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 20.dp)
                .fillMaxSize()
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (selectedLevel != ANY_OPTION) RemovableFilterChip(optionLabel(selectedLevel), onClearLevel)
                if (selectedCity != ANY_OPTION) RemovableFilterChip(optionLabel(selectedCity), onClearCity)
                if (selectedType != ANY_OPTION) RemovableFilterChip(optionLabel(selectedType), onClearType)
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SearchOff,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(stringResource(R.string.results_empty_title), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.results_empty_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    EnarahPrimaryButton(text = stringResource(R.string.results_modify_filters), onClick = onModifyFilters)
                    TextButton(onClick = onClearFilters) {
                        Text(stringResource(R.string.results_clear_filters), color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.results_count, filtered.size), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    TextButton(onClick = onModifyFilters) {
                        Text(stringResource(R.string.results_modify), color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(filtered, key = { it.id }) { school ->
                        SchoolCard(
                            school = school,
                            onClick = { onOpenSchoolDetails(school.id) },
                            onFavoriteClick = { onToggleFavorite(school.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RemovableFilterChip(text: String, onRemove: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = TealPrimary,
        modifier = Modifier.clickable { onRemove() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_remove_filter), tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchResultsScreenPreview() {
    EnarahTheme {
        SearchResultsScreen(SampleData.schools, "", "Dammam", "Level 2", "Any", {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}