package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.data.model.GlassThemePreset
import com.example.data.model.UserCustomization

data class GlassThemeTokens(
    val preset: GlassThemePreset,
    val backgroundBrush: Brush,
    val cardBackground: Color,
    val cardBorder: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val myBubbleBackground: Color,
    val otherBubbleBackground: Color,
    val bubbleBorder: Color,
    val isLight: Boolean
)

val LocalGlassTokens = staticCompositionLocalOf {
    val defaultPreset = GlassThemePreset.IOS_CRYSTAL
    GlassThemeTokens(
        preset = defaultPreset,
        backgroundBrush = Brush.verticalGradient(
            listOf(defaultPreset.bgGradientStart, defaultPreset.bgGradientMid, defaultPreset.bgGradientEnd)
        ),
        cardBackground = defaultPreset.glassCardBg,
        cardBorder = defaultPreset.glassBorderColor,
        primaryAccent = defaultPreset.primaryAccent,
        secondaryAccent = defaultPreset.secondaryAccent,
        textPrimary = Color.White,
        textSecondary = Color(0xFF94A3B8),
        myBubbleBackground = defaultPreset.bubbleMyBg,
        otherBubbleBackground = defaultPreset.bubbleOtherBg,
        bubbleBorder = Color(0x40FFFFFF),
        isLight = false
    )
}

val LocalCustomization = staticCompositionLocalOf { UserCustomization() }

@Composable
fun ProvideGlassTheme(
    customization: UserCustomization,
    content: @Composable () -> Unit
) {
    val preset = customization.themePreset
    val isLight = preset.isLight

    // Compute transparency scale based on glassTransparency factor (higher = clearer and more translucent)
    val alphaScale = (1.15f - customization.glassTransparency * 0.4f).coerceIn(0.4f, 1.2f)
    val cardBg = preset.glassCardBg.copy(alpha = (preset.glassCardBg.alpha * alphaScale).coerceIn(0.04f, 0.85f))

    val tokens = GlassThemeTokens(
        preset = preset,
        backgroundBrush = Brush.verticalGradient(
            listOf(preset.bgGradientStart, preset.bgGradientMid, preset.bgGradientEnd)
        ),
        cardBackground = cardBg,
        cardBorder = preset.glassBorderColor,
        primaryAccent = preset.primaryAccent,
        secondaryAccent = preset.secondaryAccent,
        textPrimary = if (isLight) Color(0xFF0F172A) else Color(0xFFF8FAFC),
        textSecondary = if (isLight) Color(0xFF475569) else Color(0xFFA1ADC0),
        myBubbleBackground = preset.bubbleMyBg,
        otherBubbleBackground = preset.bubbleOtherBg.copy(alpha = (preset.bubbleOtherBg.alpha * alphaScale).coerceIn(0.08f, 0.75f)),
        bubbleBorder = preset.glassBorderColor.copy(alpha = 0.55f),
        isLight = isLight
    )

    CompositionLocalProvider(
        LocalGlassTokens provides tokens,
        LocalCustomization provides customization,
        content = content
    )
}
