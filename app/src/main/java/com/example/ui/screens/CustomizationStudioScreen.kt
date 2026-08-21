package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BubbleShapeStyle
import com.example.data.model.ChatWallpaperStyle
import com.example.data.model.GlassThemePreset
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassSurface
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.viewmodel.ThemeViewModel

@Composable
fun CustomizationStudioScreen(
    themeViewModel: ThemeViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val customization by themeViewModel.customization.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Title Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Glass Customization Studio",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    GlassBadge(text = "Pro", icon = Icons.Default.Palette)
                }
                Text(
                    text = "Personalize colors, frosted blur, shapes & wallpapers",
                    style = MaterialTheme.typography.labelSmall.copy(color = tokens.textSecondary)
                )
            }

            GlassIconButton(
                icon = Icons.Default.RestartAlt,
                contentDescription = "Reset Defaults",
                onClick = { themeViewModel.resetToDefaults() },
                size = 38.dp,
                testTag = "reset_theme_btn"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Interactive Preview Box
        Text(
            text = "LIVE THEME PREVIEW",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = tokens.primaryAccent,
                letterSpacing = 1.sp
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))

        LiveThemePreviewCard()

        Spacer(modifier = Modifier.height(20.dp))

        // Section 1: Glass Color Presets
        SectionHeader(title = "GLASS PALETTE PRESETS", icon = Icons.Default.ColorLens)
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(GlassThemePreset.values()) { preset ->
                val isSelected = customization.themePreset == preset
                GlassPalettePresetCard(
                    preset = preset,
                    isSelected = isSelected,
                    onClick = { themeViewModel.setThemePreset(preset) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section 2: Chat Bubble Shapes
        SectionHeader(title = "CHAT BUBBLE ARCHITECTURE", icon = Icons.Default.Widgets)
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(BubbleShapeStyle.values()) { shape ->
                val isSelected = customization.bubbleShape == shape
                val bg = if (isSelected) tokens.primaryAccent.copy(alpha = 0.25f) else tokens.cardBackground
                val border = if (isSelected) tokens.primaryAccent else tokens.cardBorder

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(14.dp))
                        .clickable { themeViewModel.setBubbleShape(shape) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("bubble_shape_${shape.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = shape.title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) tokens.primaryAccent else tokens.textPrimary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section 3: Wallpaper Style
        SectionHeader(title = "FROSTED CHAT WALLPAPERS", icon = Icons.Default.Wallpaper)
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ChatWallpaperStyle.values()) { wallpaper ->
                val isSelected = customization.wallpaper == wallpaper
                val bg = if (isSelected) tokens.primaryAccent.copy(alpha = 0.25f) else tokens.cardBackground
                val border = if (isSelected) tokens.primaryAccent else tokens.cardBorder

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(14.dp))
                        .clickable { themeViewModel.setWallpaper(wallpaper) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("wallpaper_${wallpaper.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${wallpaper.iconEmoji} ${wallpaper.title}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) tokens.primaryAccent else tokens.textPrimary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section 4: Sliders (Glass Transparency & Glow)
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Glass Transparency
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Glass Surface Opacity",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        )
                    )
                    Text(
                        text = "${(customization.glassTransparency * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = tokens.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Slider(
                    value = customization.glassTransparency,
                    onValueChange = { themeViewModel.setGlassTransparency(it) },
                    valueRange = 0.1f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = tokens.primaryAccent,
                        activeTrackColor = tokens.primaryAccent
                    ),
                    modifier = Modifier.testTag("transparency_slider")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Bubble Glow Intensity
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Ambient Neon Glow",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        )
                    )
                    Text(
                        text = "${(customization.bubbleGlowIntensity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = tokens.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Slider(
                    value = customization.bubbleGlowIntensity,
                    onValueChange = { themeViewModel.setBubbleGlowIntensity(it) },
                    valueRange = 0.0f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = tokens.primaryAccent,
                        activeTrackColor = tokens.primaryAccent
                    ),
                    modifier = Modifier.testTag("glow_slider")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section 5: Experience & Security Switches
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Vibration, null, tint = tokens.primaryAccent, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Tactile Haptic Feedback", color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Switch(
                        checked = customization.hapticFeedbackEnabled,
                        onCheckedChange = { themeViewModel.toggleHapticFeedback() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = tokens.primaryAccent)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, null, tint = tokens.primaryAccent, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Biometric App Lock", color = tokens.textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Switch(
                        checked = customization.biometricLockEnabled,
                        onCheckedChange = { themeViewModel.toggleBiometricLock() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = tokens.primaryAccent)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val tokens = LocalGlassTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tokens.primaryAccent, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = tokens.primaryAccent,
                letterSpacing = 1.sp
            )
        )
    }
}

@Composable
fun LiveThemePreviewCard() {
    val tokens = LocalGlassTokens.current

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Incoming message bubble preview
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (tokens.isLight) 0.65f else 0.16f),
                                Color.White.copy(alpha = if (tokens.isLight) 0.40f else 0.05f)
                            )
                        )
                    )
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                                startY = 0f,
                                endY = size.height * 0.45f
                            )
                        )
                    }
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (tokens.isLight) 0.90f else 0.55f),
                                Color.White.copy(alpha = 0.10f)
                            )
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 13.dp, vertical = 9.dp)
            ) {
                Column {
                    Text(
                        text = "Elena Rostova",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.primaryAccent
                        )
                    )
                    Text(
                        text = "The iOS Liquid Glass effect looks ultra-crisp! ✨",
                        style = MaterialTheme.typography.bodyMedium.copy(color = tokens.textPrimary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Outgoing message bubble preview
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                tokens.primaryAccent.copy(alpha = 0.92f),
                                tokens.secondaryAccent.copy(alpha = 0.85f)
                            )
                        )
                    )
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                                startY = 0f,
                                endY = size.height * 0.45f
                            )
                        )
                    }
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.70f),
                                tokens.primaryAccent.copy(alpha = 0.30f)
                            )
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 13.dp, vertical = 9.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "End-to-End Encrypted via Curve25519 🔒",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GlassPalettePresetCard(
    preset: GlassThemePreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current

    Box(
        modifier = Modifier
            .size(width = 115.dp, height = 110.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(preset.bgGradientStart, preset.bgGradientMid, preset.bgGradientEnd)
                )
            )
            .border(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) preset.primaryAccent else preset.glassBorderColor.copy(alpha = 0.5f),
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(preset.primaryAccent)
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(preset.secondaryAccent)
                )
            }

            Text(
                text = preset.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (preset.isLight) Color(0xFF0F172A) else Color.White,
                    fontSize = 11.sp
                )
            )

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(preset.primaryAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(12.dp))
                }
            } else {
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}
