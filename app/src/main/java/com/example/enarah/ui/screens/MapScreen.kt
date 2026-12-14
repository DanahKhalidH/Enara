package com.example.enarah.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.enarah.R
import com.example.enarah.data.SampleData
import com.example.enarah.data.School
import com.example.enarah.navigation.ScreenRoutes
import com.example.enarah.ui.components.EnarahBottomNavBar
import com.example.enarah.ui.components.EnarahLoading
import com.example.enarah.ui.components.schoolTitle
import com.example.enarah.ui.theme.*
import com.example.enarah.ui.viewmodel.AppViewModelProvider
import com.example.enarah.ui.viewmodel.MapViewModel

// Route: the map state (search text and selected pin) is kept in MapViewModel.
@Composable
fun MapRoute(
    onOpenSchoolDetails: (String) -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: MapViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        EnarahLoading()
        return
    }

    MapScreen(
        schools = uiState.schools,
        locationQuery = uiState.query,
        selectedIndex = uiState.selectedIndex,
        onQueryChange = viewModel::onQueryChange,
        onSelectSchool = viewModel::onSelectSchool,
        onOpenSchoolDetails = onOpenSchoolDetails,
        onNavigate = onNavigate
    )
}

// Screen: draws the map, pins and card from the state it receives and sends events through callbacks.
// "schools" is the list after the search (filtered in MapViewModel).
@Composable
fun MapScreen(
    schools: List<School>,
    locationQuery: String,
    selectedIndex: Int,
    onQueryChange: (String) -> Unit,
    onSelectSchool: (Int) -> Unit,
    onOpenSchoolDetails: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val filteredSchools = schools
    val safeIndex = selectedIndex.coerceIn(0, (filteredSchools.size - 1).coerceAtLeast(0))
    // null when the search has no results
    val activeSchool = filteredSchools.getOrNull(safeIndex)

    Scaffold(
        bottomBar = { EnarahBottomNavBar(currentRoute = ScreenRoutes.Map.route, onNavigate = onNavigate) }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFE6EFEF))
        ) {
            // رسم شبكة شوارع ومنطقة مائية مطابقة لتصميم الخريطة في Figma (صفحة 14)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val roadColor = Color.White.copy(alpha = 0.85f)
                val parkColor = Color(0xFFD9E8DF)
                val waterColor = Color(0xFFCDE2EB)

                // منطقة خضراء وبحرية
                drawRect(
                    color = parkColor,
                    topLeft = Offset(size.width * 0.34f, 0f),
                    size = Size(size.width * 0.32f, size.height * 0.32f)
                )
                drawRect(
                    color = waterColor,
                    topLeft = Offset(size.width * 0.68f, size.height * 0.58f),
                    size = Size(size.width * 0.32f, size.height * 0.42f)
                )

                // شوارع أفقية وعمودية
                val roadWidth = 14.dp.toPx()
                drawRect(roadColor, Offset(size.width * 0.32f, 0f), Size(roadWidth, size.height))
                drawRect(roadColor, Offset(size.width * 0.67f, 0f), Size(roadWidth, size.height))
                drawRect(roadColor, Offset(0f, size.height * 0.31f), Size(size.width, roadWidth))
                drawRect(roadColor, Offset(0f, size.height * 0.63f), Size(size.width, roadWidth))
            }

            // شريط البحث العلوي التفاعلي
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                shape = RoundedCornerShape(50),
                color = SurfaceWhite,
                shadowElevation = 6.dp
            ) {
                TextField(
                    value = locationQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text(stringResource(R.string.map_search_placeholder), color = TextSecondary, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = TealPrimary) },
                    trailingIcon = {
                        if (locationQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_clear_search), tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // دبابيس المدارس: كل دبوس ينحط حسب إحداثيات المدرسة (latitude / longitude)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 40.dp, end = 40.dp, top = 130.dp, bottom = 210.dp)
            ) {
                val mapWidth = constraints.maxWidth
                val mapHeight = constraints.maxHeight
                filteredSchools.forEachIndexed { index, school ->
                    val latitude = school.latitude ?: return@forEachIndexed
                    val longitude = school.longitude ?: return@forEachIndexed
                    val isSelected = index == safeIndex
                    // Longitude -> x (west to east), latitude -> y (north is up)
                    val x = ((longitude - MAP_MIN_LONGITUDE) / (MAP_MAX_LONGITUDE - MAP_MIN_LONGITUDE)).coerceIn(0.0, 1.0)
                    val y = ((MAP_MAX_LATITUDE - latitude) / (MAP_MAX_LATITUDE - MAP_MIN_LATITUDE)).coerceIn(0.0, 1.0)
                    Column(
                        modifier = Modifier
                            .offset { IntOffset((x * mapWidth).toInt(), (y * mapHeight).toInt()) }
                            // The bottom center of the pin sits exactly on the school position
                            .layout { measurable, layoutConstraints ->
                                val placeable = measurable.measure(layoutConstraints)
                                layout(placeable.width, placeable.height) {
                                    placeable.place(-placeable.width / 2, -placeable.height)
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isSelected) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = TextPrimary,
                                shadowElevation = 4.dp,
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Text(
                                    text = school.name,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 32.dp else 24.dp)
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .background(if (isSelected) AmberAccent else TealPrimary)
                                .border(3.dp, Color.White, CircleShape)
                                .clickable(onClickLabel = school.name) { onSelectSchool(index) }
                        )
                    }
                }
            }

            // البطاقة السفلية العائمة للمدرسة المختارة
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.BottomCenter),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceWhite,
                shadowElevation = 10.dp
            ) {
                if (activeSchool == null) {
                    Text(
                        text = stringResource(R.string.map_no_results),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(22.dp)
                    )
                } else Column(modifier = Modifier.padding(18.dp)) {
                    Text(schoolTitle(activeSchool.name, R.string.school_name_school), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        text = stringResource(
                            R.string.school_location_subtitle,
                            activeSchool.city,
                            activeSchool.levels.joinToString(", "),
                            activeSchool.type
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenSchoolDetails(activeSchool.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                        ) {
                            Text(stringResource(R.string.map_view_details), fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                val query = Uri.encode(schoolMapQuery(activeSchool))
                                val mapIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
                                )
                                try {
                                    context.startActivity(mapIntent)
                                } catch (_: Exception) {
                                    Toast.makeText(context, context.getString(R.string.maps_app_not_found), Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, TealPrimary)
                        ) {
                            Text(stringResource(R.string.map_get_directions), color = TealPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

// Map area (Dammam). The pins are placed inside this box.
private const val MAP_MIN_LATITUDE = 26.385
private const val MAP_MAX_LATITUDE = 26.445
private const val MAP_MIN_LONGITUDE = 50.060
private const val MAP_MAX_LONGITUDE = 50.130

@Preview(showBackground = true)
@Composable
private fun MapScreenPreview() {
    EnarahTheme {
        MapScreen(
            schools = SampleData.schools,
            locationQuery = "",
            selectedIndex = 0,
            onQueryChange = {},
            onSelectSchool = {},
            onOpenSchoolDetails = {},
            onNavigate = {}
        )
    }
}
