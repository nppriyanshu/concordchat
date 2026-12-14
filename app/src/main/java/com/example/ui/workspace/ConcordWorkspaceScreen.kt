package com.example.ui.workspace

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.UserEntity
import com.example.domain.model.ChannelType
import com.example.domain.model.MemberRole
import com.example.domain.model.MemberUi
import com.example.ui.theme.ChannelSidebarBg
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.ObsidianRail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConcordWorkspaceScreen(
    viewModel: WorkspaceViewModel
) {
    val selection by viewModel.selection.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val servers by viewModel.servers.collectAsStateWithLifecycle()
    val channels by viewModel.channels.collectAsStateWithLifecycle()
    val activeServer by viewModel.activeServer.collectAsStateWithLifecycle()
    val activeChannel by viewModel.activeChannel.collectAsStateWithLifecycle()
    val directThreads by viewModel.directThreads.collectAsStateWithLifecycle()
    val activeDm by viewModel.activeDmThread.collectAsStateWithLifecycle()
    val members by viewModel.serverMembers.collectAsStateWithLifecycle()
    val myRole by viewModel.myRoleInActiveServer.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val activeVoice by viewModel.activeVoice.collectAsStateWithLifecycle()
    val micLevel by viewModel.micLevel.collectAsStateWithLifecycle()

    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showServerDialog by remember { mutableStateOf(false) }
    var showCreateChannelDialog by remember { mutableStateOf(false) }
    var showNewDmDialog by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showMembersDrawer by remember { mutableStateOf(false) }
    var showDesktopMembers by remember { mutableStateOf(true) }
    var selectedProfileUser by remember { mutableStateOf<Pair<UserEntity, MemberRole?>?>(null) }
    var previewImageUri by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selection.feedbackMessage) {
        val msg = selection.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val activeVoiceChannel = channels.firstOrNull { it.entity.id == activeVoice?.channelId }
    val voiceChannels = channels.filter { it.type == ChannelType.VOICE }.map { it.entity }

    val onCopyInvite: (String) -> Unit = { code ->
        clipboardManager.setText(AnnotatedString(code))
        viewModel.showFeedback("Invite code $code copied to clipboard")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            // Adaptive Tablet / Desktop 3-4 Pane Layout
            Row(modifier = Modifier.fillMaxSize()) {
                ServerRail(
                    servers = servers,
                    selectedServerId = selection.selectedServerId,
                    isHomeSelected = selection.mode == WorkspaceMode.DIRECT_MESSAGES,
                    onSelectHome = viewModel::selectHomeDirectMessages,
                    onSelectServer = viewModel::selectServer,
                    onAddOrJoinServer = { showServerDialog = true }
                )

                ChannelSidebar(
                    mode = selection.mode,
                    activeServer = activeServer,
                    channels = channels,
                    selectedChannelId = selection.selectedChannelId,
                    myRole = myRole,
                    directThreads = directThreads,
                    selectedDmThreadId = selection.selectedDmThreadId,
                    currentUser = currentUser,
                    activeVoice = activeVoice,
                    activeVoiceChannelName = activeVoiceChannel?.entity?.name,
                    onSelectTextChannel = viewModel::selectTextChannel,
                    onJoinVoiceChannel = viewModel::joinVoiceChannel,
                    onCreateChannelClick = { showCreateChannelDialog = true },
                    onSelectDmThread = viewModel::selectDmThread,
                    onNewDmClick = { showNewDmDialog = true },
                    onCopyInviteCode = onCopyInvite,
                    onToggleMute = viewModel::toggleVoiceMute,
                    onToggleDeafen = viewModel::toggleVoiceDeafen,
                    onLeaveVoice = viewModel::leaveVoiceChannel,
                    onExpandVoiceStage = { viewModel.setVoiceStageExpanded(true) },
                    onOpenProfileStatus = { showProfileSheet = true },
                    modifier = Modifier.width(256.dp)
                )

                ChatPane(
                    mode = selection.mode,
                    activeChannel = activeChannel?.entity,
                    voiceChannels = voiceChannels,
                    activeDm = activeDm,
                    messages = messages,
                    currentUser = currentUser,
                    myRole = myRole,
                    replyTarget = selection.replyTarget,
                    editingMessage = selection.editingMessage,
                    pendingMediaUri = selection.pendingMediaUri,
                    showMenuButton = false,
                    showMembersToggle = true,
                    onOpenMenu = {},
                    onToggleMembers = { showDesktopMembers = !showDesktopMembers },
                    onQuickJoinVoice = viewModel::joinVoiceChannel,
                    onSendOrSave = viewModel::sendOrSaveMessage,
                    onSetPendingMedia = viewModel::setPendingMediaUri,
                    onSetReplyTarget = viewModel::setReplyTarget,
                    onSetEditingMessage = viewModel::setEditingMessage,
                    onDeleteMessage = viewModel::deleteMessage,
                    onToggleReaction = viewModel::toggleReaction,
                    onOpenImagePreview = { previewImageUri = it },
                    onUserAvatarClick = { user ->
                        val role = members.firstOrNull { it.user.id == user.id }?.role
                        selectedProfileUser = user to role
                    },
                    modifier = Modifier.weight(1f)
                )

                if (selection.mode == WorkspaceMode.SERVER && showDesktopMembers) {
                    MembersPanel(
                        members = members,
                        onMemberClick = { m -> selectedProfileUser = m.user to m.role },
                        modifier = Modifier.width(236.dp)
                    )
                }
            }
        } else {
            // Mobile Adaptive Drawer Layout
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

            BackHandler(enabled = drawerState.isOpen) {
                scope.launch { drawerState.close() }
            }
            BackHandler(enabled = showMembersDrawer) {
                showMembersDrawer = false
            }
            BackHandler(enabled = selection.isVoiceStageExpanded) {
                viewModel.setVoiceStageExpanded(false)
            }
            BackHandler(enabled = !drawerState.isOpen && !showMembersDrawer && selection.mode == WorkspaceMode.DIRECT_MESSAGES && servers.isNotEmpty()) {
                viewModel.selectServer(servers.first().id)
            }

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = ChannelSidebarBg,
                        modifier = Modifier.width(328.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxHeight()) {
                            ServerRail(
                                servers = servers,
                                selectedServerId = selection.selectedServerId,
                                isHomeSelected = selection.mode == WorkspaceMode.DIRECT_MESSAGES,
                                onSelectHome = viewModel::selectHomeDirectMessages,
                                onSelectServer = viewModel::selectServer,
                                onAddOrJoinServer = { showServerDialog = true },
                                modifier = Modifier.background(ObsidianRail)
                            )
                            ChannelSidebar(
                                mode = selection.mode,
                                activeServer = activeServer,
                                channels = channels,
                                selectedChannelId = selection.selectedChannelId,
                                myRole = myRole,
                                directThreads = directThreads,
                                selectedDmThreadId = selection.selectedDmThreadId,
                                currentUser = currentUser,
                                activeVoice = activeVoice,
                                activeVoiceChannelName = activeVoiceChannel?.entity?.name,
                                onSelectTextChannel = { ch ->
                                    viewModel.selectTextChannel(ch)
                                    scope.launch { drawerState.close() }
                                },
                                onJoinVoiceChannel = { ch ->
                                    viewModel.joinVoiceChannel(ch)
                                    scope.launch { drawerState.close() }
                                },
                                onCreateChannelClick = { showCreateChannelDialog = true },
                                onSelectDmThread = { dmId ->
                                    viewModel.selectDmThread(dmId)
                                    scope.launch { drawerState.close() }
                                },
                                onNewDmClick = { showNewDmDialog = true },
                                onCopyInviteCode = onCopyInvite,
                                onToggleMute = viewModel::toggleVoiceMute,
                                onToggleDeafen = viewModel::toggleVoiceDeafen,
                                onLeaveVoice = viewModel::leaveVoiceChannel,
                                onExpandVoiceStage = {
                                    viewModel.setVoiceStageExpanded(true)
                                    scope.launch { drawerState.close() }
                                },
                                onOpenProfileStatus = { showProfileSheet = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            ) {
                ChatPane(
                    mode = selection.mode,
                    activeChannel = activeChannel?.entity,
                    voiceChannels = voiceChannels,
                    activeDm = activeDm,
                    messages = messages,
                    currentUser = currentUser,
                    myRole = myRole,
                    replyTarget = selection.replyTarget,
                    editingMessage = selection.editingMessage,
                    pendingMediaUri = selection.pendingMediaUri,
                    showMenuButton = true,
                    showMembersToggle = true,
                    onOpenMenu = { scope.launch { drawerState.open() } },
                    onToggleMembers = { showMembersDrawer = true },
                    onQuickJoinVoice = viewModel::joinVoiceChannel,
                    onSendOrSave = viewModel::sendOrSaveMessage,
                    onSetPendingMedia = viewModel::setPendingMediaUri,
                    onSetReplyTarget = viewModel::setReplyTarget,
                    onSetEditingMessage = viewModel::setEditingMessage,
                    onDeleteMessage = viewModel::deleteMessage,
                    onToggleReaction = viewModel::toggleReaction,
                    onOpenImagePreview = { previewImageUri = it },
                    onUserAvatarClick = { user ->
                        val role = members.firstOrNull { it.user.id == user.id }?.role
                        selectedProfileUser = user to role
                    }
                )
            }

            if (showMembersDrawer && selection.mode == WorkspaceMode.SERVER) {
                ModalBottomSheet(
                    onDismissRequest = { showMembersDrawer = false },
                    containerColor = ChannelSidebarBg
                ) {
                    Box(modifier = Modifier.height(460.dp)) {
                        MembersPanel(
                            members = members,
                            onMemberClick = { m ->
                                showMembersDrawer = false
                                selectedProfileUser = m.user to m.role
                            }
                        )
                    }
                }
            }
        }

        // Floating Snackbar feedback
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        )
    }

    // Dialogs & Bottom Sheets
    if (showServerDialog) {
        CreateOrJoinServerDialog(
            onCreateServer = viewModel::createServer,
            onJoinInvite = viewModel::joinServerByInvite,
            onDismiss = { showServerDialog = false }
        )
    }

    if (showCreateChannelDialog) {
        CreateChannelDialog(
            onCreateChannel = viewModel::createChannel,
            onDismiss = { showCreateChannelDialog = false }
        )
    }

    if (showNewDmDialog && currentUser != null) {
        NewDirectMessageDialog(
            users = allUsers,
            currentUserId = currentUser!!.id,
            onSelectUser = viewModel::startDirectMessageWith,
            onDismiss = { showNewDmDialog = false }
        )
    }

    if (showProfileSheet && currentUser != null) {
        ProfileAndStatusSheet(
            user = currentUser!!,
            onUpdateStatus = viewModel::updateMyStatus,
            onUpdateProfile = viewModel::updateMyProfile,
            onSignOut = viewModel::signOut,
            onDismiss = { showProfileSheet = false }
        )
    }

    val profileTarget = selectedProfileUser
    if (profileTarget != null && currentUser != null) {
        MemberProfileSheet(
            user = profileTarget.first,
            roleInServer = if (selection.mode == WorkspaceMode.SERVER) profileTarget.second else null,
            myRoleInServer = myRole,
            isMe = profileTarget.first.id == currentUser!!.id,
            onStartDirectMessage = { viewModel.startDirectMessageWith(profileTarget.first.id) },
            onAssignRole = { newRole ->
                viewModel.updateMemberRole(profileTarget.first.id, newRole)
                selectedProfileUser = profileTarget.first to newRole
            },
            onDismiss = { selectedProfileUser = null }
        )
    }

    if (selection.isVoiceStageExpanded && activeVoice != null && activeVoiceChannel != null) {
        VoiceStageSheet(
            channel = activeVoiceChannel.entity,
            participants = activeVoiceChannel.voiceParticipants,
            myVoiceState = activeVoice!!,
            micLevel = micLevel,
            onToggleMute = viewModel::toggleVoiceMute,
            onToggleDeafen = viewModel::toggleVoiceDeafen,
            onStartMicMonitor = viewModel::startMicMonitoring,
            onToggleSimulatedTalk = viewModel::toggleSimulatedTalk,
            onLeaveVoice = viewModel::leaveVoiceChannel,
            onDismiss = { viewModel.setVoiceStageExpanded(false) }
        )
    }

    previewImageUri?.let { uri ->
        FullScreenImageDialog(
            imageUri = uri,
            onDismiss = { previewImageUri = null }
        )
    }
}
