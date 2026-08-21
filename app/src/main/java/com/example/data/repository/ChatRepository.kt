package com.example.data.repository

import com.example.data.local.CallLogDao
import com.example.data.local.ContactDao
import com.example.data.local.ConversationDao
import com.example.data.local.GlassChatDatabase
import com.example.data.local.MessageDao
import com.example.data.local.PreloadedData
import com.example.data.model.CallLogEntity
import com.example.data.model.ContactEntity
import com.example.data.model.ConversationEntity
import com.example.data.model.CryptoSecurity
import com.example.data.model.FileCategory
import com.example.data.model.FileShareItem
import com.example.data.model.MessageEntity
import com.example.data.model.MessageStatus
import com.example.data.model.MessageType
import com.example.data.model.TargetPlatform
import com.example.data.model.TransferStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

class ChatRepository(
    private val database: GlassChatDatabase
) {
    private val conversationDao = database.conversationDao()
    private val messageDao = database.messageDao()
    private val callLogDao = database.callLogDao()
    private val contactDao = database.contactDao()

    val allConversations: Flow<List<ConversationEntity>> = conversationDao.getAllConversations()
    val allContacts: Flow<List<ContactEntity>> = contactDao.getAllContacts()
    val allCallLogs: Flow<List<CallLogEntity>> = callLogDao.getAllCallLogs()

    private val _fileShareItems = MutableStateFlow<List<FileShareItem>>(emptyList())
    val fileShareItems = _fileShareItems.asStateFlow()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
            initInitialFileShares()
            startDisappearingMessageWorker()
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        val existing = conversationDao.getAllConversations().first()
        if (existing.isEmpty()) {
            contactDao.insertAll(PreloadedData.contacts)
            conversationDao.insertAll(PreloadedData.conversations)
            messageDao.insertAll(PreloadedData.createInitialMessages())
            callLogDao.insertAll(PreloadedData.callLogs)
        }
    }

    private fun initInitialFileShares() {
        _fileShareItems.value = listOf(
            FileShareItem(
                id = "fs_1",
                fileName = "quantum_key_exchange_spec_v2.pdf",
                fileSizeFormatted = "3.4 MB",
                sizeBytes = 3565158L,
                category = FileCategory.DOCUMENT,
                mimeType = "application/pdf",
                sha256Checksum = CryptoSecurity.computeFileSha256("quantum_key_exchange_spec_v2.pdf", 3565158L),
                senderName = "Sophia Chen",
                targetPlatform = TargetPlatform.WINDOWS_PC,
                progress = 1.0f,
                status = TransferStatus.COMPLETED
            ),
            FileShareItem(
                id = "fs_2",
                fileName = "glass_theme_assets_pack.zip",
                fileSizeFormatted = "12.8 MB",
                sizeBytes = 13421772L,
                category = FileCategory.ARCHIVE,
                mimeType = "application/zip",
                sha256Checksum = CryptoSecurity.computeFileSha256("glass_theme_assets_pack.zip", 13421772L),
                senderName = PreloadedData.myName,
                targetPlatform = TargetPlatform.MACOS,
                progress = 1.0f,
                status = TransferStatus.COMPLETED
            ),
            FileShareItem(
                id = "fs_3",
                fileName = "crypto_mesh_protocol.kt",
                fileSizeFormatted = "48 KB",
                sizeBytes = 49152L,
                category = FileCategory.CODE,
                mimeType = "text/plain",
                sha256Checksum = CryptoSecurity.computeFileSha256("crypto_mesh_protocol.kt", 49152L),
                senderName = "Elena Rostova",
                targetPlatform = TargetPlatform.LINUX,
                progress = 1.0f,
                status = TransferStatus.COMPLETED
            )
        )
    }

    private fun startDisappearingMessageWorker() {
        CoroutineScope(Dispatchers.IO).launch {
            while (true) {
                delay(1000)
                val now = System.currentTimeMillis()
                messageDao.burnExpiredMessages(now)
            }
        }
    }

    fun getConversation(id: String): Flow<ConversationEntity?> = conversationDao.getConversationById(id)

    fun getMessages(conversationId: String): Flow<List<MessageEntity>> =
        messageDao.getMessagesForConversation(conversationId)

    suspend fun sendMessage(
        conversationId: String,
        text: String,
        replyToId: String? = null,
        replyToText: String? = null
    ) {
        val conv = conversationDao.getConversationByIdOnce(conversationId)
        val disappearingSeconds = conv?.disappearingDurationSeconds ?: 0L
        val (encrypted, iv) = CryptoSecurity.encryptPayload(text)

        val message = MessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "me",
            senderName = PreloadedData.myName,
            text = text,
            timestamp = System.currentTimeMillis(),
            isFromMe = true,
            status = MessageStatus.SENT,
            type = MessageType.TEXT,
            encryptedPayload = encrypted,
            iv = iv,
            disappearingDurationSeconds = disappearingSeconds,
            disappearingTimestamp = if (disappearingSeconds > 0) System.currentTimeMillis() + (disappearingSeconds * 1000) else null,
            replyToMessageId = replyToId,
            replyToText = replyToText
        )

        messageDao.insertMessage(message)
        conversationDao.updateLastMessage(conversationId, text, message.timestamp, 0)

        // Simulate intelligent automated peer response in demo
        simulatePeerReplyIfNeeded(conversationId, text)
    }

    suspend fun sendVoiceNote(
        conversationId: String,
        durationSeconds: Int,
        waveform: String
    ) {
        val conv = conversationDao.getConversationByIdOnce(conversationId)
        val disappearingSeconds = conv?.disappearingDurationSeconds ?: 0L
        val text = "Voice Note (${formatDuration(durationSeconds)}) 🎙️"
        val (encrypted, iv) = CryptoSecurity.encryptPayload(text)

        val message = MessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "me",
            senderName = PreloadedData.myName,
            text = text,
            timestamp = System.currentTimeMillis(),
            isFromMe = true,
            status = MessageStatus.SENT,
            type = MessageType.VOICE,
            voiceDurationSeconds = durationSeconds,
            voiceWaveform = waveform,
            encryptedPayload = encrypted,
            iv = iv,
            disappearingDurationSeconds = disappearingSeconds,
            disappearingTimestamp = if (disappearingSeconds > 0) System.currentTimeMillis() + (disappearingSeconds * 1000) else null
        )

        messageDao.insertMessage(message)
        conversationDao.updateLastMessage(conversationId, text, message.timestamp, 0)
    }

    suspend fun sendFileAttachment(
        conversationId: String,
        fileName: String,
        sizeBytes: Long,
        category: FileCategory,
        mimeType: String,
        targetPlatform: TargetPlatform
    ) {
        val conv = conversationDao.getConversationByIdOnce(conversationId)
        val disappearingSeconds = conv?.disappearingDurationSeconds ?: 0L
        val text = "$fileName (${formatFileSize(sizeBytes)})"
        val (encrypted, iv) = CryptoSecurity.encryptPayload(text)

        val message = MessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "me",
            senderName = PreloadedData.myName,
            text = fileName,
            timestamp = System.currentTimeMillis(),
            isFromMe = true,
            status = MessageStatus.SENT,
            type = if (category == FileCategory.MEDIA) MessageType.IMAGE else MessageType.FILE,
            attachmentName = fileName,
            attachmentSize = sizeBytes,
            attachmentMimeType = mimeType,
            encryptedPayload = encrypted,
            iv = iv,
            disappearingDurationSeconds = disappearingSeconds,
            disappearingTimestamp = if (disappearingSeconds > 0) System.currentTimeMillis() + (disappearingSeconds * 1000) else null
        )

        messageDao.insertMessage(message)
        conversationDao.updateLastMessage(conversationId, text, message.timestamp, 0)

        // Add to global cross platform transfers
        val fileShareItem = FileShareItem(
            fileName = fileName,
            fileSizeFormatted = formatFileSize(sizeBytes),
            sizeBytes = sizeBytes,
            category = category,
            mimeType = mimeType,
            sha256Checksum = CryptoSecurity.computeFileSha256(fileName, sizeBytes),
            senderName = PreloadedData.myName,
            targetPlatform = targetPlatform,
            progress = 1.0f,
            status = TransferStatus.COMPLETED
        )
        _fileShareItems.value = listOf(fileShareItem) + _fileShareItems.value
    }

    suspend fun reactToMessage(messageId: String, emoji: String) {
        val msg = messageDao.getMessageById(messageId) ?: return
        val existing = msg.reactions
        val updated = if (existing.isEmpty()) {
            "$emoji:1"
        } else if (existing.contains(emoji)) {
            existing
        } else {
            "$existing,$emoji:1"
        }
        messageDao.updateReactions(messageId, updated)
    }

    suspend fun updateDisappearingTimer(conversationId: String, durationSeconds: Long) {
        conversationDao.updateDisappearingTimer(conversationId, durationSeconds)
        val label = when (durationSeconds) {
            0L -> "turned off disappearing messages"
            5L -> "set disappearing messages to 5 seconds (Instant Test)"
            86400L -> "set disappearing messages to 24 hours"
            604800L -> "set disappearing messages to 7 days"
            7776000L -> "set disappearing messages to 90 days"
            else -> "updated disappearing messages timer"
        }
        val notice = MessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "system",
            senderName = "Security Guard",
            text = "⏱️ You $label. New messages will automatically burn after this period.",
            timestamp = System.currentTimeMillis(),
            isFromMe = false,
            status = MessageStatus.READ,
            type = MessageType.SECURITY_SYSTEM_NOTICE
        )
        messageDao.insertMessage(notice)
    }

    suspend fun setE2EEVerified(conversationId: String, isVerified: Boolean) {
        conversationDao.updateE2EEVerified(conversationId, isVerified)
        val notice = MessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "system",
            senderName = "Security Guard",
            text = if (isVerified) "🛡️ 60-digit E2EE safety number verified. End-to-end encryption is cryptographically confirmed."
            else "⚠️ Safety number marked unverified.",
            timestamp = System.currentTimeMillis(),
            isFromMe = false,
            status = MessageStatus.READ,
            type = MessageType.SECURITY_SYSTEM_NOTICE
        )
        messageDao.insertMessage(notice)
    }

    suspend fun togglePin(conversationId: String) {
        conversationDao.togglePin(conversationId)
    }

    suspend fun createNewChat(title: String, isGroup: Boolean, participants: String) {
        val id = "conv_${UUID.randomUUID().toString().take(8)}"
        val conv = ConversationEntity(
            id = id,
            title = title,
            isGroup = isGroup,
            avatarColorHex = if (isGroup) "#FF70A6" else "#00F5D4",
            avatarEmoji = if (isGroup) "👥" else "🔒",
            lastMessageText = "🔒 End-to-end encrypted session created",
            lastMessageTimestamp = System.currentTimeMillis(),
            unreadCount = 0,
            isPinned = false,
            disappearingDurationSeconds = 0,
            e2eeKeyFingerprint = CryptoSecurity.generateFingerprint(title),
            isVerifiedE2EE = true,
            safetyNumber = CryptoSecurity.generateSafetyNumber(PreloadedData.myName, title),
            participants = participants
        )
        conversationDao.insertConversation(conv)

        val notice = MessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = id,
            senderId = "system",
            senderName = "Security Guard",
            text = "🔒 Messages & calls are end-to-end encrypted with AES-256-GCM. No one outside of this chat can view them.",
            timestamp = System.currentTimeMillis(),
            isFromMe = false,
            status = MessageStatus.READ,
            type = MessageType.SECURITY_SYSTEM_NOTICE
        )
        messageDao.insertMessage(notice)
    }

    suspend fun addCallLog(log: CallLogEntity) {
        callLogDao.insertCallLog(log)
    }

    private fun simulatePeerReplyIfNeeded(conversationId: String, textSent: String) {
        CoroutineScope(Dispatchers.IO).launch {
            delay(1500)
            val conv = conversationDao.getConversationByIdOnce(conversationId) ?: return@launch
            val replyText = when {
                textSent.contains("call", ignoreCase = true) -> "Ready for the group voice call! The 48kHz bitrate is super crisp 🎙️"
                textSent.contains("file", ignoreCase = true) || textSent.contains("pdf", ignoreCase = true) -> "Got the file! The SHA-256 checksum is 100% verified on my client 💻"
                textSent.contains("disappear", ignoreCase = true) || textSent.contains("timer", ignoreCase = true) -> "The disappearing timer is active! This message will self-destruct once read ⏱️🔥"
                textSent.contains("encrypt", ignoreCase = true) || textSent.contains("security", ignoreCase = true) -> "Our ECDH key exchange is completely secure and verified 🔒"
                else -> "Received securely over encrypted mesh! The glassy UI is looking gorgeous ✨"
            }
            val disappearingSeconds = conv.disappearingDurationSeconds
            val (encrypted, iv) = CryptoSecurity.encryptPayload(replyText)
            val replyMsg = MessageEntity(
                id = UUID.randomUUID().toString(),
                conversationId = conversationId,
                senderId = "peer_${conv.id}",
                senderName = conv.title.split(" ").firstOrNull() ?: "Friend",
                text = replyText,
                timestamp = System.currentTimeMillis(),
                isFromMe = false,
                status = MessageStatus.READ,
                type = MessageType.TEXT,
                encryptedPayload = encrypted,
                iv = iv,
                disappearingDurationSeconds = disappearingSeconds,
                disappearingTimestamp = if (disappearingSeconds > 0) System.currentTimeMillis() + (disappearingSeconds * 1000) else null
            )
            messageDao.insertMessage(replyMsg)
            conversationDao.updateLastMessage(conversationId, replyText, replyMsg.timestamp, 1)
        }
    }

    private fun formatDuration(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%d:%02d".format(m, s)
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / (1024f * 1024f))
            bytes >= 1024 -> "%.1f KB".format(bytes / 1024f)
            else -> "$bytes B"
        }
    }
}
