package com.example.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.VoiceAudioMonitor
import com.example.data.local.entity.ChannelEntity
import com.example.data.local.entity.ServerEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.VoiceParticipantEntity
import com.example.data.repository.ConcordRepository
import com.example.domain.model.ChannelType
import com.example.domain.model.ChannelUi
import com.example.domain.model.ChatMessageUi
import com.example.domain.model.DirectThreadUi
import com.example.domain.model.MemberRole
import com.example.domain.model.MemberUi
import com.example.domain.model.UserStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WorkspaceMode {
    SERVER,
    DIRECT_MESSAGES
}

data class WorkspaceSelectionState(
    val mode: WorkspaceMode = WorkspaceMode.SERVER,
    val selectedServerId: String? = null,
    val selectedChannelId: String? = null,
    val selectedDmThreadId: String? = null,
    val replyTarget: ChatMessageUi? = null,
    val editingMessage: ChatMessageUi? = null,
    val pendingMediaUri: String? = null,
    val isVoiceStageExpanded: Boolean = false,
    val feedbackMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class WorkspaceViewModel(
    private val repository: ConcordRepository,
    private val currentUserId: String,
    private val voiceAudioMonitor: VoiceAudioMonitor = VoiceAudioMonitor()
) : ViewModel() {

    private val _selection = MutableStateFlow(WorkspaceSelectionState())
    val selection: StateFlow<WorkspaceSelectionState> = _selection.asStateFlow()

    private val _micLevel = MutableStateFlow(0f)
    val micLevel: StateFlow<Float> = _micLevel.asStateFlow()

    private var micJob: Job? = null

    val currentUser: StateFlow<UserEntity?> = repository.currentUserFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val allUsers: StateFlow<List<UserEntity>> = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val servers: StateFlow<List<ServerEntity>> = repository.observeServersForUser(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val directThreads: StateFlow<List<DirectThreadUi>> = repository.observeDirectThreads(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeVoice: StateFlow<VoiceParticipantEntity?> = repository.observeActiveVoice(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val channels: StateFlow<List<ChannelUi>> = _selection
        .flatMapLatest { sel ->
            val srvId = sel.selectedServerId
            if (srvId == null) flowOf(emptyList()) else repository.observeChannelsWithVoice(srvId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val serverMembers: StateFlow<List<MemberUi>> = _selection
        .flatMapLatest { sel ->
            val srvId = sel.selectedServerId
            if (srvId == null) flowOf(emptyList()) else repository.observeServerMembers(srvId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeServer: StateFlow<ServerEntity?> = combine(servers, _selection) { list, sel ->
        list.firstOrNull { it.id == sel.selectedServerId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeChannel: StateFlow<ChannelUi?> = combine(channels, _selection) { list, sel ->
        list.firstOrNull { it.entity.id == sel.selectedChannelId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeDmThread: StateFlow<DirectThreadUi?> = combine(directThreads, _selection) { list, sel ->
        list.firstOrNull { it.thread.id == sel.selectedDmThreadId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val myRoleInActiveServer: StateFlow<MemberRole> = combine(serverMembers) { arrays ->
        val members = arrays[0]
        members.firstOrNull { it.user.id == currentUserId }?.role ?: MemberRole.MEMBER
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), MemberRole.MEMBER)

    val messages: StateFlow<List<ChatMessageUi>> = _selection
        .flatMapLatest { sel ->
            when (sel.mode) {
                WorkspaceMode.SERVER -> {
                    val chId = sel.selectedChannelId
                    if (chId == null) flowOf(emptyList())
                    else repository.observeMessages(chId, currentUserId, sel.selectedServerId)
                }
                WorkspaceMode.DIRECT_MESSAGES -> {
                    val dmId = sel.selectedDmThreadId
                    if (dmId == null) flowOf(emptyList())
                    else repository.observeMessages(dmId, currentUserId, null)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val userServers = repository.observeServersForUser(currentUserId).first()
            val savedServerId = repository.lastServerIdFlow.first()
            val savedChannelId = repository.lastChannelIdFlow.first()

            val targetServer = userServers.firstOrNull { it.id == savedServerId } ?: userServers.firstOrNull()
            if (targetServer != null) {
                val chs = repository.observeChannelsWithVoice(targetServer.id).first()
                val targetChannel = chs.firstOrNull { it.entity.id == savedChannelId && it.type == ChannelType.TEXT }
                    ?: chs.firstOrNull { it.type == ChannelType.TEXT }
                _selection.update {
                    it.copy(
                        mode = WorkspaceMode.SERVER,
                        selectedServerId = targetServer.id,
                        selectedChannelId = targetChannel?.entity?.id
                    )
                }
            } else {
                _selection.update { it.copy(mode = WorkspaceMode.DIRECT_MESSAGES) }
            }
        }
    }

    fun selectHomeDirectMessages() {
        viewModelScope.launch {
            val threads = directThreads.value
            val currentDm = _selection.value.selectedDmThreadId ?: threads.firstOrNull()?.thread?.id
            _selection.update {
                it.copy(
                    mode = WorkspaceMode.DIRECT_MESSAGES,
                    selectedDmThreadId = currentDm,
                    replyTarget = null,
                    editingMessage = null,
                    pendingMediaUri = null
                )
            }
        }
    }

    fun selectServer(serverId: String) {
        viewModelScope.launch {
            val chs = repository.observeChannelsWithVoice(serverId).first()
            val firstText = chs.firstOrNull { it.type == ChannelType.TEXT } ?: chs.firstOrNull()
            _selection.update {
                it.copy(
                    mode = WorkspaceMode.SERVER,
                    selectedServerId = serverId,
                    selectedChannelId = firstText?.entity?.id,
                    replyTarget = null,
                    editingMessage = null,
                    pendingMediaUri = null
                )
            }
            repository.saveLastSelection(serverId, firstText?.entity?.id)
        }
    }

    fun selectTextChannel(channel: ChannelEntity) {
        _selection.update {
            it.copy(
                mode = WorkspaceMode.SERVER,
                selectedServerId = channel.serverId,
                selectedChannelId = channel.id,
                replyTarget = null,
                editingMessage = null,
                pendingMediaUri = null
            )
        }
        viewModelScope.launch {
            repository.saveLastSelection(channel.serverId, channel.id)
        }
    }

    fun selectDmThread(threadId: String) {
        _selection.update {
            it.copy(
                mode = WorkspaceMode.DIRECT_MESSAGES,
                selectedDmThreadId = threadId,
                replyTarget = null,
                editingMessage = null,
                pendingMediaUri = null
            )
        }
    }

    fun startDirectMessageWith(otherUserId: String) {
        if (otherUserId == currentUserId) return
        viewModelScope.launch {
            val thread = repository.openOrCreateDirectThread(currentUserId, otherUserId)
            _selection.update {
                it.copy(
                    mode = WorkspaceMode.DIRECT_MESSAGES,
                    selectedDmThreadId = thread.id,
                    replyTarget = null,
                    editingMessage = null,
                    pendingMediaUri = null
                )
            }
        }
    }

    fun joinVoiceChannel(channel: ChannelEntity) {
        viewModelScope.launch {
            repository.joinVoiceChannel(channel.id, channel.serverId, currentUserId)
            _selection.update { it.copy(isVoiceStageExpanded = true) }
        }
    }

    fun leaveVoiceChannel() {
        stopMicMonitoring()
        viewModelScope.launch {
            repository.leaveVoiceChannel(currentUserId)
            _selection.update { it.copy(isVoiceStageExpanded = false) }
        }
    }

    fun setVoiceStageExpanded(expanded: Boolean) {
        _selection.update { it.copy(isVoiceStageExpanded = expanded) }
    }

    fun toggleVoiceMute() {
        val current = activeVoice.value ?: return
        val nextMuted = !current.isMuted
        if (nextMuted) stopMicMonitoring()
        viewModelScope.launch {
            repository.setVoiceMuted(currentUserId, nextMuted)
        }
    }

    fun toggleVoiceDeafen() {
        val current = activeVoice.value ?: return
        val nextDeafened = !current.isDeafened
        if (nextDeafened) stopMicMonitoring()
        viewModelScope.launch {
            repository.setVoiceDeafened(currentUserId, nextDeafened)
        }
    }

    fun startMicMonitoring() {
        if (micJob?.isActive == true) return
        micJob = viewModelScope.launch {
            voiceAudioMonitor.micLevelFlow().collect { level ->
                _micLevel.value = level
                val isSpeaking = level > 0.08f
                repository.setVoiceSpeaking(currentUserId, isSpeaking)
            }
        }
    }

    fun stopMicMonitoring() {
        micJob?.cancel()
        micJob = null
        _micLevel.value = 0f
        viewModelScope.launch {
            repository.setVoiceSpeaking(currentUserId, false)
        }
    }

    fun toggleSimulatedTalk() {
        val current = activeVoice.value ?: return
        if (current.isMuted || current.isDeafened) return
        viewModelScope.launch {
            val nextSpeaking = !current.isSpeaking
            _micLevel.value = if (nextSpeaking) 0.72f else 0f
            repository.setVoiceSpeaking(currentUserId, nextSpeaking)
        }
    }

    fun setPendingMediaUri(uri: String?) {
        _selection.update { it.copy(pendingMediaUri = uri) }
    }

    fun setReplyTarget(message: ChatMessageUi?) {
        _selection.update { it.copy(replyTarget = message, editingMessage = null) }
    }

    fun setEditingMessage(message: ChatMessageUi?) {
        _selection.update { it.copy(editingMessage = message, replyTarget = null) }
    }

    fun sendOrSaveMessage(text: String) {
        val sel = _selection.value
        val editing = sel.editingMessage
        if (editing != null) {
            viewModelScope.launch {
                repository.editMessage(editing.entity.id, text)
                _selection.update { it.copy(editingMessage = null) }
            }
            return
        }

        val (convId, convType) = when (sel.mode) {
            WorkspaceMode.SERVER -> (sel.selectedChannelId ?: return) to "CHANNEL"
            WorkspaceMode.DIRECT_MESSAGES -> (sel.selectedDmThreadId ?: return) to "DM"
        }

        val media = sel.pendingMediaUri
        val reply = sel.replyTarget
        if (text.trim().isEmpty() && media == null) return

        viewModelScope.launch {
            repository.sendMessage(
                conversationId = convId,
                conversationType = convType,
                senderId = currentUserId,
                content = text,
                mediaUri = media,
                replyTo = reply
            )
            _selection.update { it.copy(replyTarget = null, pendingMediaUri = null) }
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    fun toggleReaction(messageId: String, emoji: String) {
        viewModelScope.launch {
            repository.toggleReaction(messageId, currentUserId, emoji)
        }
    }

    fun createServer(
        name: String,
        description: String,
        iconEmoji: String,
        accentColorHex: Long,
        initialTextChannel: String,
        initialVoiceChannel: String
    ) {
        viewModelScope.launch {
            val res = repository.createServer(
                ownerId = currentUserId,
                name = name,
                description = description,
                iconEmoji = iconEmoji,
                accentColorHex = accentColorHex,
                initialTextChannel = initialTextChannel,
                initialVoiceChannel = initialVoiceChannel
            )
            res.fold(
                onSuccess = { srv ->
                    selectServer(srv.id)
                    showFeedback("Created ${srv.name} (Invite: ${srv.inviteCode})")
                },
                onFailure = { err ->
                    showFeedback(err.message ?: "Could not create server")
                }
            )
        }
    }

    fun joinServerByInvite(code: String) {
        viewModelScope.launch {
            val res = repository.joinServerByInvite(currentUserId, code)
            res.fold(
                onSuccess = { srv ->
                    selectServer(srv.id)
                    showFeedback("Joined ${srv.name}!")
                },
                onFailure = { err ->
                    showFeedback(err.message ?: "Invalid invite code")
                }
            )
        }
    }

    fun createChannel(name: String, topic: String, type: ChannelType) {
        val serverId = _selection.value.selectedServerId ?: return
        viewModelScope.launch {
            val res = repository.createChannel(serverId, name, topic, type)
            res.fold(
                onSuccess = { ch ->
                    if (type == ChannelType.TEXT) {
                        selectTextChannel(ch)
                    } else {
                        joinVoiceChannel(ch)
                    }
                    showFeedback("Created ${if (type == ChannelType.TEXT) "#" else "🔊 "}${ch.name}")
                },
                onFailure = { err ->
                    showFeedback(err.message ?: "Could not create channel")
                }
            )
        }
    }

    fun deleteChannel(channelId: String) {
        viewModelScope.launch {
            repository.deleteChannel(channelId)
            val srvId = _selection.value.selectedServerId ?: return@launch
            if (_selection.value.selectedChannelId == channelId) {
                val chs = repository.observeChannelsWithVoice(srvId).first()
                _selection.update { it.copy(selectedChannelId = chs.firstOrNull { c -> c.type == ChannelType.TEXT }?.entity?.id) }
            }
        }
    }

    fun updateMemberRole(targetUserId: String, role: MemberRole) {
        val serverId = _selection.value.selectedServerId ?: return
        viewModelScope.launch {
            repository.updateMemberRole(serverId, targetUserId, role)
            showFeedback("Updated role to ${role.label}")
        }
    }

    fun updateMyStatus(status: UserStatus) {
        viewModelScope.launch {
            repository.updateStatus(currentUserId, status)
        }
    }

    fun updateMyProfile(displayName: String, bio: String, customStatus: String) {
        viewModelScope.launch {
            repository.updateProfile(currentUserId, displayName, bio, customStatus)
            showFeedback("Profile updated")
        }
    }

    fun signOut() {
        stopMicMonitoring()
        viewModelScope.launch {
            repository.signOut(currentUserId)
        }
    }

    fun showFeedback(message: String) {
        _selection.update { it.copy(feedbackMessage = message) }
    }

    fun clearFeedback() {
        _selection.update { it.copy(feedbackMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        micJob?.cancel()
    }
}
