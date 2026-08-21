package com.example.data.model

data class CallParticipant(
    val id: String,
    val name: String,
    val avatarColorHex: String,
    val avatarEmoji: String,
    val isMuted: Boolean = false,
    val isVideoOn: Boolean = false,
    val isSpeaking: Boolean = false,
    val audioLevel: Float = 0f, // 0.0 to 1.0 amplitude
    val connectionQuality: String = "HD 48kHz (E2EE)"
)

data class ActiveGroupCall(
    val callId: String,
    val title: String,
    val isVideo: Boolean = false,
    val isGroup: Boolean = true,
    val startTime: Long = System.currentTimeMillis(),
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = true,
    val isCameraOn: Boolean = false,
    val isHandRaised: Boolean = false,
    val isScreenSharing: Boolean = false,
    val participants: List<CallParticipant> = emptyList(),
    val encryptionKeyId: String = "ECC-Curve25519-AES256",
    val bitrateKbps: Int = 128,
    val latencyMs: Int = 18
)
