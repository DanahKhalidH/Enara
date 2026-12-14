package com.example.enarah.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.enarah.R
import com.example.enarah.ui.components.AUTISM_LEVEL_OPTIONS
import com.example.enarah.ui.components.EnarahTopBar
import com.example.enarah.ui.components.optionLabel
import com.example.enarah.ui.theme.*
import com.example.enarah.ui.viewmodel.ANY_OPTION
import com.example.enarah.ui.viewmodel.SearchViewModel

// Route: keeps the chips the parent is choosing (not applied yet) and sends them to the shared SearchViewModel on Apply.
@Composable
fun FiltersRoute(
    viewModel: SearchViewModel,
    onBack: () -> Unit,
    onFiltersApplied: () -> Unit
) {
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    var city by rememberSaveable { mutableStateOf(filters.city) }
    var level by rememberSaveable { mutableStateOf(filters.level) }
    var type by rememberSaveable { mutableStateOf(filters.type) }

    FiltersScreen(
        city = city,
        level = level,
        type = type,
        onCitySelect = { city = it },
        onLevelSelect = { level = it },
        onTypeSelect = { type = it },
        onClearAll = {
            city = ANY_OPTION
            level = ANY_OPTION
            type = ANY_OPTION
        },
        onBack = onBack,
        onApplyFilters = {
            viewModel.applyFilters(city, level, type)
            onFiltersApplied()
        }
    )
}

// Screen: draws the chips from the values it receives and sends each choice through callbacks.
@Composable
fun FiltersScreen(
    city: String,
    level: String,
    type: String,
    onCitySelect: (String) -> Unit,
    onLevelSelect: (String) -> Unit,
    onTypeSelect: (String) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    onApplyFilters: () -> Unit
) {
    Scaffold(
        containerColor = BackgroundLight,
        topBar = { EnarahTopBar(title = stringResource(R.string.filters_title), onBack = onBack) },
        bottomBar = {
            Surface(color = SurfaceWhite, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onClearAll,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, TealPrimary)
                    ) {
                        Text(stringResource(R.string.filters_clear_all), color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onApplyFilters,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                    ) {
                        Text(stringResource(R.string.filters_apply), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 20.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            FilterChipGroup(
                title = stringResource(R.string.filters_city),
                options = listOf(ANY_OPTION, "Dammam", "Khobar"),
                selected = city,
                onSelect = onCitySelect
            )
            FilterChipGroup(
                title = stringResource(R.string.filters_autism_level),
                options = listOf(ANY_OPTION) + AUTISM_LEVEL_OPTIONS,
                selected = level,
                onSelect = onLevelSelect
            )
            FilterChipGroup(
                title = stringResource(R.string.filters_school_type),
                options = listOf(ANY_OPTION, "Public", "Private"),
                selected = type,
                onSelect = onTypeSelect
            )

            Text(
                text = stringResource(R.string.filters_hint),
                fontSize = 13.sp,
                color = TextSecondary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterChipGroup(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                val isSelected = option == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(option) },
                    label = {
                        Text(
                            if (option == ANY_OPTION) stringResource(R.string.filters_any_title, title) else optionLabel(option)
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TealPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = SurfaceWhite,
                        labelColor = TextPrimary
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FiltersScreenPreview() {
    EnarahTheme {
        FiltersScreen(
            city = "Dammam",
            level = "Level 2",
            type = "Any",
            onCitySelect = {},
            onLevelSelect = {},
            onTypeSelect = {},
            onClearAll = {},
            onBack = {},
            onApplyFilters = {}
        )
    }
}