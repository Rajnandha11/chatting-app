package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ContactEntity
import com.example.data.model.ConversationEntity
import com.example.data.model.FileCategory
import com.example.data.model.FileShareItem
import com.example.data.model.MessageEntity
import com.example.data.model.TargetPlatform
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ChatFilterTab(val label: String) {
    ALL("All Chats"),
    UNREAD("Unread"),
    GROUPS("Groups"),
    ENCRYPTED("E2EE Verified")
}

data class ChatUiState(
    val conversations: List<ConversationEntity> = emptyList(),
    val contacts: List<ContactEntity> = emptyList(),
    val searchQuery: String = "",
    val activeFilter: ChatFilterTab = ChatFilterTab.ALL,
    val selectedConversationId: String? = null,
    val isRecordingVoice: Boolean = false,
    val voiceRecordingSeconds: Int = 0,
    val replyingToMessage: MessageEntity? = null,
    val showAttachmentSheet: Boolean = false,
    val showSecuritySheet: Boolean = false,
    val showDisappearingSheet: Boolean = false,
    val showNewChatDialog: Boolean = false,
    val inspectingEncryptedMessage: MessageEntity? = null
)

class ChatViewModel(
    private val repository: ChatRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _activeFilter = MutableStateFlow(ChatFilterTab.ALL)
    private val _selectedConversationId = MutableStateFlow<String?>(null)
    private val _replyingToMessage = MutableStateFlow<MessageEntity?>(null)
    private val _showAttachmentSheet = MutableStateFlow(false)
    private val _showSecuritySheet = MutableStateFlow(false)
    private val _showDisappearingSheet = MutableStateFlow(false)
    private val _showNewChatDialog = MutableStateFlow(false)
    private val _inspectingEncryptedMessage = MutableStateFlow<MessageEntity?>(null)

    private val _isRecordingVoice = MutableStateFlow(false)
    private val _voiceRecordingSeconds = MutableStateFlow(0)

    val fileShares: StateFlow<List<FileShareItem>> = repository.fileShareItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredConversations: StateFlow<List<ConversationEntity>> = combine(
        repository.allConversations,
        _searchQuery,
        _activeFilter
    ) { list, query, filter ->
        list.filter { conv ->
            val matchesQuery = query.isBlank() ||
                    conv.title.contains(query, ignoreCase = true) ||
                    conv.lastMessageText.contains(query, ignoreCase = true)

            val matchesFilter = when (filter) {
                ChatFilterTab.ALL -> true
                ChatFilterTab.UNREAD -> conv.unreadCount > 0
                ChatFilterTab.GROUPS -> conv.isGroup
                ChatFilterTab.ENCRYPTED -> conv.isVerifiedE2EE
            }

            matchesQuery && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<ContactEntity>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeConversation: StateFlow<ConversationEntity?> = _selectedConversationId.flatMapLatest { id ->
        if (id != null) repository.getConversation(id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeMessages: StateFlow<List<MessageEntity>> = _selectedConversationId.flatMapLatest { id ->
        if (id != null) repository.getMessages(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<ChatUiState> = combine(
        _searchQuery,
        _activeFilter,
        _selectedConversationId,
        _replyingToMessage,
        _showAttachmentSheet,
        _showSecuritySheet,
        _showDisappearingSheet,
        _showNewChatDialog,
        _inspectingEncryptedMessage,
        _isRecordingVoice,
        _voiceRecordingSeconds
    ) { array ->
        ChatUiState(
            searchQuery = array[0] as String,
            activeFilter = array[1] as ChatFilterTab,
            selectedConversationId = array[2] as String?,
            replyingToMessage = array[3] as MessageEntity?,
            showAttachmentSheet = array[4] as Boolean,
            showSecuritySheet = array[5] as Boolean,
            showDisappearingSheet = array[6] as Boolean,
            showNewChatDialog = array[7] as Boolean,
            inspectingEncryptedMessage = array[8] as MessageEntity?,
            isRecordingVoice = array[9] as Boolean,
            voiceRecordingSeconds = array[10] as Int
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChatUiState())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setActiveFilter(filter: ChatFilterTab) {
        _activeFilter.value = filter
    }

    fun selectConversation(id: String?) {
        _selectedConversationId.value = id
        _replyingToMessage.value = null
    }

    fun setReplyingTo(message: MessageEntity?) {
        _replyingToMessage.value = message
    }

    fun setShowAttachmentSheet(show: Boolean) {
        _showAttachmentSheet.value = show
    }

    fun setShowSecuritySheet(show: Boolean) {
        _showSecuritySheet.value = show
    }

    fun setShowDisappearingSheet(show: Boolean) {
        _showDisappearingSheet.value = show
    }

    fun setShowNewChatDialog(show: Boolean) {
        _showNewChatDialog.value = show
    }

    fun setInspectingEncryptedMessage(message: MessageEntity?) {
        _inspectingEncryptedMessage.value = message
    }

    fun sendMessage(text: String) {
        val convId = _selectedConversationId.value ?: return
        if (text.isBlank()) return
        val reply = _replyingToMessage.value
        viewModelScope.launch {
            repository.sendMessage(
                conversationId = convId,
                text = text.trim(),
                replyToId = reply?.id,
                replyToText = reply?.text
            )
            _replyingToMessage.value = null
        }
    }

    fun sendVoiceNote(durationSecs: Int, waveform: String) {
        val convId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            repository.sendVoiceNote(convId, durationSecs, waveform)
        }
    }

    fun sendFileAttachment(fileName: String, sizeBytes: Long, category: FileCategory, mimeType: String, targetPlatform: TargetPlatform) {
        val convId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            repository.sendFileAttachment(convId, fileName, sizeBytes, category, mimeType, targetPlatform)
            _showAttachmentSheet.value = false
        }
    }

    fun reactToMessage(messageId: String, emoji: String) {
        viewModelScope.launch {
            repository.reactToMessage(messageId, emoji)
        }
    }

    fun updateDisappearingTimer(durationSeconds: Long) {
        val convId = _selectedConversationId.value ?: return
        viewModelScope.launch {
            repository.updateDisappearingTimer(convId, durationSeconds)
            _showDisappearingSheet.value = false
        }
    }

    fun toggleE2EEVerified() {
        val conv = activeConversation.value ?: return
        viewModelScope.launch {
            repository.setE2EEVerified(conv.id, !conv.isVerifiedE2EE)
        }
    }

    fun togglePin(conversationId: String) {
        viewModelScope.launch {
            repository.togglePin(conversationId)
        }
    }

    fun createNewChat(title: String, isGroup: Boolean, participants: String) {
        viewModelScope.launch {
            repository.createNewChat(title, isGroup, participants)
            _showNewChatDialog.value = false
        }
    }
}
