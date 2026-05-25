package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = CosmicPurpure,
    onPrimary = DeepCosmosBg,
    primaryContainer = NebulaSurface,
    onPrimaryContainer = TextMain,
    secondary = SynthCyan,
    onSecondary = DeepCosmosBg,
    tertiary = ScienceGreen,
    onTertiary = DeepCosmosBg,
    background = DeepCosmosBg,
    onBackground = TextMain,
    surface = NebulaSurface,
    onSurface = TextMain,
    surfaceVariant = NebulaSelectedSurface,
    onSurfaceVariant = TextSecondary,
    outline = LowAccent
  )

private val LightColorScheme = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF7C3AED), // Deep violet primary
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFF5F3FF),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF5B21B6),
    secondary = androidx.compose.ui.graphics.Color(0xFF0891B2), // Synth cyan matched
    onSecondary = androidx.compose.ui.graphics.Color.White,
    tertiary = androidx.compose.ui.graphics.Color(0xFF16A34A), // Science green matched
    onTertiary = androidx.compose.ui.graphics.Color.White,
    background = androidx.compose.ui.graphics.Color(0xFFF8FAFC), // Clean slate bg
    onBackground = androidx.compose.ui.graphics.Color(0xFF0F172A),
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = androidx.compose.ui.graphics.Color(0xFF0F172A),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFE2E8F0),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF475569),
    outline = androidx.compose.ui.graphics.Color(0xFF94A3B8)
)


@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme


  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
