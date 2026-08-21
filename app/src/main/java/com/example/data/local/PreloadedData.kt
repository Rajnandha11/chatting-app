package com.example.data.local

import com.example.data.model.CallLogEntity
import com.example.data.model.ContactEntity
import com.example.data.model.ConversationEntity
import com.example.data.model.CryptoSecurity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageStatus
import com.example.data.model.MessageType

object PreloadedData {
    val myName = "Alex Vance"
    val myHandle = "@alex.glass"

    val contacts = listOf(
        ContactEntity(
            id = "c_1",
            name = "Elena Rostova (Lead SecOps)",
            phoneOrHandle = "+1 (555) 392-8812",
            statusBio = "Keys rotated daily 🔐 Zero Trust Architecture",
            avatarColorHex = "#00F5D4",
            avatarEmoji = "👩‍💻",
            publicKeyFingerprint = CryptoSecurity.generateFingerprint("Elena_Rostova"),
            safetyNumber = CryptoSecurity.generateSafetyNumber(myName, "Elena Rostova"),
            isVerified = true,
            isOnline = true,
            lastSeenText = "Active now"
        ),
        ContactEntity(
            id = "c_2",
            name = "Liam Thorne",
            phoneOrHandle = "+1 (555) 774-1290",
            statusBio = "Audio engineering & encrypted VoIP streams 🎙️",
            avatarColorHex = "#7B2CBF",
            avatarEmoji = "🎧",
            publicKeyFingerprint = CryptoSecurity.generateFingerprint("Liam_Thorne"),
            safetyNumber = CryptoSecurity.generateSafetyNumber(myName, "Liam Thorne"),
            isVerified = true,
            isOnline = true,
            lastSeenText = "Active now"
        ),
        ContactEntity(
            id = "c_3",
            name = "Sophia Chen (AI & Crypto)",
            phoneOrHandle = "+1 (555) 891-2345",
            statusBio = "Quantum-resistant encryption enthusiast 🌌",
            avatarColorHex = "#FF70A6",
            avatarEmoji = "🚀",
            publicKeyFingerprint = CryptoSecurity.generateFingerprint("Sophia_Chen"),
            safetyNumber = CryptoSecurity.generateSafetyNumber(myName, "Sophia Chen"),
            isVerified = true,
            isOnline = false,
            lastSeenText = "12 mins ago"
        ),
        ContactEntity(
            id = "c_4",
            name = "Marcus Vance",
            phoneOrHandle = "+1 (555) 441-9032",
            statusBio = "Cross-platform dev & UI glassmorphism fan 💎",
            avatarColorHex = "#2EC4B6",
            avatarEmoji = "🛡️",
            publicKeyFingerprint = CryptoSecurity.generateFingerprint("Marcus_Vance"),
            safetyNumber = CryptoSecurity.generateSafetyNumber(myName, "Marcus Vance"),
            isVerified = false,
            isOnline = true,
            lastSeenText = "Active now"
        ),
        ContactEntity(
            id = "c_5",
            name = "DevOps Cluster Room",
            phoneOrHandle = "#devops-e2ee",
            statusBio = "Group for encrypted file drops & infrastructure voice sync",
            avatarColorHex = "#FF9F1C",
            avatarEmoji = "⚡",
            publicKeyFingerprint = CryptoSecurity.generateFingerprint("DevOps_Cluster"),
            safetyNumber = CryptoSecurity.generateSafetyNumber(myName, "DevOps Cluster"),
            isVerified = true,
            isOnline = true,
            lastSeenText = "4 members active"
        )
    )

    val conversations = listOf(
        ConversationEntity(
            id = "conv_1",
            title = "Elena Rostova (Lead SecOps)",
            isGroup = false,
            avatarColorHex = "#00F5D4",
            avatarEmoji = "👩‍💻",
            lastMessageText = "Verified! The AES-256 session keys match our 60-digit safety fingerprint 🔒",
            lastMessageTimestamp = System.currentTimeMillis() - 2 * 60 * 1000,
            unreadCount = 1,
            isPinned = true,
            disappearingDurationSeconds = 0,
            e2eeKeyFingerprint = CryptoSecurity.generateFingerprint("Elena_Rostova"),
            isVerifiedE2EE = true,
            safetyNumber = CryptoSecurity.generateSafetyNumber(myName, "Elena Rostova"),
            participants = "Elena Rostova, $myName"
        ),
        ConversationEntity(
            id = "conv_2",
            title = "GlassCore Security & Voice (Group)",
            isGroup = true,
            avatarColorHex = "#FF70A6",
            avatarEmoji = "💎",
            lastMessageText = "Liam started a Group Voice Call (48kHz Opus HD) 🎙️",
            lastMessageTimestamp = System.currentTimeMillis() - 8 * 60 * 1000,
            unreadCount = 3,
            isPinned = true,
            disappearingDurationSeconds = 86400, // 24h
            e2eeKeyFingerprint = CryptoSecurity.generateFingerprint("GlassCore_Group"),
            isVerifiedE2EE = true,
            safetyNumber = CryptoSecurity.generateSafetyNumber(myName, "GlassCore Group"),
            participants = "Elena Rostova, Liam Thorne, Sophia Chen, Marcus Vance, $myName"
        ),
        ConversationEntity(
            id = "conv_3",
            title = "Liam Thorne",
            isGroup = false,
            avatarColorHex = "#7B2CBF",
            avatarEmoji = "🎧",
            lastMessageText = "Voice Note (0:14) 🎙️",
            lastMessageTimestamp = System.currentTimeMillis() - 25 * 60 * 1000,
            unreadCount = 0,
            isPinned = false,
            disappearingDurationSeconds = 5, // 5 seconds demo mode!
            e2eeKeyFingerprint = CryptoSecurity.generateFingerprint("Liam_Thorne"),
            isVerifiedE2EE = true,
            safetyNumber = CryptoSecurity.generateSafetyNumber(myName, "Liam Thorne"),
            participants = "Liam Thorne, $myName"
        ),
        ConversationEntity(
            id = "conv_4",
            title = "Sophia Chen (AI & Crypto)",
            isGroup = false,
            avatarColorHex = "#2EC4B6",
            avatarEmoji = "🚀",
            lastMessageText = "Shared file: quantum_key_exchange_spec_v2.pdf (3.4 MB)",
            lastMessageTimestamp = System.currentTimeMillis() - 65 * 60 * 1000,
            unreadCount = 0,
            isPinned = false,
            disappearingDurationSeconds = 604800, // 7 days
            e2eeKeyFingerprint = CryptoSecurity.generateFingerprint("Sophia_Chen"),
            isVerifiedE2EE = true,
            safetyNumber = CryptoSecurity.generateSafetyNumber(myName, "Sophia Chen"),
            participants = "Sophia Chen, $myName"
        ),
        ConversationEntity(
            id = "conv_5",
            title = "Cross-Platform File Drops",
            isGroup = true,
            avatarColorHex = "#FF9F1C",
            avatarEmoji = "📦",
            lastMessageText = "archive_glass_assets_linux_mac_win.zip received successfully 💻",
            lastMessageTimestamp = System.currentTimeMillis() - 140 * 60 * 1000,
            unreadCount = 0,
            isPinned = false,
            disappearingDurationSeconds = 0,
            e2eeKeyFingerprint = CryptoSecurity.generateFingerprint("File_Drops"),
            isVerifiedE2EE = false,
            safetyNumber = CryptoSecurity.generateSafetyNumber(myName, "File Drops"),
            participants = "Marcus Vance, Sophia Chen, $myName"
        )
    )

    fun createInitialMessages(): List<MessageEntity> {
        val now = System.currentTimeMillis()
        val list = mutableListOf<MessageEntity>()

        // Messages for conv_1 (Elena)
        list.add(
            MessageEntity(
                id = "m_1_1",
                conversationId = "conv_1",
                senderId = "c_1",
                senderName = "Elena Rostova",
                text = "Hey Alex! All messages in this chat are end-to-end encrypted using Curve25519 and AES-GCM.",
                timestamp = now - 20 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.TEXT,
                encryptedPayload = CryptoSecurity.encryptPayload("Hey Alex! All messages in this chat are end-to-end encrypted using Curve25519 and AES-GCM.").first
            )
        )
        list.add(
            MessageEntity(
                id = "m_1_2",
                conversationId = "conv_1",
                senderId = "me",
                senderName = myName,
                text = "Awesome! Have you tested the new frosted glass UI theme and disappearing timer?",
                timestamp = now - 15 * 60 * 1000,
                isFromMe = true,
                status = MessageStatus.READ,
                type = MessageType.TEXT,
                encryptedPayload = CryptoSecurity.encryptPayload("Awesome! Have you tested the new frosted glass UI theme and disappearing timer?").first
            )
        )
        list.add(
            MessageEntity(
                id = "m_1_3",
                conversationId = "conv_1",
                senderId = "c_1",
                senderName = "Elena Rostova",
                text = "Yes, the transparency and glow look incredible on OLED screens! Let's verify our cryptographic safety numbers.",
                timestamp = now - 10 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.TEXT,
                reactions = "❤️:1,🔥:1",
                encryptedPayload = CryptoSecurity.encryptPayload("Yes, the transparency and glow look incredible on OLED screens!").first
            )
        )
        list.add(
            MessageEntity(
                id = "m_1_4",
                conversationId = "conv_1",
                senderId = "c_1",
                senderName = "Elena Rostova",
                text = "Verified! The AES-256 session keys match our 60-digit safety fingerprint 🔒",
                timestamp = now - 2 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.TEXT,
                encryptedPayload = CryptoSecurity.encryptPayload("Verified! The AES-256 session keys match our 60-digit safety fingerprint 🔒").first
            )
        )

        // Messages for conv_2 (GlassCore Group)
        list.add(
            MessageEntity(
                id = "m_2_0",
                conversationId = "conv_2",
                senderId = "system",
                senderName = "Security Guard",
                text = "🔒 Messages & calls are end-to-end encrypted. No one outside of this group, not even GlassChat, can read or listen to them.",
                timestamp = now - 60 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.SECURITY_SYSTEM_NOTICE
            )
        )
        list.add(
            MessageEntity(
                id = "m_2_1",
                conversationId = "conv_2",
                senderId = "c_3",
                senderName = "Sophia Chen",
                text = "Team, I am sharing the updated cross-platform file transfer architecture diagram.",
                timestamp = now - 45 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.TEXT
            )
        )
        list.add(
            MessageEntity(
                id = "m_2_2",
                conversationId = "conv_2",
                senderId = "c_3",
                senderName = "Sophia Chen",
                text = "E2EE_File_Protocol_v3.pdf",
                timestamp = now - 44 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.FILE,
                attachmentName = "E2EE_File_Protocol_v3.pdf",
                attachmentSize = 4194304L, // 4.0 MB
                attachmentMimeType = "application/pdf"
            )
        )
        list.add(
            MessageEntity(
                id = "m_2_3",
                conversationId = "conv_2",
                senderId = "c_2",
                senderName = "Liam Thorne",
                text = "Starting the Group Voice Call to review latency and bitrate 🎙️",
                timestamp = now - 8 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.AUDIO_CALL_EVENT
            )
        )

        // Messages for conv_3 (Liam - Voice Note & Disappearing demo)
        list.add(
            MessageEntity(
                id = "m_3_1",
                conversationId = "conv_3",
                senderId = "c_2",
                senderName = "Liam Thorne",
                text = "Hey Alex, listen to this ultra clear audio test through our Opus HD engine.",
                timestamp = now - 30 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.TEXT,
                disappearingDurationSeconds = 5
            )
        )
        list.add(
            MessageEntity(
                id = "m_3_2",
                conversationId = "conv_3",
                senderId = "c_2",
                senderName = "Liam Thorne",
                text = "Voice Note (0:14)",
                timestamp = now - 25 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.VOICE,
                voiceDurationSeconds = 14,
                voiceWaveform = "20,45,75,90,60,30,85,95,70,40,65,80,95,50,30,60,85,40",
                disappearingDurationSeconds = 5
            )
        )

        // Messages for conv_4 (Sophia - Document & Crypto)
        list.add(
            MessageEntity(
                id = "m_4_1",
                conversationId = "conv_4",
                senderId = "c_3",
                senderName = "Sophia Chen",
                text = "quantum_key_exchange_spec_v2.pdf",
                timestamp = now - 65 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.FILE,
                attachmentName = "quantum_key_exchange_spec_v2.pdf",
                attachmentSize = 3565158L,
                attachmentMimeType = "application/pdf"
            )
        )

        // Messages for conv_5 (File drops)
        list.add(
            MessageEntity(
                id = "m_5_1",
                conversationId = "conv_5",
                senderId = "c_4",
                senderName = "Marcus Vance",
                text = "archive_glass_assets_linux_mac_win.zip",
                timestamp = now - 140 * 60 * 1000,
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.FILE,
                attachmentName = "archive_glass_assets_linux_mac_win.zip",
                attachmentSize = 12582912L, // 12 MB
                attachmentMimeType = "application/zip"
            )
        )

        return list
    }

    val callLogs = listOf(
        CallLogEntity(
            id = "call_1",
            conversationId = "conv_2",
            title = "GlassCore Security & Voice (Group)",
            isGroup = true,
            isVideo = false,
            timestamp = System.currentTimeMillis() - 8 * 60 * 1000,
            durationSeconds = 480,
            isMissed = false,
            isIncoming = true,
            participants = "Elena Rostova, Liam Thorne, Sophia Chen, Marcus Vance"
        ),
        CallLogEntity(
            id = "call_2",
            conversationId = "conv_1",
            title = "Elena Rostova",
            isGroup = false,
            isVideo = true,
            timestamp = System.currentTimeMillis() - 2 * 3600 * 1000,
            durationSeconds = 1140,
            isMissed = false,
            isIncoming = false,
            participants = "Elena Rostova"
        ),
        CallLogEntity(
            id = "call_3",
            conversationId = "conv_3",
            title = "Liam Thorne",
            isGroup = false,
            isVideo = false,
            timestamp = System.currentTimeMillis() - 24 * 3600 * 1000,
            durationSeconds = 0,
            isMissed = true,
            isIncoming = true,
            participants = "Liam Thorne"
        )
    )
}
