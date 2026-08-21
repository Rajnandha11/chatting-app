package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.FrontHand
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PresentToAll
import androidx.compose.material.icons.filled.ScreenShare
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.StopScreenShare
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ActiveGroupCall
import com.example.data.model.CallParticipant
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassSurface
import com.example.ui.components.LiveVoiceCallWaveform
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.viewmodel.CallViewModel
import kotlinx.coroutines.delay

@Composable
fun GroupVoiceCallScreen(
    viewModel: CallViewModel,
    onCloseToPip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()

    val call = activeCall ?: return

    var elapsedSeconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(call.startTime) {
        while (true) {
            elapsedSeconds = ((System.currentTimeMillis() - call.startTime) / 1000).toInt()
            delay(1000)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "speaking_pulse")
    val pulseBorder by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_border"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF040A18),
                        Color(0xFF0B1B36),
                        Color(0xFF020710)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassBadge(
                    text = "🔒 ${call.encryptionKeyId}",
                    icon = Icons.Default.Lock,
                    backgroundColor = tokens.primaryAccent.copy(alpha = 0.15f),
                    textColor = tokens.primaryAccent
                )

                Text(
                    text = "%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = tokens.primaryAccent
                    )
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(tokens.cardBackground)
                        .border(1.dp, tokens.cardBorder, RoundedCornerShape(12.dp))
                        .clickable { onCloseToPip() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Minimize",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = tokens.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = call.title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary
                ),
                textAlign = TextAlign.Center
            )

            Text(
                text = "HD 48kHz Opus • AES-256 E2EE • ${call.participants.size + 1} connected",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = tokens.primaryAccent,
                    fontWeight = FontWeight.SemiBold
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Participants Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // My participant tile
                item {
                    ParticipantTile(
                        name = "Alex Vance (You)",
                        avatarColorHex = "#00F5D4",
                        avatarEmoji = "👤",
                        isSpeaking = !call.isMuted,
                        audioLevel = if (call.isMuted) 0f else 0.65f,
                        isMuted = call.isMuted,
                        isVideoOn = call.isCameraOn,
                        pulseScale = pulseBorder,
                        isMe = true
                    )
                }

                items(call.participants, key = { it.id }) { participant ->
                    ParticipantTile(
                        name = participant.name,
                        avatarColorHex = participant.avatarColorHex,
                        avatarEmoji = participant.avatarEmoji,
                        isSpeaking = participant.isSpeaking,
                        audioLevel = participant.audioLevel,
                        isMuted = participant.isMuted,
                        isVideoOn = participant.isVideoOn,
                        pulseScale = pulseBorder,
                        isMe = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live Audio Waveform bar
            LiveVoiceCallWaveform(
                audioLevel = 0.7f,
                isSpeaking = !call.isMuted,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Call Controls Dock
            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                borderWidth = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mute
                    GlassIconButton(
                        icon = if (call.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute",
                        onClick = { viewModel.toggleMute() },
                        tint = if (call.isMuted) Color(0xFFFF5252) else tokens.primaryAccent,
                        backgroundColor = if (call.isMuted) Color(0xFFFF5252).copy(alpha = 0.2f) else tokens.cardBackground,
                        size = 48.dp,
                        testTag = "call_mute_toggle"
                    )

                    // Video toggle
                    GlassIconButton(
                        icon = if (call.isCameraOn) Icons.Default.Videocam else Icons.Default.VideocamOff,
                        contentDescription = "Camera",
                        onClick = { viewModel.toggleCamera() },
                        tint = if (call.isCameraOn) tokens.primaryAccent else tokens.textSecondary,
                        backgroundColor = if (call.isCameraOn) tokens.primaryAccent.copy(alpha = 0.2f) else tokens.cardBackground,
                        size = 48.dp,
                        testTag = "call_camera_toggle"
                    )

                    // Raise Hand
                    GlassIconButton(
                        icon = Icons.Default.FrontHand,
                        contentDescription = "Raise Hand",
                        onClick = { viewModel.toggleHandRaised() },
                        tint = if (call.isHandRaised) Color(0xFFFFD166) else tokens.textSecondary,
                        backgroundColor = if (call.isHandRaised) Color(0xFFFFD166).copy(alpha = 0.2f) else tokens.cardBackground,
                        size = 48.dp,
                        testTag = "call_hand_toggle"
                    )

                    // Screen share
                    GlassIconButton(
                        icon = if (call.isScreenSharing) Icons.Default.StopScreenShare else Icons.Default.ScreenShare,
                        contentDescription = "Screen Share",
                        onClick = { viewModel.toggleScreenSharing() },
                        tint = if (call.isScreenSharing) tokens.secondaryAccent else tokens.textSecondary,
                        size = 48.dp,
                        testTag = "call_screen_share_toggle"
                    )

                    // End Call
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE63946))
                            .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                            .clickable { viewModel.endCall() }
                            .testTag("end_call_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = "End Call",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ParticipantTile(
    name: String,
    avatarColorHex: String,
    avatarEmoji: String,
    isSpeaking: Boolean,
    audioLevel: Float,
    isMuted: Boolean,
    isVideoOn: Boolean,
    pulseScale: Float,
    isMe: Boolean
) {
    val tokens = LocalGlassTokens.current
    val parsedColor = runCatching { Color(android.graphics.Color.parseColor(avatarColorHex)) }
        .getOrDefault(tokens.primaryAccent)

    val borderStroke = if (isSpeaking && !isMuted) {
        BorderStroke(2.dp, tokens.primaryAccent)
    } else {
        BorderStroke(1.dp, tokens.cardBorder)
    }

    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(135.dp),
        shape = RoundedCornerShape(18.dp),
        borderColor = if (isSpeaking) tokens.primaryAccent else tokens.cardBorder,
        borderWidth = if (isSpeaking) 2.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glowing Avatar Circle
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(parsedColor.copy(alpha = 0.22f))
                    .border(
                        if (isSpeaking) (2 * pulseScale).dp else 1.5.dp,
                        if (isSpeaking) tokens.primaryAccent else parsedColor.copy(alpha = 0.6f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(avatarEmoji, fontSize = 26.sp)

                if (isMuted) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE63946))
                            .border(1.dp, Color.Black, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MicOff,
                            contentDescription = "Muted",
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isSpeaking) Color(0xFF10B981) else tokens.textSecondary.copy(alpha = 0.4f))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isSpeaking) "Speaking..." else "Connected",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        color = if (isSpeaking) Color(0xFF10B981) else tokens.textSecondary
                    )
                )
            }
        }
    }
}
