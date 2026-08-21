package com.example.data.model

import java.util.UUID

enum class FileCategory(val label: String, val icon: String) {
    ALL("All Files", "📁"),
    DOCUMENT("Documents", "📄"),
    MEDIA("Media", "🎬"),
    AUDIO("Audio", "🎵"),
    ARCHIVE("Archives", "📦"),
    CODE("Code", "💻")
}

enum class TransferStatus {
    PREPARING_ENCRYPTION,
    TRANSFERRING,
    COMPLETED,
    FAILED
}

enum class TargetPlatform(val platformName: String, val badgeIcon: String) {
    ANDROID("Android", "🤖"),
    WINDOWS_PC("Windows PC", "💻"),
    MACOS("macOS", "🍏"),
    LINUX("Linux", "🐧"),
    IOS("iOS", "📱"),
    WEB_BROWSER("Web Browser", "🌐")
}

data class FileShareItem(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val fileSizeFormatted: String,
    val sizeBytes: Long,
    val category: FileCategory,
    val mimeType: String,
    val sha256Checksum: String,
    val senderName: String,
    val targetPlatform: TargetPlatform = TargetPlatform.WINDOWS_PC,
    val progress: Float = 1.0f,
    val status: TransferStatus = TransferStatus.COMPLETED,
    val transferSpeed: String = "18.4 MB/s (Direct E2EE)",
    val timestamp: Long = System.currentTimeMillis()
)
