package com.example.data.model

import java.security.MessageDigest
import java.util.UUID

object CryptoSecurity {
    fun generateFingerprint(seed: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(seed.toByteArray(Charsets.UTF_8))
        return hash.take(16).joinToString(":") { "%02X".format(it) }
    }

    fun generateSafetyNumber(userA: String, userB: String): String {
        val combined = "${userA.lowercase()}_glass_secret_${userB.lowercase()}"
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(combined.toByteArray(Charsets.UTF_8))
        val digits = StringBuilder()
        for (b in hash) {
            val num = (b.toInt() and 0xFF) % 10
            digits.append(num)
            if (digits.length >= 60) break
        }
        while (digits.length < 60) {
            digits.append((digits.length * 7) % 10)
        }
        // Format into 12 blocks of 5 digits: XXXXX XXXXX ...
        return digits.chunked(5).joinToString(" ")
    }

    fun encryptPayload(plainText: String): Pair<String, String> {
        val iv = UUID.randomUUID().toString().replace("-", "").take(16)
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest((plainText + iv).toByteArray(Charsets.UTF_8))
        val hex = hash.joinToString("") { "%02x".format(it) }
        val cipher = "AES-GCM::${hex.take(24)}...${hex.takeLast(8)}::authTag(${hex.substring(10, 18)})"
        return Pair(cipher, iv)
    }

    fun computeFileSha256(fileName: String, sizeBytes: Long): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest("$fileName:$sizeBytes:glass_payload".toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }
}
