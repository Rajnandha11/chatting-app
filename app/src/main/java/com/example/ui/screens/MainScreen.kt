package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AmbientGlassGlowBackground
import com.example.ui.components.AttachmentPickerBottomSheet
import com.example.ui.components.DisappearingMessagesBottomSheet
import com.example.ui.components.EncryptedCiphertextInspectorBottomSheet
import com.example.ui.components.GlassSurface
import com.example.ui.components.NewChatDialog
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.viewmodel.CallViewModel
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.ThemeViewModel

enum class MainNavTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    CHATS("Chats", Icons.Default.ChatBubble),
    STORIES("Stories", Icons.Default.MotionPhotosOn),
    CALLS("Calls", Icons.Default.Call),
    FILES("Files", Icons.Default.FolderShared),
    STUDIO("Custom", Icons.Default.ColorLens)
}

@Composable
fun MainScreen(
    chatViewModel: ChatViewModel,
    callViewModel: CallViewModel,
    themeViewModel: ThemeViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    var currentTab by remember { mutableStateOf(MainNavTab.CHATS) }
    val uiState by chatViewModel.uiState.collectAsStateWithLifecycle()
    val activeCall by callViewModel.activeCall.collectAsStateWithLifecycle()
    var isCallFullscreen by remember { mutableStateOf(false) }

    val activeConversation by chatViewModel.activeConversation.collectAsStateWithLifecycle()

    AmbientGlassGlowBackground(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Main Content Area
            if (uiState.selectedConversationId != null && activeConversation != null) {
                if (uiState.showSecuritySheet) {
                    E2EESecurityScreen(
                        conversation = activeConversation!!,
                        onBack = { chatViewModel.setShowSecuritySheet(false) },
                        onToggleVerified = { chatViewModel.toggleE2EEVerified() }
                    )
                } else {
                    ChatDetailScreen(
                        conversationId = uiState.selectedConversationId!!,
                        viewModel = chatViewModel,
                        onBack = { chatViewModel.selectConversation(null) },
                        onStartCall = { isVideo ->
                            val conv = activeConversation!!
                            callViewModel.startCall(
                                title = conv.title,
                                isVideo = isVideo,
                                isGroup = conv.isGroup,
                                conversationId = conv.id,
                                participants = conv.participants.split(",").map { it.trim() }.filter { it.isNotBlank() && !it.contains("You") }
                            )
                            isCallFullscreen = true
                        }
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                MainNavTab.CHATS -> ChatListScreen(
                                    viewModel = chatViewModel,
                                    onOpenChat = { chatViewModel.selectConversation(it) },
                                    onStartGroupCall = {
                                        callViewModel.startCall(
                                            title = "Cyber Security Architecture Call",
                                            isVideo = false,
                                            isGroup = true
                                        )
                                        isCallFullscreen = true
                                    },
                                    onOpenFileSharing = { currentTab = MainNavTab.FILES }
                                )
                                MainNavTab.STORIES -> StatusStoriesScreen()
                                MainNavTab.CALLS -> CallsTabScreen(
                                    viewModel = callViewModel,
                                    onStartGroupVoiceCall = {
                                        callViewModel.startCall(
                                            title = "Group Voice Call",
                                            isVideo = false,
                                            isGroup = true
                                        )
                                        isCallFullscreen = true
                                    },
                                    onStartGroupVideoCall = {
                                        callViewModel.startCall(
                                            title = "Group Video Meeting",
                                            isVideo = true,
                                            isGroup = true
                                        )
                                        isCallFullscreen = true
                                    }
                                )
                                MainNavTab.FILES -> FileShareScreen(viewModel = chatViewModel)
                                MainNavTab.STUDIO -> CustomizationStudioScreen(themeViewModel = themeViewModel)
                            }
                        }
                    }

                    // Bottom Navigation Bar
                    GlassBottomNavigationBar(
                        currentTab = currentTab,
                        onTabSelected = { currentTab = it }
                    )
                }
            }

            // Global Floating Call PiP Bar (when active call is minimized)
            if (activeCall != null && !isCallFullscreen) {
                FloatingCallPipBar(
                    activeCallTitle = activeCall!!.title,
                    isMuted = activeCall!!.isMuted,
                    onMaximize = { isCallFullscreen = true },
                    onToggleMute = { callViewModel.toggleMute() },
                    onEndCall = { callViewModel.endCall() },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp, start = 12.dp, end = 12.dp)
                )
            }

            // Fullscreen Active Call Overlay
            if (activeCall != null && isCallFullscreen) {
                GroupVoiceCallScreen(
                    viewModel = callViewModel,
                    onCloseToPip = { isCallFullscreen = false }
                )
            }

            // Global Dialogs & Bottom Sheets
            if (uiState.showNewChatDialog) {
                NewChatDialog(
                    onDismiss = { chatViewModel.setShowNewChatDialog(false) },
                    onCreateChat = { title, isGroup, participants ->
                        chatViewModel.createNewChat(title, isGroup, participants)
                    }
                )
            }

            if (uiState.showDisappearingSheet && activeConversation != null) {
                DisappearingMessagesBottomSheet(
                    currentDuration = activeConversation!!.disappearingDurationSeconds,
                    onSelectDuration = { duration ->
                        chatViewModel.updateDisappearingTimer(duration)
                    },
                    onDismiss = { chatViewModel.setShowDisappearingSheet(false) }
                )
            }

            if (uiState.showAttachmentSheet) {
                AttachmentPickerBottomSheet(
                    onSendFile = { fileName, sizeBytes, category, mimeType, platform ->
                        chatViewModel.sendFileAttachment(fileName, sizeBytes, category, mimeType, platform)
                    },
                    onDismiss = { chatViewModel.setShowAttachmentSheet(false) }
                )
            }

            uiState.inspectingEncryptedMessage?.let { msg ->
                EncryptedCiphertextInspectorBottomSheet(
                    message = msg,
                    onDismiss = { chatViewModel.setInspectingEncryptedMessage(null) }
                )
            }
        }
    }
}

@Composable
fun FloatingCallPipBar(
    activeCallTitle: String,
    isMuted: Boolean,
    onMaximize: () -> Unit,
    onToggleMute: () -> Unit,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onMaximize() },
        shape = RoundedCornerShape(20.dp),
        borderWidth = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = activeCallTitle,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "Tap to expand E2EE call",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = tokens.primaryAccent
                        )
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isMuted) Color(0xFFFF5252).copy(alpha = 0.2f) else tokens.primaryAccent.copy(alpha = 0.2f))
                        .clickable { onToggleMute() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute",
                        tint = if (isMuted) Color(0xFFFF5252) else tokens.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE63946))
                        .clickable { onEndCall() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "End Call",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GlassBottomNavigationBar(
    currentTab: MainNavTab,
    onTabSelected: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(32.dp),
        borderWidth = 1.dp,
        elevation = 14.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainNavTab.values().forEach { tab ->
                val isSelected = currentTab == tab
                val itemColor = if (isSelected) tokens.primaryAccent else tokens.textSecondary

                val selectedModifier = if (isSelected) {
                    Modifier
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    tokens.primaryAccent.copy(alpha = 0.22f),
                                    tokens.primaryAccent.copy(alpha = 0.08f)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.45f),
                                    tokens.primaryAccent.copy(alpha = 0.20f)
                                )
                            ),
                            RoundedCornerShape(22.dp)
                        )
                } else Modifier

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .then(selectedModifier)
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = itemColor,
                            modifier = Modifier.size(23.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = itemColor,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
