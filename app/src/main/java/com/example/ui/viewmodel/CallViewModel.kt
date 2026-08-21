package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ActiveGroupCall
import com.example.data.model.CallLogEntity
import com.example.data.repository.CallRepository
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CallViewModel(
    private val callRepository: CallRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    val activeCall: StateFlow<ActiveGroupCall?> = callRepository.activeCall

    val callLogs: StateFlow<List<CallLogEntity>> = chatRepository.allCallLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun startCall(
        title: String,
        isVideo: Boolean,
        isGroup: Boolean,
        conversationId: String = "conv_2",
        participants: List<String> = listOf("Elena Rostova", "Liam Thorne", "Sophia Chen", "Marcus Vance")
    ) {
        callRepository.startGroupCall(
            title = title,
            isVideo = isVideo,
            isGroup = isGroup,
            conversationId = conversationId,
            initialParticipants = participants
        )
    }

    fun toggleMute() = callRepository.toggleMute()
    fun toggleSpeaker() = callRepository.toggleSpeaker()
    fun toggleCamera() = callRepository.toggleCamera()
    fun toggleHandRaised() = callRepository.toggleHandRaised()
    fun toggleScreenSharing() = callRepository.toggleScreenSharing()
    fun addParticipant(name: String) = callRepository.addParticipant(name)
    fun endCall() = callRepository.endCall()
}
