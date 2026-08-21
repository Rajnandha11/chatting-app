package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class MessageType {
    TEXT,
    IMAGE,
    FILE,
    VOICE,
    AUDIO_CALL_EVENT,
    VIDEO_CALL_EVENT,
    SECURITY_SYSTEM_NOTICE
}

enum class MessageStatus {
    SENDING,
    SENT,
    DELIVERED,
    READ
}

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val conversationId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromMe: Boolean,
    val status: MessageStatus = MessageStatus.SENT,
    val type: MessageType = MessageType.TEXT,
    val attachmentPath: String? = null,
    val attachmentName: String? = null,
    val attachmentSize: Long? = null,
    val attachmentMimeType: String? = null,
    val encryptedPayload: String? = null, // e.g. "AES-256-GCM::9f8a2b..."
    val iv: String? = null,
    val disappearingDurationSeconds: Long = 0, // 0 = disabled
    val disappearingTimestamp: Long? = null, // timestamp when it should expire
    val isBurned: Boolean = false,
    val replyToMessageId: String? = null,
    val replyToText: String? = null,
    val reactions: String = "", // comma-separated emojis e.g. "❤️:1,👍:2"
    val voiceDurationSeconds: Int = 0,
    val voiceWaveform: String = "" // comma-separated amplitude values 0-100
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isGroup: Boolean = false,
    val avatarColorHex: String = "#00F5D4",
    val avatarEmoji: String = "👤",
    val lastMessageText: String = "",
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val disappearingDurationSeconds: Long = 0, // 0 = disabled, 5 = 5s (preview), 86400 = 24h, 604800 = 7d, 7776000 = 90d
    val e2eeKeyFingerprint: String = "",
    val isVerifiedE2EE: Boolean = true,
    val safetyNumber: String = "",
    val participants: String = "", // comma-separated names
    val themeOverride: String? = null
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val conversationId: String,
    val title: String,
    val isGroup: Boolean = false,
    val isVideo: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val isMissed: Boolean = false,
    val isIncoming: Boolean = false,
    val participants: String = ""
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val phoneOrHandle: String,
    val statusBio: String = "Hey there! I am using GlassChat 🔒",
    val avatarColorHex: String = "#7B2CBF",
    val avatarEmoji: String = "✨",
    val publicKeyFingerprint: String = "",
    val safetyNumber: String = "",
    val isVerified: Boolean = false,
    val isOnline: Boolean = false,
    val lastSeenText: String = "Online"
)
