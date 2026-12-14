package com.example.enarah.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.enarah.R
import com.example.enarah.data.SampleData
import com.example.enarah.data.School
import com.example.enarah.navigation.ScreenRoutes
import com.example.enarah.ui.components.*
import com.example.enarah.ui.theme.*
import com.example.enarah.ui.viewmodel.AppViewModelProvider
import com.example.enarah.ui.viewmodel.HomeViewModel

// Route: holds the ViewModel, collects its state and passes events to it.
@Composable
fun HomeRoute(
    onNavigate: (String) -> Unit,
    onEditProfile: () -> Unit,
    onQuickLevelSelect: (String) -> Unit,
    onOpenLevelsGuide: () -> Unit,
    onOpenSchoolDetails: (String) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        userName = uiState.userName,
        schools = uiState.schools,
        onNavigate = onNavigate,
        onEditProfile = onEditProfile,
        onQuickLevelSelect = onQuickLevelSelect,
        onOpenLevelsGuide = onOpenLevelsGuide,
        onOpenSchoolDetails = onOpenSchoolDetails,
        onToggleFavorite = viewModel::toggleFavorite
    )
}

// Screen: draws the UI from the data it receives and sends events through callbacks.
@Composable
fun HomeScreen(
    userName: String,
    schools: List<School>,
    onNavigate: (String) -> Unit,
    onEditProfile: () -> Unit = {},
    onQuickLevelSelect: (String) -> Unit,
    onOpenLevelsGuide: () -> Unit,
    onOpenSchoolDetails: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val favoriteCount = schools.count { it.isFavorite }
    val defaultName = stringResource(R.string.home_default_name)
    val displayName = userName.ifBlank { defaultName }.substringBefore(" ")

    Scaffold(
        containerColor = BackgroundLight,
        bottomBar = { EnarahBottomNavBar(currentRoute = ScreenRoutes.Home.route, onNavigate = onNavigate) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // الترويسة مع اللوقو المصغر وإمكانية تعديل الملف الشخصي عند الضغط
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditProfile() },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.home_greeting_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = stringResource(R.string.home_hello, displayName),
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                    }
                    EnarahMiniLogo(size = 46.dp)
                }
            }

            // شريط البحث السريع
            item {
                Surface(
                    onClick = { onNavigate(ScreenRoutes.SearchSchools.route) },
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderSubtle),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = TealPrimary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(stringResource(R.string.home_search_placeholder), color = TextSecondary, fontSize = 15.sp)
                    }
                }
            }

            // البحث السريع بالمستوى + زر Search Schools
            item {
                Text(stringResource(R.string.home_quick_search_title), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AUTISM_LEVEL_OPTIONS.forEach { level ->
                        FilterChip(
                            selected = false,
                            onClick = { onQuickLevelSelect(level) },
                            label = { Text(optionLabel(level), fontWeight = FontWeight.Medium) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SurfaceWhite,
                                labelColor = TextPrimary
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                EnarahPrimaryButton(
                    text = stringResource(R.string.search_schools_button),
                    onClick = { onNavigate(ScreenRoutes.SearchSchools.route) }
                )
            }

            // بطاقتي Levels guide و Favorites
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickGuideCard(
                        title = stringResource(R.string.home_levels_guide_title),
                        subtitle = stringResource(R.string.home_levels_guide_subtitle),
                        icon = Icons.Outlined.MenuBook,
                        onClick = onOpenLevelsGuide,
                        modifier = Modifier.weight(1f)
                    )
                    QuickGuideCard(
                        title = stringResource(R.string.favorites_title),
                        subtitle = stringResource(R.string.favorites_count, favoriteCount),
                        icon = Icons.Outlined.FavoriteBorder,
                        onClick = { onNavigate(ScreenRoutes.Favorites.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // الأعلى تقييماً
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.home_top_rated), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    TextButton(onClick = { onNavigate(ScreenRoutes.SearchResults.route) }) {
                        Text(stringResource(R.string.home_see_all), color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            items(schools.take(2), key = { it.id }) { school ->
                SchoolCard(
                    school = school,
                    onClick = { onOpenSchoolDetails(school.id) },
                    onFavoriteClick = { onToggleFavorite(school.id) }
                )
            }

            // بطاقة المفضلة المختصرة
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = TealLightTint,
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(ScreenRoutes.Favorites.route) }
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(stringResource(R.string.favorites_title), fontWeight = FontWeight.Bold, color = TealPrimary, fontSize = 16.sp)
                            Text(stringResource(R.string.favorites_count, favoriteCount), fontSize = 13.sp, color = TextSecondary)
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SurfaceWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = TealPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun QuickGuideCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderSubtle),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TealLightTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    EnarahTheme {
        HomeScreen(
            userName = "Danah Khalid",
            schools = SampleData.schools,
            onNavigate = {},
            onEditProfile = {},
            onQuickLevelSelect = {},
            onOpenLevelsGuide = {},
            onOpenSchoolDetails = {},
            onToggleFavorite = {}
        )
    }
}