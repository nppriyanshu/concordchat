package com.example.ui.workspace

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.HeadsetOff
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.entity.ChannelEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.VoiceParticipantEntity
import com.example.domain.model.MemberRole
import com.example.domain.model.MemberUi
import com.example.domain.model.UserStatus
import com.example.domain.model.VoiceParticipantUi
import com.example.ui.components.RoleBadgePill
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
fun MembersPanel(
    members: List<MemberUi>,
    onMemberClick: (MemberUi) -> Unit,
    modifier: Modifier = Modifier
) {
    val grouped = members.groupBy { it.role }
    val orderedRoles = listOf(
        MemberRole.OWNER,
        MemberRole.ADMIN,
        MemberRole.MODERATOR,
        MemberRole.VIP,
        MemberRole.MEMBER
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(ChannelSidebarBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Members (${members.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }
        HorizontalDivider(color = SubtleOutline.copy(alpha = 0.6f))

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxHeight()
        ) {
            orderedRoles.forEach { role ->
                val list = grouped[role].orEmpty()
                if (list.isNotEmpty()) {
                    item(key = "header_${role.name}") {
                        Text(
                            text = "${role.label.uppercase()} — ${list.size}",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = role.color,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        )
                    }
                    items(list, key = { it.user.id }) { member ->
                        val isOffline = member.status == UserStatus.OFFLINE
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onMemberClick(member) }
                                .padding(horizontal = 8.dp, vertical = 7.dp)
                                .alpha(if (isOffline) 0.55f else 1f)
                                .testTag("member_row_${member.user.username}")
                        ) {
                            UserAvatarWithStatus(
                                user = member.user,
                                size = 34.dp,
                                statusCutoutColor = ChannelSidebarBg
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.user.displayName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = member.role.color,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val sub = member.user.customStatus.takeIf { it.isNotBlank() } ?: member.status.label
                                Text(
                                    text = sub,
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MemberProfileSheet(
    user: UserEntity,
    roleInServer: MemberRole?,
    myRoleInServer: MemberRole,
    isMe: Boolean,
    onStartDirectMessage: () -> Unit,
    onAssignRole: (MemberRole) -> Unit,
    onDismiss: () -> Unit
) {
    val status = UserStatus.fromRaw(user.status)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatarWithStatus(
                    user = user,
                    size = 64.dp,
                    statusCutoutColor = ElevatedSurface
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = user.displayName,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        roleInServer?.let { RoleBadgePill(role = it) }
                    }
                    Text(
                        text = "@${user.username} · ${status.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = status.color
                    )
                    if (user.customStatus.isNotBlank()) {
                        Text(
                            text = user.customStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            if (user.bio.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianRail,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = user.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (!isMe) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        onStartDirectMessage()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ConcordBlurple),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("member_message_button")
                ) {
                    Icon(Icons.Rounded.ChatBubble, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Direct Message")
                }
            }

            if (roleInServer != null && myRoleInServer.canManageRoles && roleInServer != MemberRole.OWNER && !isMe) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "ASSIGN SERVER ROLE",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(MemberRole.ADMIN, MemberRole.MODERATOR, MemberRole.VIP, MemberRole.MEMBER).forEach { candidate ->
                        val selected = roleInServer == candidate
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) candidate.color.copy(alpha = 0.22f) else HighestSurface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (selected) candidate.color else SubtleOutline
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onAssignRole(candidate) }
                                .testTag("assign_role_${candidate.name.lowercase()}")
                        ) {
                            Text(
                                text = candidate.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) candidate.color else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceStageSheet(
    channel: ChannelEntity,
    participants: List<VoiceParticipantUi>,
    myVoiceState: VoiceParticipantEntity,
    micLevel: Float,
    onToggleMute: () -> Unit,
    onToggleDeafen: () -> Unit,
    onStartMicMonitor: () -> Unit,
    onToggleSimulatedTalk: () -> Unit,
    onLeaveVoice: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartMicMonitor()
        } else {
            onToggleSimulatedTalk()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianRail,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = StatusOnline.copy(alpha = 0.16f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = StatusOnline)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${participants.size} connected · Voice Stage",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusOnline
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live audio level visualizer strip
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedSurface)
                    .padding(horizontal = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = if (myVoiceState.isMuted) TextMuted else StatusOnline,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                val barCount = 18
                for (i in 0 until barCount) {
                    val threshold = (i + 1).toFloat() / barCount
                    val active = !myVoiceState.isMuted && !myVoiceState.isDeafened &&
                        (micLevel >= threshold * 0.8f || (myVoiceState.isSpeaking && i % 2 == 0))
                    val targetHeight by animateDpAsState(
                        targetValue = if (active) (14 + (i % 4) * 5).dp else 5.dp,
                        animationSpec = spring(),
                        label = "voiceBar"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(targetHeight)
                            .clip(CircleShape)
                            .background(if (active) StatusOnline else SubtleOutline)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Connected participants grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 132.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                items(participants, key = { it.state.userId }) { vp ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedSurface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            if (vp.state.isSpeaking) StatusOnline else SubtleOutline
                        )
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            UserAvatarWithStatus(
                                user = vp.user,
                                size = 50.dp,
                                showStatus = false,
                                isSpeaking = vp.state.isSpeaking
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = vp.user?.displayName ?: "Member",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val badgeText = when {
                                vp.state.isDeafened -> "Deafened"
                                vp.state.isMuted -> "Muted"
                                vp.state.isSpeaking -> "Speaking"
                                else -> "Listening"
                            }
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (vp.state.isSpeaking) StatusOnline else TextMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Live Mic Monitor / Speaking Check button
            OutlinedButton(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        onStartMicMonitor()
                        onToggleSimulatedTalk()
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleOutline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_mic_test_button")
            ) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (myVoiceState.isSpeaking) "Speaking Active (Tap to Stop)" else "Enable Live Mic / Talk Pulse",
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Voice Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (myVoiceState.isMuted) Color.White else ElevatedSurface,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleMute)
                        .testTag("voice_stage_mute")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (myVoiceState.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            contentDescription = "Mute microphone",
                            tint = if (myVoiceState.isMuted) ObsidianRail else TextPrimary
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (myVoiceState.isDeafened) Color.White else ElevatedSurface,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleDeafen)
                        .testTag("voice_stage_deafen")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (myVoiceState.isDeafened) Icons.Rounded.HeadsetOff else Icons.Rounded.Headset,
                            contentDescription = "Deafen audio",
                            tint = if (myVoiceState.isDeafened) ObsidianRail else TextPrimary
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = DangerRed,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onLeaveVoice)
                        .testTag("voice_stage_disconnect")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "Leave voice channel",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}
