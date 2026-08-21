package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.model.UserCustomization

private val GlassDarkColorScheme = darkColorScheme(
    primary = GlassCyberCyan,
    secondary = GlassCyberPurple,
    tertiary = GlassCyberBlue,
    background = GlassDarkBgStart,
    surface = Color(0xFF0F172A),
    onPrimary = Color(0xFF041014),
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

private val GlassLightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    secondary = Color(0xFF0369A1),
    tertiary = Color(0xFF0EA5E9),
    background = GlassLightBgStart,
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

@Composable
fun MyApplicationTheme(
    customization: UserCustomization = UserCustomization(),
    content: @Composable () -> Unit
) {
    val isLight = customization.themePreset.isLight
    val colorScheme = if (isLight) GlassLightColorScheme else GlassDarkColorScheme

    ProvideGlassTheme(customization = customization) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GlassTypography,
            content = content
        )
    }
}
