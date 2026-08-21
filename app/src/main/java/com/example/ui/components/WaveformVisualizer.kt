package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassTokens
import kotlin.random.Random

@Composable
fun AudioWaveformPlayer(
    isPlaying: Boolean,
    progress: Float,
    waveformString: String,
    modifier: Modifier = Modifier,
    activeColor: Color? = null,
    inactiveColor: Color? = null
) {
    val tokens = LocalGlassTokens.current
    val activeC = activeColor ?: tokens.primaryAccent
    val inactiveC = inactiveColor ?: tokens.textSecondary.copy(alpha = 0.35f)

    val amplitudes = if (waveformString.isNotBlank()) {
        waveformString.split(",").mapNotNull { it.trim().toIntOrNull()?.toFloat()?.div(100f) }
    } else {
        listOf(0.2f, 0.4f, 0.7f, 0.9f, 0.6f, 0.3f, 0.8f, 0.5f, 0.3f, 0.7f, 0.9f, 0.4f, 0.2f, 0.6f, 0.8f, 0.3f)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAnim by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
    ) {
        val totalBars = amplitudes.size.coerceAtLeast(1)
        val barSpacing = 3.dp.toPx()
        val totalSpacing = (totalBars - 1) * barSpacing
        val availableWidth = size.width - totalSpacing
        val barWidth = (availableWidth / totalBars).coerceIn(2f, 8.dp.toPx())

        val centerY = size.height / 2f
        val maxBarHeight = size.height * 0.88f

        amplitudes.forEachIndexed { index, amp ->
            val barProgress = index.toFloat() / totalBars.toFloat()
            val isPassed = barProgress <= progress
            val scale = if (isPlaying && isPassed) pulseAnim else 1f

            val currentHeight = (amp * maxBarHeight * scale).coerceAtLeast(4.dp.toPx())
            val x = index * (barWidth + barSpacing)
            val y = centerY - (currentHeight / 2f)

            val color = if (isPassed) activeC else inactiveC

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, currentHeight),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }
    }
}

@Composable
fun LiveVoiceCallWaveform(
    audioLevel: Float,
    isSpeaking: Boolean,
    modifier: Modifier = Modifier,
    activeColor: Color? = null
) {
    val tokens = LocalGlassTokens.current
    val activeC = activeColor ?: tokens.primaryAccent

    val infiniteTransition = rememberInfiniteTransition(label = "live_wave")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
    ) {
        val barCount = 18
        val spacing = 3.dp.toPx()
        val totalSpacing = (barCount - 1) * spacing
        val barWidth = (size.width - totalSpacing) / barCount
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val wave = kotlin.math.sin(animPhase + i * 0.45f)
            val baseAmp = if (isSpeaking) (audioLevel * 0.7f + 0.3f) else 0.1f
            val dynamicAmp = (baseAmp * (0.6f + 0.4f * (wave.toFloat() + 1f) / 2f)).coerceIn(0.08f, 1f)

            val h = dynamicAmp * size.height * 0.9f
            val x = i * (barWidth + spacing)
            val y = centerY - (h / 2f)

            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(
                        if (isSpeaking) activeC else tokens.textSecondary.copy(alpha = 0.25f),
                        if (isSpeaking) tokens.secondaryAccent else tokens.textSecondary.copy(alpha = 0.1f)
                    )
                ),
                topLeft = Offset(x, y),
                size = Size(barWidth, h.coerceAtLeast(3.dp.toPx())),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
        }
    }
}
