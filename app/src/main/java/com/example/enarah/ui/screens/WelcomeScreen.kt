package com.example.enarah.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.enarah.R
import com.example.enarah.ui.components.EnarahConcentricLogo
import com.example.enarah.ui.components.EnarahPrimaryButton
import com.example.enarah.ui.theme.*

// Route: connects the screen to navigation. Welcome is a static screen, so it has no ViewModel.
@Composable
fun WelcomeRoute(onGetStarted: () -> Unit) {
    WelcomeScreen(onGetStarted = onGetStarted)
}

// Screen: only draws the UI and sends the click through a callback.
@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TealPrimary)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(28.dp))
        EnarahConcentricLogo()

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = SurfaceWhite
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.welcome_tagline),
                    fontSize = 16.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                EnarahPrimaryButton(text = stringResource(R.string.welcome_get_started), onClick = onGetStarted)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = stringResource(R.string.welcome_step), fontSize = 12.sp, color = TextSecondary)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    EnarahTheme { WelcomeScreen(onGetStarted = {}) }
}