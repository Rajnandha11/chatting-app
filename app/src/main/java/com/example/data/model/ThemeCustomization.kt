package com.example.data.model

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class GlassThemePreset(
    val title: String,
    val description: String,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val tertiaryAccent: Color,
    val bgGradientStart: Color,
    val bgGradientMid: Color,
    val bgGradientEnd: Color,
    val glassCardBg: Color,
    val glassBorderColor: Color,
    val bubbleMyBg: Color,
    val bubbleOtherBg: Color,
    val isLight: Boolean = false
) {
    IOS_CRYSTAL(
        title = "iOS Liquid Glass",
        description = "Apple-grade ultra-clear liquid glass with pure specular refraction",
        primaryAccent = Color(0xFF0A84FF),
        secondaryAccent = Color(0xFF5E5CE6),
        tertiaryAccent = Color(0xFF64D2FF),
        bgGradientStart = Color(0xFF070C1E),
        bgGradientMid = Color(0xFF0D1738),
        bgGradientEnd = Color(0xFF050814),
        glassCardBg = Color(0x18FFFFFF),
        glassBorderColor = Color(0x55FFFFFF),
        bubbleMyBg = Color(0xD00A84FF),
        bubbleOtherBg = Color(0x22FFFFFF)
    ),
    CYBER_NEON(
        title = "Cyber Neon",
        description = "Futuristic neon cyan & electric purple glass with glowing edges",
        primaryAccent = Color(0xFF00F5D4),
        secondaryAccent = Color(0xFF7B2CBF),
        tertiaryAccent = Color(0xFF00BBF9),
        bgGradientStart = Color(0xFF060917),
        bgGradientMid = Color(0xFF0B1736),
        bgGradientEnd = Color(0xFF040816),
        glassCardBg = Color(0x1500F5D4),
        glassBorderColor = Color(0x4800F5D4),
        bubbleMyBg = Color(0x3500F5D4),
        bubbleOtherBg = Color(0x1C1B2845)
    ),
    MIDNIGHT_OBSIDIAN(
        title = "Midnight Obsidian",
        description = "Deep OLED pitch darkness with sapphire reflections",
        primaryAccent = Color(0xFF64DFDF),
        secondaryAccent = Color(0xFF48CAE4),
        tertiaryAccent = Color(0xFF5390D9),
        bgGradientStart = Color(0xFF02050D),
        bgGradientMid = Color(0xFF081022),
        bgGradientEnd = Color(0xFF010308),
        glassCardBg = Color(0x153B82F6),
        glassBorderColor = Color(0x4560A5FA),
        bubbleMyBg = Color(0x303B82F6),
        bubbleOtherBg = Color(0x1A1E293B)
    ),
    AURORA_BOREALIS(
        title = "Aurora Borealis",
        description = "Mystical arctic emerald, polar teal & cosmic magenta waves",
        primaryAccent = Color(0xFF2EC4B6),
        secondaryAccent = Color(0xFFFF9F1C),
        tertiaryAccent = Color(0xFFE71D36),
        bgGradientStart = Color(0xFF011220),
        bgGradientMid = Color(0xFF0B2433),
        bgGradientEnd = Color(0xFF011220),
        glassCardBg = Color(0x162EC4B6),
        glassBorderColor = Color(0x482EC4B6),
        bubbleMyBg = Color(0x342EC4B6),
        bubbleOtherBg = Color(0x1E142E3D)
    ),
    ROSE_QUARTZ(
        title = "Rose Quartz & Amber",
        description = "Warm crystalline luxury with sunset pink & golden highlights",
        primaryAccent = Color(0xFFFF70A6),
        secondaryAccent = Color(0xFFFF9770),
        tertiaryAccent = Color(0xFFFFD670),
        bgGradientStart = Color(0xFF140614),
        bgGradientMid = Color(0xFF260D20),
        bgGradientEnd = Color(0xFF0E040E),
        glassCardBg = Color(0x18FF70A6),
        glassBorderColor = Color(0x50FF70A6),
        bubbleMyBg = Color(0x35FF70A6),
        bubbleOtherBg = Color(0x1F3B1D33)
    ),
    EMERALD_LUXE(
        title = "Emerald Matrix",
        description = "Deep jade obsidian with radiant mint glass reflections",
        primaryAccent = Color(0xFF10B981),
        secondaryAccent = Color(0xFF34D399),
        tertiaryAccent = Color(0xFF6EE7B7),
        bgGradientStart = Color(0xFF03140E),
        bgGradientMid = Color(0xFF08261C),
        bgGradientEnd = Color(0xFF020E0A),
        glassCardBg = Color(0x1610B981),
        glassBorderColor = Color(0x4834D399),
        bubbleMyBg = Color(0x3510B981),
        bubbleOtherBg = Color(0x1E133B2E)
    ),
    MOONLIGHT_FROST(
        title = "Moonlight Frost (Light)",
        description = "Translucent arctic ice & crystal pearl with crisp contrast",
        primaryAccent = Color(0xFF007AFF),
        secondaryAccent = Color(0xFF5856D6),
        tertiaryAccent = Color(0xFF34C759),
        bgGradientStart = Color(0xFFEBF2FA),
        bgGradientMid = Color(0xFFF6F9FD),
        bgGradientEnd = Color(0xFFDDE7F5),
        glassCardBg = Color(0x48FFFFFF),
        glassBorderColor = Color(0x99FFFFFF),
        bubbleMyBg = Color(0xDA007AFF),
        bubbleOtherBg = Color(0x65FFFFFF),
        isLight = true
    )
}

enum class BubbleShapeStyle(val title: String, val radiusCorner: Float) {
    MODERN_ROUNDED("iOS Smooth", 20f),
    SQUIRCLE("Continuous Squircle", 24f),
    SHARP_TECH("Cyber Sharp", 8f),
    PILL_OVAL("Ultra Pill", 30f)
}

enum class ChatWallpaperStyle(val title: String, val iconEmoji: String) {
    NEBULA_GLOW("iOS Liquid Aura", "✨"),
    CYBER_GRID("Cyber Grid", "🌐"),
    FROSTED_MINIMAL("Frosted Crystal", "❄️"),
    POLAR_AURORA("Polar Aurora", "🌌"),
    OLED_VOID("OLED Void", "🌑")
}

data class UserCustomization(
    val themePreset: GlassThemePreset = GlassThemePreset.IOS_CRYSTAL,
    val bubbleShape: BubbleShapeStyle = BubbleShapeStyle.MODERN_ROUNDED,
    val wallpaper: ChatWallpaperStyle = ChatWallpaperStyle.NEBULA_GLOW,
    val glassBlurAmount: Float = 24f,
    val glassTransparency: Float = 0.88f,
    val bubbleGlowIntensity: Float = 0.7f,
    val fontScale: Float = 1.0f,
    val hapticFeedbackEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val showTypingIndicators: Boolean = true,
    val sendReadReceipts: Boolean = true,
    val biometricLockEnabled: Boolean = false,
    val defaultDisappearingSeconds: Long = 0
)
