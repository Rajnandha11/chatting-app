package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatWallpaperStyle
import com.example.ui.theme.LocalCustomization
import com.example.ui.theme.LocalGlassTokens

/**
 * High-fidelity iOS-grade Liquid Glass Surface with optical specular highlights,
 * ultra-clear translucency, and continuous edge refraction.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 10.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    val isLight = tokens.isLight
    val bg = backgroundColor ?: tokens.cardBackground
    val border = borderColor ?: tokens.cardBorder

    // Top specular sheen mimicking Apple Liquid Glass reflection
    val specularGradient = if (isLight) {
        listOf(
            Color.White.copy(alpha = 0.55f),
            Color.White.copy(alpha = 0.20f),
            Color.White.copy(alpha = 0.08f)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.18f),
            Color.White.copy(alpha = 0.05f),
            Color.White.copy(alpha = 0.01f)
        )
    }

    val rimBorderGradient = if (isLight) {
        listOf(
            Color.White.copy(alpha = 0.95f),
            Color.White.copy(alpha = 0.45f),
            border.copy(alpha = 0.60f)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.65f),
            border.copy(alpha = 0.35f),
            Color.White.copy(alpha = 0.12f)
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = if (isLight) Color(0x1A0F172A) else tokens.primaryAccent.copy(alpha = 0.12f),
                spotColor = if (isLight) Color(0x220284C7) else tokens.secondaryAccent.copy(alpha = 0.20f)
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        bg.copy(alpha = (bg.alpha * 1.15f).coerceIn(0.04f, 0.90f)),
                        bg.copy(alpha = (bg.alpha * 0.65f).coerceIn(0.02f, 0.70f))
                    )
                )
            )
            .drawBehind {
                // Top-to-bottom inner optical sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = specularGradient,
                        startY = 0f,
                        endY = size.height * 0.75f
                    )
                )
                // Hairline top specular highlight (simulating glass top chamfer)
                drawLine(
                    color = if (isLight) Color.White.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.35f),
                    start = Offset(16f, 1f),
                    end = Offset(size.width - 16f, 1f),
                    strokeWidth = 1.2f
                )
            }
            .border(
                BorderStroke(
                    width = borderWidth,
                    brush = Brush.verticalGradient(colors = rimBorderGradient)
                ),
                shape = shape
            ),
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    onClick: (() -> Unit)? = null,
    elevation: Dp = 8.dp,
    testTag: String = "glass_card",
    content: @Composable BoxScope.() -> Unit
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true),
            onClick = onClick
        )
    } else Modifier

    GlassSurface(
        modifier = modifier
            .testTag(testTag)
            .then(clickableModifier),
        shape = shape,
        elevation = elevation,
        content = content
    )
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    backgroundColor: Color? = null,
    size: Dp = 44.dp,
    testTag: String = "glass_icon_button"
) {
    val tokens = LocalGlassTokens.current
    val finalTint = tint ?: tokens.primaryAccent
    val finalBg = backgroundColor ?: tokens.cardBackground

    Box(
        modifier = modifier
            .size(size)
            .testTag(testTag)
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        finalBg.copy(alpha = 0.25f),
                        finalBg.copy(alpha = 0.10f)
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
            }
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.55f),
                        tokens.cardBorder.copy(alpha = 0.25f)
                    )
                ),
                CircleShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, radius = size / 2),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = finalTint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    gradient: Brush? = null,
    textColor: Color = Color.White,
    enabled: Boolean = true,
    testTag: String = "glass_button"
) {
    val tokens = LocalGlassTokens.current
    val buttonBrush = gradient ?: Brush.horizontalGradient(
        listOf(tokens.primaryAccent, tokens.secondaryAccent)
    )

    Box(
        modifier = modifier
            .height(52.dp)
            .testTag(testTag)
            .shadow(12.dp, RoundedCornerShape(26.dp), ambientColor = tokens.primaryAccent.copy(alpha = 0.35f), spotColor = tokens.primaryAccent.copy(alpha = 0.5f))
            .clip(RoundedCornerShape(26.dp))
            .background(if (enabled) buttonBrush else Brush.linearGradient(listOf(Color.Gray, Color.DarkGray)))
            .drawBehind {
                // Top glossy sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.5f
                    )
                )
            }
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.8f),
                        Color.White.copy(alpha = 0.25f)
                    )
                ),
                RoundedCornerShape(26.dp)
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            )
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    letterSpacing = 0.5.sp
                )
            )
        }
    }
}

@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    textColor: Color? = null,
    icon: ImageVector? = null
) {
    val tokens = LocalGlassTokens.current
    val bg = backgroundColor ?: tokens.primaryAccent.copy(alpha = 0.15f)
    val textC = textColor ?: tokens.primaryAccent

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        bg.copy(alpha = 0.30f),
                        bg.copy(alpha = 0.10f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.55f),
                        textC.copy(alpha = 0.30f)
                    )
                ),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textC,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = textC,
                fontSize = 11.5.sp
            )
        )
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingContent: @Composable (RowScope.() -> Unit)? = null,
    testTag: String = "glass_text_field"
) {
    val tokens = LocalGlassTokens.current

    GlassSurface(
        modifier = modifier
            .height(52.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(26.dp),
        borderWidth = 1.dp,
        elevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = tokens.primaryAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = tokens.textSecondary.copy(alpha = 0.7f)
                        )
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = tokens.textPrimary
                    ),
                    cursorBrush = SolidColor(tokens.primaryAccent),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

/**
 * Dynamic Multi-Layered iOS Mesh Glow Background.
 * Renders rich pulsating ambient light blooms and customizable wallpaper textures
 * behind ultra-translucent glass surfaces.
 */
@Composable
fun AmbientGlassGlowBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    val customization = LocalCustomization.current

    val infiniteTransition = rememberInfiniteTransition(label = "ambient_mesh_glow")
    
    val orb1Anim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb1"
    )

    val orb2Anim by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb2"
    )

    val orb3Anim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb3"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.backgroundBrush)
            .drawBehind {
                val w = size.width
                val h = size.height

                // Orb 1: Upper Right Primary Glowing Light Bloom
                val orb1X = w * (0.75f + 0.20f * (orb1Anim - 0.5f))
                val orb1Y = h * (0.15f + 0.15f * (orb1Anim - 0.5f))
                val orb1Radius = w * 0.75f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tokens.primaryAccent.copy(alpha = if (tokens.isLight) 0.25f else 0.32f),
                            tokens.primaryAccent.copy(alpha = if (tokens.isLight) 0.10f else 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(orb1X, orb1Y),
                        radius = orb1Radius
                    ),
                    radius = orb1Radius,
                    center = Offset(orb1X, orb1Y)
                )

                // Orb 2: Lower Left Secondary Ambient Bloom
                val orb2X = w * (0.20f + 0.18f * (orb2Anim - 0.5f))
                val orb2Y = h * (0.70f + 0.18f * (orb2Anim - 0.5f))
                val orb2Radius = w * 0.80f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tokens.secondaryAccent.copy(alpha = if (tokens.isLight) 0.22f else 0.28f),
                            tokens.secondaryAccent.copy(alpha = if (tokens.isLight) 0.08f else 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(orb2X, orb2Y),
                        radius = orb2Radius
                    ),
                    radius = orb2Radius,
                    center = Offset(orb2X, orb2Y)
                )

                // Orb 3: Mid-Screen Iridescent Accent Light
                val orb3X = w * (0.50f + 0.25f * (orb3Anim - 0.5f))
                val orb3Y = h * (0.42f + 0.20f * (orb3Anim - 0.5f))
                val orb3Radius = w * 0.65f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00BBF9).copy(alpha = if (tokens.isLight) 0.18f else 0.22f),
                            Color(0xFF7B2CBF).copy(alpha = if (tokens.isLight) 0.06f else 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(orb3X, orb3Y),
                        radius = orb3Radius
                    ),
                    radius = orb3Radius,
                    center = Offset(orb3X, orb3Y)
                )

                // Wallpaper Pattern Overlays
                when (customization.wallpaper) {
                    ChatWallpaperStyle.CYBER_GRID -> {
                        val step = 40.dp.toPx()
                        var x = 0f
                        while (x < w) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.03f),
                                start = Offset(x, 0f),
                                end = Offset(x, h),
                                strokeWidth = 1f
                            )
                            x += step
                        }
                        var y = 0f
                        while (y < h) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.03f),
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1f
                            )
                            y += step
                        }
                    }
                    ChatWallpaperStyle.FROSTED_MINIMAL -> {
                        // Subtle crystalline specular radial glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.06f), Color.Transparent),
                                center = Offset(w * 0.5f, h * 0.35f),
                                radius = w * 0.9f
                            ),
                            radius = w * 0.9f,
                            center = Offset(w * 0.5f, h * 0.35f)
                        )
                    }
                    ChatWallpaperStyle.POLAR_AURORA -> {
                        // Aurora diagonal waves
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    tokens.primaryAccent.copy(alpha = 0.15f),
                                    Color(0xFFFF9F1C).copy(alpha = 0.10f),
                                    Color.Transparent
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(w, h * 0.6f)
                            )
                        )
                    }
                    else -> Unit
                }
            },
        content = content
    )
}
