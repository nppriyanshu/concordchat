package com.example.ui.workspace

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.HeadsetOff
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entity.ChannelEntity
import com.example.data.local.entity.ServerEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.VoiceParticipantEntity
import com.example.domain.model.ChannelType
import com.example.domain.model.ChannelUi
import com.example.domain.model.DirectThreadUi
import com.example.domain.model.MemberRole
import com.example.domain.model.UserStatus
import com.example.ui.components.UserAvatarWithStatus
import com.example.ui.theme.ChannelSidebarBg
import com.example.ui.theme.ConcordBlurple
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.HighestSurface
import com.example.ui.theme.ObsidianRail
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ServerRail(
    servers: List<ServerEntity>,
    selectedServerId: String?,
    isHomeSelected: Boolean,
    onSelectHome: () -> Unit,
    onSelectServer: (String) -> Unit,
    onAddOrJoinServer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(72.dp)
            .fillMaxHeight()
            .background(ObsidianRail)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Home / DMs Pill
        ServerRailItem(
            selected = isHomeSelected,
            accentColor = ConcordBlurple,
            onClick = onSelectHome,
            testTag = "rail_home_dm"
        ) {
            Icon(
                imageVector = Icons.Rounded.Forum,
                contentDescription = "Direct Messages",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .width(32.dp)
                .height(2.dp)
                .background(SubtleOutline, CircleShape)
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(servers, key = { it.id }) { server ->
                val isSelected = !isHomeSelected && selectedServerId == server.id
                ServerRailItem(
                    selected = isSelected,
                    accentColor = Color(server.accentColorHex),
                    onClick = { onSelectServer(server.id) },
                    testTag = "rail_server_${server.id}"
                ) {
                    Text(
                        text = server.iconEmoji,
                        fontSize = 22.sp
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ElevatedSurface)
                        .border(1.dp, SubtleOutline, CircleShape)
                        .clickable(onClick = onAddOrJoinServer)
                        .testTag("rail_add_server"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Create or join server",
                        tint = StatusOnline,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ServerRailItem(
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    val cornerRadius by animateDpAsState(
        targetValue = if (selected) 16.dp else 24.dp,
        animationSpec = spring(),
        label = "railRadius"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor else ElevatedSurface,
        label = "railBg"
    )
    val pillHeight by animateDpAsState(
        targetValue = if (selected) 34.dp else 0.dp,
        animationSpec = spring(),
        label = "railPill"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        contentAlignment = Alignment.Center
    ) {
        if (pillHeight > 0.dp) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(4.dp)
                    .height(pillHeight)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(Color.White)
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(cornerRadius))
                .background(bgColor)
                .clickable(onClick = onClick)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
fun ChannelSidebar(
    mode: WorkspaceMode,
    activeServer: ServerEntity?,
    channels: List<ChannelUi>,
    selectedChannelId: String?,
    myRole: MemberRole,
    directThreads: List<DirectThreadUi>,
    selectedDmThreadId: String?,
    currentUser: UserEntity?,
    activeVoice: VoiceParticipantEntity?,
    activeVoiceChannelName: String?,
    onSelectTextChannel: (ChannelEntity) -> Unit,
    onJoinVoiceChannel: (ChannelEntity) -> Unit,
    onCreateChannelClick: () -> Unit,
    onSelectDmThread: (String) -> Unit,
    onNewDmClick: () -> Unit,
    onCopyInviteCode: (String) -> Unit,
    onToggleMute: () -> Unit,
    onToggleDeafen: () -> Unit,
    onLeaveVoice: () -> Unit,
    onExpandVoiceStage: () -> Unit,
    onOpenProfileStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(ChannelSidebarBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (mode == WorkspaceMode.SERVER && activeServer != null) {
            // Server Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_server_banner),
                    contentDescription = "Server header banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    ChannelSidebarBg.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = activeServer.iconEmoji, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activeServer.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = HighestSurface.copy(alpha = 0.85f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onCopyInviteCode(activeServer.inviteCode) }
                                .testTag("invite_code_chip")
                        ) {
                            Text(
                                text = "INVITE: ${activeServer.inviteCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = myRole.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = myRole.color
                        )
                    }
                }
            }

            HorizontalDivider(color = SubtleOutline.copy(alpha = 0.6f))

            val textChannels = channels.filter { it.type == ChannelType.TEXT }
            val voiceChannels = channels.filter { it.type == ChannelType.VOICE }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    ChannelSectionHeader(
                        title = "TEXT CHANNELS",
                        showAdd = myRole.canManageChannels || true,
                        onAddClick = onCreateChannelClick
                    )
                }

                items(textChannels, key = { it.entity.id }) { chUi ->
                    val selected = selectedChannelId == chUi.entity.id
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) HighestSurface else Color.Transparent)
                            .clickable { onSelectTextChannel(chUi.entity) }
                            .padding(horizontal = 10.dp)
                            .testTag("channel_text_${chUi.entity.name}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tag,
                            contentDescription = null,
                            tint = if (selected) TextPrimary else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = chUi.entity.name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (selected) TextPrimary else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    ChannelSectionHeader(
                        title = "VOICE CHANNELS",
                        showAdd = myRole.canManageChannels || true,
                        onAddClick = onCreateChannelClick
                    )
                }

                items(voiceChannels, key = { it.entity.id }) { chUi ->
                    val joinedHere = activeVoice?.channelId == chUi.entity.id
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (joinedHere) StatusOnline.copy(alpha = 0.14f) else Color.Transparent)
                                .clickable { onJoinVoiceChannel(chUi.entity) }
                                .padding(horizontal = 10.dp)
                                .testTag("channel_voice_${chUi.entity.name}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = if (joinedHere) StatusOnline else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = chUi.entity.name,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (joinedHere) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (joinedHere) StatusOnline else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (chUi.voiceParticipants.isNotEmpty()) {
                                Text(
                                    text = "${chUi.voiceParticipants.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (joinedHere) StatusOnline else TextMuted
                                )
                            }
                        }

                        // Voice participants nested under voice channel
                        chUi.voiceParticipants.forEach { vp ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 28.dp, end = 8.dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                UserAvatarWithStatus(
                                    user = vp.user,
                                    size = 24.dp,
                                    showStatus = false,
                                    isSpeaking = vp.state.isSpeaking
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = vp.user?.displayName ?: "Member",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (vp.state.isSpeaking) StatusOnline else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (vp.state.isDeafened) {
                                    Icon(
                                        Icons.Rounded.HeadsetOff,
                                        contentDescription = "Deafened",
                                        tint = DangerRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else if (vp.state.isMuted) {
                                    Icon(
                                        Icons.Rounded.MicOff,
                                        contentDescription = "Muted",
                                        tint = TextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Direct Messages Sidebar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubble,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Direct Messages",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onNewDmClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("new_dm_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Start new DM",
                        tint = TextSecondary
                    )
                }
            }
            HorizontalDivider(color = SubtleOutline.copy(alpha = 0.6f))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(directThreads, key = { it.thread.id }) { dm ->
                    val selected = selectedDmThreadId == dm.thread.id
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) HighestSurface else Color.Transparent)
                            .clickable { onSelectDmThread(dm.thread.id) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("dm_thread_${dm.otherUser.username}")
                    ) {
                        UserAvatarWithStatus(
                            user = dm.otherUser,
                            size = 38.dp,
                            statusCutoutColor = if (selected) HighestSurface else ChannelSidebarBg
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dm.otherUser.displayName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) TextPrimary else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = dm.thread.lastMessagePreview,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Bottom Voice Dock + User Profile Bar
        BottomUserDock(
            user = currentUser,
            activeVoice = activeVoice,
            activeVoiceChannelName = activeVoiceChannelName,
            onToggleMute = onToggleMute,
            onToggleDeafen = onToggleDeafen,
            onLeaveVoice = onLeaveVoice,
            onExpandVoiceStage = onExpandVoiceStage,
            onOpenProfileStatus = onOpenProfileStatus
        )
    }
}

@Composable
private fun ChannelSectionHeader(
    title: String,
    showAdd: Boolean,
    onAddClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = TextMuted,
            modifier = Modifier.weight(1f)
        )
        if (showAdd) {
            IconButton(
                onClick = onAddClick,
                modifier = Modifier
                    .size(32.dp)
                    .testTag("add_channel_${title.take(4).lowercase()}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create channel",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun BottomUserDock(
    user: UserEntity?,
    activeVoice: VoiceParticipantEntity?,
    activeVoiceChannelName: String?,
    onToggleMute: () -> Unit,
    onToggleDeafen: () -> Unit,
    onLeaveVoice: () -> Unit,
    onExpandVoiceStage: () -> Unit,
    onOpenProfileStatus: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianRail.copy(alpha = 0.9f))
    ) {
        if (activeVoice != null) {
            Surface(
                color = StatusOnline.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onExpandVoiceStage)
                    .testTag("voice_connected_dock")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = StatusOnline,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Voice Connected",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusOnline
                        )
                        Text(
                            text = activeVoiceChannelName ?: "Voice Room",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (activeVoice.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            contentDescription = "Toggle mic mute",
                            tint = if (activeVoice.isMuted) DangerRed else TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleDeafen,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (activeVoice.isDeafened) Icons.Rounded.HeadsetOff else Icons.Rounded.Headset,
                            contentDescription = "Toggle deafen",
                            tint = if (activeVoice.isDeafened) DangerRed else TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onLeaveVoice,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "Disconnect voice",
                            tint = DangerRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = SubtleOutline.copy(alpha = 0.5f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenProfileStatus)
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .testTag("bottom_user_dock")
        ) {
            UserAvatarWithStatus(
                user = user,
                size = 36.dp,
                statusCutoutColor = ObsidianRail
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user?.displayName ?: "Member",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val statusEnum = UserStatus.fromRaw(user?.status ?: "ONLINE")
                val subtitle = user?.customStatus?.takeIf { it.isNotBlank() } ?: statusEnum.label
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onOpenProfileStatus,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Profile and status settings",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
