package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun DisappearingCountdownBadge(
    disappearingTimestamp: Long?,
    durationSeconds: Long,
    modifier: Modifier = Modifier
) {
    if (durationSeconds <= 0 && disappearingTimestamp == null) return

    var remainingMillis by remember(disappearingTimestamp) {
        mutableLongStateOf(
            if (disappearingTimestamp != null) {
                (disappearingTimestamp - System.currentTimeMillis()).coerceAtLeast(0L)
            } else {
                durationSeconds * 1000
            }
        )
    }

    LaunchedEffect(disappearingTimestamp) {
        while (remainingMillis > 0) {
            delay(1000)
            if (disappearingTimestamp != null) {
                remainingMillis = (disappearingTimestamp - System.currentTimeMillis()).coerceAtLeast(0L)
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "burn_glow")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    val isUrgent = remainingMillis < 10_000 // Less than 10 seconds left
    val badgeColor = if (isUrgent) Color(0xFFFF5252) else Color(0xFFFFB703)

    val labelText = formatRemainingTime(remainingMillis)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(badgeColor.copy(alpha = if (isUrgent) (0.25f * alphaAnim) else 0.18f))
            .border(0.8.dp, badgeColor.copy(alpha = if (isUrgent) alphaAnim else 0.4f), RoundedCornerShape(8.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isUrgent) Icons.Default.LocalFireDepartment else Icons.Default.Timer,
            contentDescription = null,
            tint = badgeColor,
            modifier = Modifier.size(11.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = labelText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = badgeColor
            )
        )
    }
}

private fun formatRemainingTime(millis: Long): String {
    val totalSecs = (millis / 1000).coerceAtLeast(0)
    val hours = totalSecs / 3600
    val minutes = (totalSecs % 3600) / 60
    val seconds = totalSecs % 60

    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m ${seconds}s"
        else -> "${seconds}s"
    }
}
