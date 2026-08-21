package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DeviceHub
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FileCategory
import com.example.data.model.FileShareItem
import com.example.data.model.TargetPlatform
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassSurface
import com.example.ui.components.SimulatedQRCodeView
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.viewmodel.ChatViewModel

@Composable
fun FileShareScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val fileShares by viewModel.fileShares.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf(FileCategory.ALL) }
    var selectedPlatform by remember { mutableStateOf(TargetPlatform.WINDOWS_PC) }
    var showQrPairing by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Screen Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Cross-Platform File Drop",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    GlassBadge(text = "E2EE", icon = Icons.Default.Shield)
                }
                Text(
                    text = "Transfer securely across Android, PC, macOS & Linux",
                    style = MaterialTheme.typography.labelSmall.copy(color = tokens.textSecondary)
                )
            }

            GlassIconButton(
                icon = Icons.Default.QrCode,
                contentDescription = "Show QR Pair Code",
                onClick = { showQrPairing = !showQrPairing },
                size = 40.dp,
                testTag = "qr_pairing_btn"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // QR Drop Pairing Card
        AnimatedVisibility(visible = showQrPairing) {
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Scan to Pair PC / Web Browser",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Point your camera or web client at https://web.glasschat.app",
                        style = MaterialTheme.typography.bodySmall.copy(color = tokens.textSecondary)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SimulatedQRCodeView(seedText = "glass_chat_web_pair_alex_vance", sizeDp = 150)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Pairing Key: GLSS-8892-F94A-21E0",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            color = tokens.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // Platform Selector
        Text(
            text = "TARGET DEVICE ECOSYSTEM",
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
                val bg = if (isSelected) tokens.primaryAccent.copy(alpha = 0.25f) else tokens.cardBackground
                val border = if (isSelected) tokens.primaryAccent else tokens.cardBorder

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(14.dp))
                        .clickable { selectedPlatform = platform }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(platform.badgeIcon, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = platform.platformName,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) tokens.primaryAccent else tokens.textPrimary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Send Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassButton(
                text = "Drop Document",
                icon = Icons.Default.Description,
                onClick = {
                    viewModel.sendFileAttachment(
                        fileName = "security_audit_report_2026.pdf",
                        sizeBytes = 2490368L,
                        category = FileCategory.DOCUMENT,
                        mimeType = "application/pdf",
                        targetPlatform = selectedPlatform
                    )
                },
                modifier = Modifier.weight(1f),
                testTag = "drop_doc_btn"
            )

            GlassButton(
                text = "Drop Archive",
                icon = Icons.Default.FolderZip,
                onClick = {
                    viewModel.sendFileAttachment(
                        fileName = "project_assets_bundle.zip",
                        sizeBytes = 8912896L,
                        category = FileCategory.ARCHIVE,
                        mimeType = "application/zip",
                        targetPlatform = selectedPlatform
                    )
                },
                modifier = Modifier.weight(1f),
                testTag = "drop_zip_btn"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Transfer History
        Text(
            text = "RECENT ENCRYPTED TRANSFERS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = tokens.textSecondary,
                letterSpacing = 1.sp
            )
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            items(fileShares, key = { it.id }) { item ->
                FileShareItemCard(item = item)
            }
        }
    }
}

@Composable
fun FileShareItemCard(item: FileShareItem) {
    val tokens = LocalGlassTokens.current

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        testTag = "file_item_${item.id}"
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tokens.primaryAccent.copy(alpha = 0.2f))
                    .border(1.dp, tokens.primaryAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(item.category.icon, fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.fileName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = item.fileSizeFormatted,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = tokens.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${item.targetPlatform.badgeIcon} ${item.targetPlatform.platformName} • ${item.transferSpeed}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = tokens.textSecondary,
                            fontSize = 11.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Checksum integrity pill
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Verified SHA-256",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "SHA-256: ${item.sha256Checksum.take(16)}...",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = tokens.textSecondary
                        )
                    )
                }
            }
        }
    }
}
