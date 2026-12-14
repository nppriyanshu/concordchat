package com.example.ui.workspace

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.local.entity.UserEntity
import com.example.domain.model.ChannelType
import com.example.domain.model.UserStatus
import com.example.ui.components.UserAvatarWithStatus
import com.example.ui.theme.ConcordBlurple
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.HighestSurface
import com.example.ui.theme.ObsidianRail
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateOrJoinServerDialog(
    onCreateServer: (name: String, desc: String, emoji: String, colorHex: Long, textCh: String, voiceCh: String) -> Unit,
    onJoinInvite: (code: String) -> Unit,
    onDismiss: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    var serverName by remember { mutableStateOf("") }
    var serverDesc by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🚀") }
    var selectedColor by remember { mutableLongStateOf(0xFF5865F2L) }
    var initialText by remember { mutableStateOf("general") }
    var initialVoice by remember { mutableStateOf("Lounge") }
    var inviteCode by remember { mutableStateOf("") }

    val emojis = listOf("🚀", "⚡", "🎮", "🎨", "🎧", "🔥", "🌙", "💎")
    val colors = listOf(0xFF5865F2L, 0xFFA855F7L, 0xFF0EA5E9L, 0xFF10B981L, 0xFFF43F5EL, 0xFFF59E0BL)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = if (tabIndex == 0) "Create a Community Server" else "Join via Invite",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TabRow(
                    selectedTabIndex = tabIndex,
                    containerColor = ObsidianRail,
                    contentColor = ElectricCyan
                ) {
                    Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Create") })
                    Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Join Invite") })
                }

                if (tabIndex == 0) {
                    OutlinedTextField(
                        value = serverName,
                        onValueChange = { serverName = it },
                        label = { Text("Server Name") },
                        placeholder = { Text("e.g. Pixel Craft Club") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_server_name")
                    )
                    OutlinedTextField(
                        value = serverDesc,
                        onValueChange = { serverDesc = it },
                        label = { Text("Description") },
                        placeholder = { Text("What is this community about?") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Icon & Accent", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        emojis.forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selectedEmoji == emoji) Color(selectedColor) else ObsidianRail)
                                    .clickable { selectedEmoji = emoji },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 18.sp)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        colors.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .then(
                                        if (selectedColor == hex) Modifier.border(2.dp, Color.White, CircleShape)
                                        else Modifier
                                    )
                                    .clickable { selectedColor = hex }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = initialText,
                            onValueChange = { initialText = it },
                            label = { Text("# Text") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = initialVoice,
                            onValueChange = { initialVoice = it },
                            label = { Text("🔊 Voice") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = inviteCode,
                        onValueChange = { inviteCode = it.uppercase() },
                        label = { Text("Invite Code") },
                        placeholder = { Text("DEVLAB, NIGHT8, SYNTH26") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("join_invite_input")
                    )
                    Text("Available community codes:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("DEVLAB", "NIGHT8", "SYNTH26").forEach { code ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HighestSurface,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { inviteCode = code }
                            ) {
                                Text(
                                    text = code,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (tabIndex == 0) {
                        onCreateServer(serverName, serverDesc, selectedEmoji, selectedColor, initialText, initialVoice)
                    } else {
                        onJoinInvite(inviteCode)
                    }
                    onDismiss()
                },
                enabled = if (tabIndex == 0) serverName.trim().length >= 2 else inviteCode.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ConcordBlurple),
                modifier = Modifier.testTag("confirm_server_dialog")
            ) {
                Text(if (tabIndex == 0) "Create Server" else "Join Server")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CreateChannelDialog(
    onCreateChannel: (name: String, topic: String, type: ChannelType) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(ChannelType.TEXT) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Create Channel", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ChannelTypeOption(
                        label = "Text",
                        icon = Icons.Rounded.Tag,
                        selected = type == ChannelType.TEXT,
                        onClick = { type = ChannelType.TEXT },
                        modifier = Modifier.weight(1f)
                    )
                    ChannelTypeOption(
                        label = "Voice",
                        icon = Icons.Rounded.VolumeUp,
                        selected = type == ChannelType.VOICE,
                        onClick = { type = ChannelType.VOICE },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Channel Name") },
                    placeholder = { Text(if (type == ChannelType.TEXT) "design-critique" else "Chill Lounge") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_channel_name")
                )
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreateChannel(name, topic, type)
                    onDismiss()
                },
                enabled = name.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = ConcordBlurple),
                modifier = Modifier.testTag("confirm_create_channel")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ChannelTypeOption(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ConcordBlurple.copy(alpha = 0.22f) else ObsidianRail,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) ConcordBlurple else SubtleOutline),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) Color.White else TextMuted, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, color = if (selected) Color.White else TextSecondary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun NewDirectMessageDialog(
    users: List<UserEntity>,
    currentUserId: String,
    onSelectUser: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val candidates = users.filter { it.id != currentUserId }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("New Direct Message", style = MaterialTheme.typography.titleLarge) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(candidates, key = { it.id }) { user ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianRail)
                            .clickable {
                                onSelectUser(user.id)
                                onDismiss()
                            }
                            .padding(10.dp)
                    ) {
                        UserAvatarWithStatus(user = user, size = 36.dp, statusCutoutColor = ObsidianRail)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.displayName, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Text("@${user.username}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileAndStatusSheet(
    user: UserEntity,
    onUpdateStatus: (UserStatus) -> Unit,
    onUpdateProfile: (displayName: String, bio: String, customStatus: String) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    var displayName by remember(user.id) { mutableStateOf(user.displayName) }
    var customStatus by remember(user.id) { mutableStateOf(user.customStatus) }
    var bio by remember(user.id) { mutableStateOf(user.bio) }
    val currentStatus = UserStatus.fromRaw(user.status)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatarWithStatus(user = user, size = 54.dp, statusCutoutColor = ElevatedSurface)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(user.displayName, style = MaterialTheme.typography.titleLarge)
                    Text("@${user.username} · ${user.email}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }

            Text("PRESENCE STATUS", style = MaterialTheme.typography.labelMedium, color = TextMuted)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UserStatus.entries.forEach { st ->
                    val selected = currentStatus == st
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) st.color.copy(alpha = 0.2f) else ObsidianRail,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) st.color else SubtleOutline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onUpdateStatus(st) }
                            .testTag("status_option_${st.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(st.color)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = st.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else TextSecondary
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Display Name") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ConcordBlurple,
                    unfocusedBorderColor = SubtleOutline
                ),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = customStatus,
                onValueChange = { customStatus = it },
                label = { Text("Custom Status") },
                placeholder = { Text("What are you up to?") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ConcordBlurple,
                    unfocusedBorderColor = SubtleOutline
                ),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                maxLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ConcordBlurple,
                    unfocusedBorderColor = SubtleOutline
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        onSignOut()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sign Out", color = DangerRed)
                }

                Button(
                    onClick = {
                        onUpdateProfile(displayName, bio, customStatus)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ConcordBlurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Save Profile")
                }
            }
        }
    }
}

@Composable
fun FullScreenImageDialog(
    imageUri: String,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .statusBarsPadding()
        ) {
            AsyncImage(
                model = imageUri,
                contentDescription = "Full screen image preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ElevatedSurface)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close preview", tint = Color.White)
            }
        }
    }
}
