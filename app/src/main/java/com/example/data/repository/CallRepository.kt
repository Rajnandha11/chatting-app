package com.example.data.repository

import com.example.data.model.ActiveGroupCall
import com.example.data.model.CallLogEntity
import com.example.data.model.CallParticipant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

class CallRepository(
    private val chatRepository: ChatRepository
) {
    private val _activeCall = MutableStateFlow<ActiveGroupCall?>(null)
    val activeCall = _activeCall.asStateFlow()

    private var audioSimulationJob: Job? = null

    fun startGroupCall(
        title: String,
        isVideo: Boolean = false,
        isGroup: Boolean = true,
        conversationId: String = "conv_2",
        initialParticipants: List<String> = listOf("Elena Rostova", "Liam Thorne", "Sophia Chen", "Marcus Vance")
    ) {
        val participantsList = initialParticipants.mapIndexed { idx, name ->
            val color = when (idx % 4) {
                0 -> "#00F5D4"
                1 -> "#7B2CBF"
                2 -> "#FF70A6"
                else -> "#FF9F1C"
            }
            val emoji = when (idx % 4) {
                0 -> "👩‍💻"
                1 -> "🎧"
                2 -> "🚀"
                else -> "🛡️"
            }
            CallParticipant(
                id = "p_$idx",
                name = name,
                avatarColorHex = color,
                avatarEmoji = emoji,
                isMuted = false,
                isVideoOn = isVideo,
                isSpeaking = false,
                audioLevel = 0f
            )
        }

        val call = ActiveGroupCall(
            callId = "call_${UUID.randomUUID().toString().take(8)}",
            title = title,
            isVideo = isVideo,
            isGroup = isGroup,
            startTime = System.currentTimeMillis(),
            isMuted = false,
            isSpeakerOn = true,
            isCameraOn = isVideo,
            participants = participantsList
        )
        _activeCall.value = call
        startAudioSimulation()
    }

    private fun startAudioSimulation() {
        audioSimulationJob?.cancel()
        audioSimulationJob = CoroutineScope(Dispatchers.Default).launch {
            var step = 0
            while (_activeCall.value != null) {
                delay(120)
                step++
                val current = _activeCall.value ?: break
                val speakingIndex = (step / 25) % (current.participants.size.coerceAtLeast(1))

                val updatedParticipants = current.participants.mapIndexed { index, p ->
                    val isSpeaker = index == speakingIndex && !p.isMuted
                    val amplitude = if (isSpeaker) {
                        0.3f + Random.nextFloat() * 0.7f
                    } else {
                        Random.nextFloat() * 0.08f
                    }
                    p.copy(
                        isSpeaking = isSpeaker,
                        audioLevel = amplitude
                    )
                }

                _activeCall.value = current.copy(
                    participants = updatedParticipants,
                    bitrateKbps = 120 + Random.nextInt(16),
                    latencyMs = 15 + Random.nextInt(8)
                )
            }
        }
    }

    fun toggleMute() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(isMuted = !current.isMuted)
    }

    fun toggleSpeaker() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(isSpeakerOn = !current.isSpeakerOn)
    }

    fun toggleCamera() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(isCameraOn = !current.isCameraOn, isVideo = !current.isCameraOn)
    }

    fun toggleHandRaised() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(isHandRaised = !current.isHandRaised)
    }

    fun toggleScreenSharing() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(isScreenSharing = !current.isScreenSharing)
    }

    fun addParticipant(name: String) {
        val current = _activeCall.value ?: return
        val newP = CallParticipant(
            id = "p_${UUID.randomUUID().toString().take(6)}",
            name = name,
            avatarColorHex = "#2EC4B6",
            avatarEmoji = "👤",
            isMuted = false,
            isVideoOn = current.isVideo,
            isSpeaking = false,
            audioLevel = 0f
        )
        _activeCall.value = current.copy(participants = current.participants + newP)
    }

    fun endCall() {
        val current = _activeCall.value ?: return
        audioSimulationJob?.cancel()
        val duration = ((System.currentTimeMillis() - current.startTime) / 1000).toInt()
        val log = CallLogEntity(
            id = current.callId,
            conversationId = "conv_2",
            title = current.title,
            isGroup = current.isGroup,
            isVideo = current.isVideo,
            timestamp = current.startTime,
            durationSeconds = duration,
            isMissed = false,
            isIncoming = false,
            participants = current.participants.joinToString(", ") { it.name }
        )
        CoroutineScope(Dispatchers.IO).launch {
            chatRepository.addCallLog(log)
        }
        _activeCall.value = null
    }
}
