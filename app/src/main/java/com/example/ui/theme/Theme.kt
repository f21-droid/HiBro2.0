package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CyberGreen,
    secondary = TerminalGreen,
    tertiary = SolarLime,
    background = DeepMintForest,
    surface = CozyDarkSurface,
    onPrimary = Color(0xFF020704),
    onSecondary = Color.White,
    onTertiary = Color(0xFF020704),
    onBackground = Color(0xFFE2EBE5),
    onSurface = Color(0xFFF3FAF6)
)

private val LightColorScheme = lightColorScheme(
    primary = TerminalGreen,
    secondary = CyberGreen,
    tertiary = PulseAmber,
    background = CozyCreamMint,
    surface = CozyLightSurface,
    onPrimary = Color.White,
    onSecondary = Color(0xFF020704),
    onTertiary = Color.White,
    onBackground = Color(0xFF0F1E16),
    onSurface = Color(0xFF0C1410)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
