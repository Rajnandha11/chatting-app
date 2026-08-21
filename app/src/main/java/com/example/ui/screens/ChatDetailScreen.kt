package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BubbleShapeStyle
import com.example.data.model.ChatWallpaperStyle
import com.example.data.model.ConversationEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.ui.components.AudioWaveformPlayer
import com.example.ui.components.DisappearingCountdownBadge
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassSurface
import com.example.ui.theme.LocalCustomization
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    conversationId: String,
    viewModel: ChatViewModel,
    onBack: () -> Unit,
    onStartCall: (isVideo: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val customization = LocalCustomization.current
    val conversation by viewModel.activeConversation.collectAsStateWithLifecycle()
    val messages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Auto-scroll on new message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Voice recording simulation state
    var isRecording by remember { mutableStateOf(false) }
    var recordingDuration by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingDuration = 0
            while (isRecording) {
                delay(1000)
                recordingDuration++
            }
        }
    }

    val conv = conversation ?: return

    val wallpaperBrush = when (customization.wallpaper) {
        ChatWallpaperStyle.NEBULA_GLOW -> Brush.verticalGradient(
            listOf(tokens.preset.bgGradientStart, tokens.preset.bgGradientMid, tokens.preset.bgGradientEnd)
        )
        ChatWallpaperStyle.CYBER_GRID -> Brush.radialGradient(
            listOf(tokens.preset.primaryAccent.copy(alpha = 0.12f), tokens.preset.bgGradientStart)
        )
        ChatWallpaperStyle.POLAR_AURORA -> Brush.verticalGradient(
            listOf(tokens.preset.bgGradientStart, tokens.preset.primaryAccent.copy(alpha = 0.18f), tokens.preset.bgGradientEnd)
        )
        ChatWallpaperStyle.OLED_VOID -> Brush.verticalGradient(
            listOf(Color(0xFF000000), Color(0xFF050508))
        )
        ChatWallpaperStyle.FROSTED_MINIMAL -> Brush.verticalGradient(
            listOf(tokens.preset.bgGradientStart, tokens.preset.bgGradientEnd)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(wallpaperBrush)
            .drawBehind {
                if (customization.wallpaper == ChatWallpaperStyle.CYBER_GRID) {
                    val step = 40.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(
                            color = tokens.primaryAccent.copy(alpha = 0.05f),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 1f
                        )
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(
                            color = tokens.primaryAccent.copy(alpha = 0.05f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                        y += step
                    }
                }
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Glass App Bar
            GlassTopBar(
                conversation = conv,
                onBack = onBack,
                onVoiceCall = { onStartCall(false) },
                onVideoCall = { onStartCall(true) },
                onSecurityClick = { viewModel.setShowSecuritySheet(true) },
                onMenuClick = { showMenu = true }
            )

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier
                    .background(tokens.cardBackground)
                    .border(1.dp, tokens.cardBorder, RoundedCornerShape(12.dp))
            ) {
                DropdownMenuItem(
                    text = { Text("Disappearing Messages (${formatDisappearingLabel(conv.disappearingDurationSeconds)})", color = tokens.textPrimary) },
                    onClick = {
                        showMenu = false
                        viewModel.setShowDisappearingSheet(true)
                    },
                    leadingIcon = { Icon(Icons.Default.Timer, null, tint = tokens.primaryAccent) }
                )
                DropdownMenuItem(
                    text = { Text("Verify E2EE Safety Number", color = tokens.textPrimary) },
                    onClick = {
                        showMenu = false
                        viewModel.setShowSecuritySheet(true)
                    },
                    leadingIcon = { Icon(Icons.Default.Security, null, tint = tokens.primaryAccent) }
                )
                DropdownMenuItem(
                    text = { Text("Send Cross-Platform File", color = tokens.textPrimary) },
                    onClick = {
                        showMenu = false
                        viewModel.setShowAttachmentSheet(true)
                    },
                    leadingIcon = { Icon(Icons.Default.AttachFile, null, tint = tokens.primaryAccent) }
                )
            }

            // Disappearing Messages Banner (if active)
            if (conv.disappearingDurationSeconds > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFB703).copy(alpha = 0.15f))
                        .border(1.dp, Color(0xFFFFB703).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .clickable { viewModel.setShowDisappearingSheet(true) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = Color(0xFFFFB703),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Disappearing messages are ON (${formatDisappearingLabel(conv.disappearingDurationSeconds)})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFFFFB703),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = "Change",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = tokens.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // Messages LazyColumn
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    ChatMessageBubble(
                        message = message,
                        bubbleShapeStyle = customization.bubbleShape,
                        onInspectCipher = { viewModel.setInspectingEncryptedMessage(message) },
                        onReply = { viewModel.setReplyingTo(message) },
                        onReact = { emoji -> viewModel.reactToMessage(message.id, emoji) }
                    )
                }
            }

            // Reply Preview Bar
            AnimatedVisibility(
                visible = uiState.replyingToMessage != null,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                uiState.replyingToMessage?.let { replyMsg ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(tokens.cardBackground)
                            .border(1.dp, tokens.cardBorder, RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Replying to ${replyMsg.senderName}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = tokens.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = replyMsg.text,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = tokens.textSecondary
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { viewModel.setReplyingTo(null) }) {
                                Icon(Icons.Default.Close, "Cancel reply", tint = tokens.textSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Live Audio Recording Banner
            AnimatedVisibility(visible = isRecording) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFE63946).copy(alpha = 0.2f))
                        .border(1.dp, Color(0xFFE63946).copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE63946))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Recording E2EE Audio... %02d:%02d".format(recordingDuration / 60, recordingDuration % 60),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE63946)
                                )
                            )
                        }

                        Row {
                            Text(
                                text = "Cancel",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = tokens.textSecondary,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier
                                    .clickable { isRecording = false }
                                    .padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF10B981))
                                    .clickable {
                                        viewModel.sendVoiceNote(
                                            recordingDuration.coerceAtLeast(2),
                                            "25,60,85,90,70,40,75,95,65,50,80,90,45"
                                        )
                                        isRecording = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Send", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Bottom Input Bar
            GlassInputBar(
                text = inputText,
                onTextChanged = { inputText = it },
                onSend = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendMessage(inputText)
                        inputText = ""
                    }
                },
                onAttach = { viewModel.setShowAttachmentSheet(true) },
                onStartRecord = { isRecording = true }
            )
        }
    }
}

@Composable
fun GlassTopBar(
    conversation: ConversationEntity,
    onBack: () -> Unit,
    onVoiceCall: () -> Unit,
    onVideoCall: () -> Unit,
    onSecurityClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val parsedColor = runCatching { Color(android.graphics.Color.parseColor(conversation.avatarColorHex)) }
        .getOrDefault(tokens.primaryAccent)

    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(26.dp),
        borderWidth = 1.dp,
        elevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("chat_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = tokens.textPrimary
                )
            }

            // Avatar with online beacon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                parsedColor.copy(alpha = 0.35f),
                                parsedColor.copy(alpha = 0.12f)
                            )
                        )
                    )
                    .border(
                        1.5.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.7f),
                                parsedColor.copy(alpha = 0.4f)
                            )
                        ),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onSecurityClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(conversation.avatarEmoji, fontSize = 22.sp)

                // Live status beacon
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981))
                        .border(1.dp, Color(0xFF0F172A), CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSecurityClick() }
            ) {
                Text(
                    text = conversation.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = tokens.textPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (conversation.isVerifiedE2EE) Color(0xFF10B981).copy(alpha = 0.16f)
                                else Color(0xFFFFB703).copy(alpha = 0.16f)
                            )
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (conversation.isVerifiedE2EE) Color(0xFF10B981) else Color(0xFFFFB703),
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (conversation.isVerifiedE2EE) "Verified E2EE" else "E2EE Guarded",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    color = if (conversation.isVerifiedE2EE) Color(0xFF10B981) else Color(0xFFFFB703),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // Action buttons
            GlassIconButton(
                icon = Icons.Default.Call,
                contentDescription = "Voice Call",
                onClick = onVoiceCall,
                size = 38.dp,
                testTag = "voice_call_btn"
            )
            Spacer(modifier = Modifier.width(6.dp))
            GlassIconButton(
                icon = Icons.Default.Videocam,
                contentDescription = "Video Call",
                onClick = onVideoCall,
                size = 38.dp,
                testTag = "video_call_btn"
            )
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.size(36.dp).testTag("chat_more_options_btn")
            ) {
                Icon(Icons.Default.MoreVert, "More Options", tint = tokens.textPrimary)
            }
        }
    }
}

@Composable
fun ChatMessageBubble(
    message: MessageEntity,
    bubbleShapeStyle: BubbleShapeStyle,
    onInspectCipher: () -> Unit,
    onReply: () -> Unit,
    onReact: (String) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val isMe = message.isFromMe

    // Bubble Corner Shapes
    val bubbleShape: Shape = when (bubbleShapeStyle) {
        BubbleShapeStyle.MODERN_ROUNDED -> RoundedCornerShape(
            topStart = 18.dp,
            topEnd = 18.dp,
            bottomStart = if (isMe) 18.dp else 4.dp,
            bottomEnd = if (isMe) 4.dp else 18.dp
        )
        BubbleShapeStyle.SQUIRCLE -> RoundedCornerShape(
            topStart = 22.dp,
            topEnd = 22.dp,
            bottomStart = if (isMe) 22.dp else 6.dp,
            bottomEnd = if (isMe) 6.dp else 22.dp
        )
        BubbleShapeStyle.SHARP_TECH -> RoundedCornerShape(
            topStart = 8.dp,
            topEnd = 8.dp,
            bottomStart = if (isMe) 8.dp else 0.dp,
            bottomEnd = if (isMe) 0.dp else 8.dp
        )
        BubbleShapeStyle.PILL_OVAL -> RoundedCornerShape(
            topStart = 26.dp,
            topEnd = 26.dp,
            bottomStart = if (isMe) 26.dp else 8.dp,
            bottomEnd = if (isMe) 8.dp else 26.dp
        )
    }

    if (message.type == MessageType.SECURITY_SYSTEM_NOTICE) {
        // System E2EE Banner inside chat
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(tokens.primaryAccent.copy(alpha = 0.12f))
                    .border(1.dp, tokens.primaryAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = tokens.primaryAccent,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
        return
    }

    var showReactionMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
    ) {
        // Bubble Body
        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(bubbleShape)
                .background(
                    if (isMe) {
                        Brush.verticalGradient(
                            listOf(
                                tokens.primaryAccent.copy(alpha = 0.92f),
                                tokens.secondaryAccent.copy(alpha = 0.85f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (tokens.isLight) 0.65f else 0.16f),
                                Color.White.copy(alpha = if (tokens.isLight) 0.40f else 0.05f)
                            )
                        )
                    }
                )
                .drawBehind {
                    // Specular reflection along the top curve
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isMe) 0.35f else 0.22f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.45f
                        )
                    )
                }
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            if (isMe) {
                                listOf(
                                    Color.White.copy(alpha = 0.70f),
                                    tokens.primaryAccent.copy(alpha = 0.30f)
                                )
                            } else {
                                listOf(
                                    Color.White.copy(alpha = if (tokens.isLight) 0.90f else 0.55f),
                                    Color.White.copy(alpha = 0.10f)
                                )
                            }
                        )
                    ),
                    bubbleShape
                )
                .clickable { showReactionMenu = !showReactionMenu }
                .padding(horizontal = 13.dp, vertical = 9.dp)
        ) {
            Column {
                if (!isMe && message.senderName.isNotBlank()) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.primaryAccent
                        ),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                // Reply preview inside bubble
                if (message.replyToText != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.25f))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = message.replyToText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = tokens.textSecondary,
                                fontSize = 12.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Content Types
                when (message.type) {
                    MessageType.TEXT -> {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = tokens.textPrimary
                            )
                        )
                    }
                    MessageType.FILE -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.2f))
                                .padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(tokens.primaryAccent.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (message.attachmentName?.endsWith(".zip") == true) Icons.Default.FolderZip else Icons.Default.InsertDriveFile,
                                    contentDescription = null,
                                    tint = tokens.primaryAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = message.attachmentName ?: "File",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.textPrimary
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Cross-Platform E2EE Envelope",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = tokens.textSecondary,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Download",
                                tint = tokens.primaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    MessageType.VOICE -> {
                        var isPlaying by remember { mutableStateOf(false) }
                        var progress by remember { mutableFloatStateOf(0f) }

                        LaunchedEffect(isPlaying) {
                            if (isPlaying) {
                                while (progress < 1f && isPlaying) {
                                    delay(100)
                                    progress += 0.05f
                                }
                                isPlaying = false
                                progress = 0f
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(tokens.primaryAccent)
                                    .clickable { isPlaying = !isPlaying },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play voice note",
                                    tint = Color.Black,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            AudioWaveformPlayer(
                                isPlaying = isPlaying,
                                progress = progress,
                                waveformString = message.voiceWaveform,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "0:%02d".format(message.voiceDurationSeconds),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = tokens.textSecondary
                                )
                            )
                        }
                    }
                    MessageType.AUDIO_CALL_EVENT -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Call, null, tint = tokens.primaryAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(message.text, style = MaterialTheme.typography.bodyMedium.copy(color = tokens.textPrimary))
                        }
                    }
                    else -> {
                        Text(message.text, color = tokens.textPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Footer with timestamp, E2EE lock trigger & disappearing countdown
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Disappearing countdown badge
                    if (message.disappearingDurationSeconds > 0) {
                        DisappearingCountdownBadge(
                            disappearingTimestamp = message.disappearingTimestamp,
                            durationSeconds = message.disappearingDurationSeconds
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    // E2EE Cipher Inspect badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(tokens.primaryAccent.copy(alpha = 0.15f))
                            .clickable { onInspectCipher() }
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Inspect Ciphertext",
                                tint = tokens.primaryAccent,
                                modifier = Modifier.size(9.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "AES",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.primaryAccent
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp)),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            color = tokens.textSecondary.copy(alpha = 0.8f)
                        )
                    )

                    if (isMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Delivered",
                            tint = tokens.primaryAccent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        // Reactions
        if (message.reactions.isNotBlank()) {
            Row(
                modifier = Modifier
                    .padding(top = 2.dp, start = if (isMe) 0.dp else 4.dp, end = if (isMe) 4.dp else 0.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tokens.cardBackground)
                    .border(0.8.dp, tokens.cardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                message.reactions.split(",").forEach { r ->
                    val parts = r.split(":")
                    Text("${parts.firstOrNull() ?: ""} ${parts.getOrNull(1) ?: ""}", fontSize = 11.sp)
                }
            }
        }

        // Quick Reaction Bar on Tap
        AnimatedVisibility(visible = showReactionMenu) {
            Row(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(tokens.cardBackground)
                    .border(1.dp, tokens.cardBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("❤️", "👍", "🔥", "😂", "😮", "🙏").forEach { emoji ->
                    Text(
                        text = emoji,
                        fontSize = 18.sp,
                        modifier = Modifier
                            .clickable {
                                onReact(emoji)
                                showReactionMenu = false
                            }
                            .padding(2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GlassInputBar(
    text: String,
    onTextChanged: (String) -> Unit,
    onSend: () -> Unit,
    onAttach: () -> Unit,
    onStartRecord: () -> Unit
) {
    val tokens = LocalGlassTokens.current

    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        borderWidth = 1.2.dp,
        elevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Attachment button
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tokens.primaryAccent.copy(alpha = 0.12f))
                    .clickable { onAttach() }
                    .testTag("chat_attach_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AttachFile,
                    contentDescription = "Cross-Platform Attach",
                    tint = tokens.primaryAccent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Emoji button
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tokens.cardBackground.copy(alpha = 0.4f))
                    .clickable { onTextChanged(text + " ✨") }
                    .testTag("chat_emoji_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = "Insert Emoji",
                    tint = tokens.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Text input
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (text.isEmpty()) {
                    Text(
                        text = "Encrypted message...",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = tokens.textSecondary.copy(alpha = 0.55f)
                        )
                    )
                }
                BasicTextField(
                    value = text,
                    onValueChange = onTextChanged,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = tokens.textPrimary
                    ),
                    cursorBrush = SolidColor(tokens.primaryAccent),
                    modifier = Modifier.fillMaxWidth().testTag("chat_message_input")
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            if (text.isBlank()) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(tokens.primaryAccent.copy(alpha = 0.18f))
                        .border(1.dp, tokens.primaryAccent.copy(alpha = 0.4f), CircleShape)
                        .clickable { onStartRecord() }
                        .testTag("chat_mic_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Record Voice Note",
                        tint = tokens.primaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    tokens.primaryAccent,
                                    tokens.secondaryAccent
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        .clickable { onSend() }
                        .testTag("chat_send_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatDisappearingLabel(seconds: Long): String {
    return when (seconds) {
        0L -> "Off"
        5L -> "5 Seconds"
        86400L -> "24 Hours"
        604800L -> "7 Days"
        7776000L -> "90 Days"
        else -> "${seconds}s"
    }
}
