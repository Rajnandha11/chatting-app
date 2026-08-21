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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSurface
import com.example.ui.theme.LocalGlassTokens

data class StatusStory(
    val id: String,
    val authorName: String,
    val avatarEmoji: String,
    val avatarColorHex: String,
    val timeAgo: String,
    val textContent: String,
    val isSeen: Boolean
)

@Composable
fun StatusStoriesScreen(
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current

    val stories = remember {
        listOf(
            StatusStory("st_1", "Elena Rostova", "👩‍💻", "#00F5D4", "25m ago", "🔒 Running zero-knowledge cryptographic tests for v2 release!", false),
            StatusStory("st_2", "Liam Thorne", "🎧", "#7B2CBF", "2h ago", "Working from the cyber lab ☕✨", false),
            StatusStory("st_3", "Sophia Chen", "🚀", "#FF70A6", "5h ago", "Cross-platform file drop to macOS working seamlessly!", true),
            StatusStory("st_4", "Marcus Vance", "🛡️", "#FF9F1C", "8h ago", "E2EE audit report passed with 100% score 🛡️", true)
        )
    }

    var viewingStory by remember { mutableStateOf<StatusStory?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Encrypted Stories",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    GlassBadge(text = "24h E2EE", icon = Icons.Default.Lock)
                }
                Text(
                    text = "Ephemeral status updates with zero metadata retention",
                    style = MaterialTheme.typography.labelSmall.copy(color = tokens.textSecondary)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // My Status Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = { /* Add status */ }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(tokens.primaryAccent.copy(alpha = 0.2f))
                        .border(1.5.dp, tokens.primaryAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👤", fontSize = 24.sp)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(tokens.primaryAccent)
                            .border(1.dp, Color.Black, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, null, tint = Color.Black, modifier = Modifier.size(12.dp))
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "My Encrypted Status",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary
                        )
                    )
                    Text(
                        text = "Tap to share an ephemeral update (Disappears in 24h)",
                        style = MaterialTheme.typography.bodySmall.copy(color = tokens.textSecondary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "RECENT UPDATES",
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
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            items(stories, key = { it.id }) { story ->
                val ringBrush = if (!story.isSeen) {
                    Brush.sweepGradient(listOf(tokens.primaryAccent, tokens.secondaryAccent, tokens.primaryAccent))
                } else {
                    Brush.linearGradient(listOf(tokens.textSecondary.copy(alpha = 0.4f), tokens.textSecondary.copy(alpha = 0.4f)))
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { viewingStory = story }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Glowing Ring Avatar
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color.Transparent)
                                .border(2.dp, ringBrush, CircleShape)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(story.avatarEmoji, fontSize = 22.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = story.authorName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.textPrimary
                                )
                            )
                            Text(
                                text = story.timeAgo,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = tokens.textSecondary
                                )
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "24h Disappearing",
                            tint = tokens.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    // Story Viewer Modal
    viewingStory?.let { story ->
        StoryViewerModal(story = story, onDismiss = { viewingStory = null })
    }
}

@Composable
fun StoryViewerModal(
    story: StatusStory,
    onDismiss: () -> Unit
) {
    val tokens = LocalGlassTokens.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.92f))
            .clickable { onDismiss() }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(story.avatarEmoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = story.authorName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = tokens.textPrimary
                            )
                        )
                        Text(
                            text = "${story.timeAgo} • End-to-End Encrypted",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = tokens.primaryAccent
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = story.textContent,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = tokens.textPrimary
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                GlassBadge(text = "Disappears in 24h", icon = Icons.Default.Timer)
            }
        }
    }
}
