package com.example.medo.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary             = MedicalBlueDark80,
    onPrimary           = androidx.compose.ui.graphics.Color(0xFF003380),
    primaryContainer    = MedicalBlueDarkContainer,
    onPrimaryContainer  = MedicalBlueDark80,
    secondary           = MedicalBlueDark60,
    onSecondary         = androidx.compose.ui.graphics.Color(0xFF003380),
    background          = androidx.compose.ui.graphics.Color(0xFF0F1924),
    surface             = androidx.compose.ui.graphics.Color(0xFF1A2636),
    onBackground        = androidx.compose.ui.graphics.Color(0xFFE8F0FE),
    onSurface           = androidx.compose.ui.graphics.Color(0xFFE8F0FE),
)

private val LightColorScheme = lightColorScheme(
    primary             = MedicalBlue,
    onPrimary           = androidx.compose.ui.graphics.Color.White,
    primaryContainer    = MedicalBlueContainer,
    onPrimaryContainer  = OnMedicalBlueContainer,
    secondary           = MedicalBlueLight,
    onSecondary         = androidx.compose.ui.graphics.Color.White,
    background          = SurfaceLight,
    surface             = androidx.compose.ui.graphics.Color.White,
    onBackground        = androidx.compose.ui.graphics.Color(0xFF1A1C1E),
    onSurface           = androidx.compose.ui.graphics.Color(0xFF1A1C1E),
)

@Composable
fun MedoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dezactivăm dynamic color – vrem culoarea noastră albastră medicală
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}