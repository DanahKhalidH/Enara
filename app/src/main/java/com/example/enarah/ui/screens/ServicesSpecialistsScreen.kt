package com.example.enarah.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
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
import com.example.enarah.ui.components.EnarahTopBar
import com.example.enarah.ui.theme.*
import com.example.enarah.ui.viewmodel.AppViewModelProvider
import com.example.enarah.ui.viewmodel.SchoolViewModel

// Route: reads the school (by the schoolId in the route) from the ViewModel and passes it to the screen.
@Composable
fun ServicesSpecialistsRoute(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: SchoolViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val school by viewModel.school.collectAsStateWithLifecycle()

    val loadedSchool = school
    if (loadedSchool == null) {
        EnarahLoading()
        return
    }

    ServicesSpecialistsScreen(
        school = loadedSchool,
        onBack = onBack,
        onNavigate = onNavigate
    )
}

// Screen: draws the school it receives and sends events through callbacks.
@Composable
fun ServicesSpecialistsScreen(
    school: School,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    Scaffold(
        containerColor = BackgroundLight,
        topBar = { EnarahTopBar(title = stringResource(R.string.services_title), onBack = onBack) },
        bottomBar = { EnarahBottomNavBar(currentRoute = ScreenRoutes.Home.route, onNavigate = onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 20.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(stringResource(R.string.services_available), style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    school.services.forEach { service ->
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = TealPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(service, fontSize = 15.sp, color = TextPrimary)
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(stringResource(R.string.services_specialists), style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    school.specialists.forEach { specialist ->
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Person, contentDescription = null, tint = TealPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(specialist, fontSize = 15.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ServicesSpecialistsScreenPreview() {
    EnarahTheme { ServicesSpecialistsScreen(SampleData.schools.first(), {}, {}) }
}