package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.ConversationEntity
import com.example.data.model.FileCategory
import com.example.data.model.MessageEntity
import com.example.data.model.TargetPlatform
import com.example.ui.screens.CryptoSpecRow
import com.example.ui.theme.LocalGlassTokens

@Composable
fun NewChatDialog(
    onDismiss: () -> Unit,
    onCreateChat: (title: String, isGroup: Boolean, participants: String) -> Unit
) {
    val tokens = LocalGlassTokens.current
    var title by remember { mutableStateOf("") }
    var isGroup by remember { mutableStateOf(false) }
    var participants by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isGroup) "New Encrypted Group" else "New Direct E2EE Chat",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        )
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, null, tint = tokens.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Chat type toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(tokens.cardBackground)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!isGroup) tokens.primaryAccent else Color.Transparent)
                            .clickable { isGroup = false }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Direct Chat",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (!isGroup) Color.Black else tokens.textSecondary
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isGroup) tokens.primaryAccent else Color.Transparent)
                            .clickable { isGroup = true }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Group Chat",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isGroup) Color.Black else tokens.textSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                GlassTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = if (isGroup) "Group Name (e.g. Cyber Squad)" else "Contact Name (e.g. Liam Thorne)",
                    leadingIcon = if (isGroup) Icons.Default.Group else Icons.Default.Person,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isGroup) {
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassTextField(
                        value = participants,
                        onValueChange = { participants = it },
                        placeholder = "Member Names (comma-separated)",
                        leadingIcon = Icons.Default.Group,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                GlassButton(
                    text = "Start Encrypted Session",
                    icon = Icons.Default.Lock,
                    enabled = title.isNotBlank(),
                    onClick = {
                        onCreateChat(
                            title.trim(),
                            isGroup,
                            if (isGroup) participants.ifBlank { "You, Elena, Marcus" } else "You, $title"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisappearingMessagesBottomSheet(
    currentDuration: Long,
    onSelectDuration: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val sheetState = rememberModalBottomSheetState()

    val options = listOf(
        0L to "Off (Permanent history)",
        5L to "5 Seconds (Ultra Ephemeral / Burner)",
        86400L to "24 Hours (Standard privacy)",
        604800L to "7 Days",
        7776000L to "90 Days"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0C1428)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Timer, null, tint = Color(0xFFFFB703), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Disappearing Messages",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "When turned on, new messages in this chat will disappear from all devices after the selected timer expires.",
                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8))
            )

            Spacer(modifier = Modifier.height(16.dp))

            options.forEach { (duration, label) ->
                val isSelected = currentDuration == duration
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) tokens.primaryAccent.copy(alpha = 0.15f) else Color.Transparent)
                        .clickable { onSelectDuration(duration) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) tokens.primaryAccent else Color.White
                        )
                    )
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelectDuration(duration) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = tokens.primaryAccent,
                            unselectedColor = Color(0xFF64748B)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentPickerBottomSheet(
    onSendFile: (fileName: String, sizeBytes: Long, category: FileCategory, mimeType: String, platform: TargetPlatform) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val sheetState = rememberModalBottomSheetState()
    var selectedPlatform by remember { mutableStateOf(TargetPlatform.WINDOWS_PC) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0C1428)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, null, tint = tokens.primaryAccent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Encrypted Cross-Platform Attachment",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "TARGET ECOSYSTEM",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = tokens.primaryAccent,
                    letterSpacing = 1.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(TargetPlatform.values()) { platform ->
                    val isSelected = selectedPlatform == platform
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) tokens.primaryAccent.copy(alpha = 0.25f) else Color(0xFF1E293B))
                            .border(1.dp, if (isSelected) tokens.primaryAccent else Color(0xFF334155), RoundedCornerShape(12.dp))
                            .clickable { selectedPlatform = platform }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${platform.badgeIcon} ${platform.platformName}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) tokens.primaryAccent else Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Attachment types
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AttachmentCategoryItem(icon = Icons.Default.Description, label = "Document", color = Color(0xFF00BBF9)) {
                    onSendFile("confidential_brief.pdf", 1420500L, FileCategory.DOCUMENT, "application/pdf", selectedPlatform)
                }
                AttachmentCategoryItem(icon = Icons.Default.Image, label = "Media", color = Color(0xFFFF70A6)) {
                    onSendFile("encrypted_snapshot.raw", 4810200L, FileCategory.MEDIA, "image/raw", selectedPlatform)
                }
                AttachmentCategoryItem(icon = Icons.Default.Archive, label = "Archive", color = Color(0xFFFF9F1C)) {
                    onSendFile("secure_keys_bundle.tar.gz", 3120000L, FileCategory.ARCHIVE, "application/gzip", selectedPlatform)
                }
                AttachmentCategoryItem(icon = Icons.Default.Code, label = "Source Code", color = Color(0xFF00F5D4)) {
                    onSendFile("crypto_protocol.rs", 42000L, FileCategory.CODE, "text/plain", selectedPlatform)
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun AttachmentCategoryItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.2f))
                .border(1.5.dp, color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncryptedCiphertextInspectorBottomSheet(
    message: MessageEntity,
    onDismiss: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0A1020)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, null, tint = tokens.primaryAccent, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Encrypted Payload Inspector",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "DECRYPTED PLAINTEXT (LOCAL CLIENT ONLY)",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = tokens.primaryAccent,
                    letterSpacing = 1.sp
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF131D33))
                    .padding(10.dp)
            ) {
                Text(message.text, color = Color.White, fontFamily = FontFamily.SansSerif, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "ON-WIRE CIPHERTEXT (AES-256-GCM + IV + TAG)",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF70A6),
                    letterSpacing = 1.sp
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF131D33))
                    .border(1.dp, Color(0xFFFF70A6).copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = message.encryptedPayload ?: "AES-256-GCM::[SYNCHRONIZED_AUTHENTICATED_STREAM]",
                    color = Color(0xFFFF70A6),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            CryptoSpecRow(label = "Initialization Vector (IV)", value = (message.iv ?: "9a8f1b2c3d4e5f607182").take(20) + "...")
            CryptoSpecRow(label = "Sender Signature", value = "Curve25519::${message.senderId.take(16)}")
            CryptoSpecRow(label = "Authentication Tag", value = "128-bit Poly1305 / GCM Tag verified")

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
