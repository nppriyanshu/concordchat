package com.example.ui.workspace

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SecurityUtils
import com.example.data.local.entity.ChannelEntity
import com.example.data.local.entity.UserEntity
import com.example.domain.model.ChannelType
import com.example.domain.model.ChatMessageUi
import com.example.domain.model.DirectThreadUi
import com.example.domain.model.MemberRole
import com.example.domain.model.UserStatus
import com.example.ui.components.EmojiPickerSheet
import com.example.ui.components.QuickReactionStrip
import com.example.ui.components.RoleBadgePill
import com.example.ui.components.UserAvatarWithStatus
import com.example.ui.components.formatMessageTime
import com.example.ui.theme.ChatCanvasBg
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatPane(
    mode: WorkspaceMode,
    activeChannel: ChannelEntity?,
    voiceChannels: List<ChannelEntity>,
    activeDm: DirectThreadUi?,
    messages: List<ChatMessageUi>,
    currentUser: UserEntity?,
    myRole: MemberRole,
    replyTarget: ChatMessageUi?,
    editingMessage: ChatMessageUi?,
    pendingMediaUri: String?,
    showMenuButton: Boolean,
    showMembersToggle: Boolean,
    onOpenMenu: () -> Unit,
    onToggleMembers: () -> Unit,
    onQuickJoinVoice: (ChannelEntity) -> Unit,
    onSendOrSave: (String) -> Unit,
    onSetPendingMedia: (String?) -> Unit,
    onSetReplyTarget: (ChatMessageUi?) -> Unit,
    onSetEditingMessage: (ChatMessageUi?) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onToggleReaction: (String, String) -> Unit,
    onOpenImagePreview: (String) -> Unit,
    onUserAvatarClick: (UserEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var composerText by remember(activeChannel?.id, activeDm?.thread?.id) { mutableStateOf("") }
    var actionTargetMessage by remember { mutableStateOf<ChatMessageUi?>(null) }
    var reactionEmojiPickerTarget by remember { mutableStateOf<ChatMessageUi?>(null) }
    var showComposerEmojiPicker by remember { mutableStateOf(false) }

    LaunchedEffect(editingMessage?.entity?.id) {
        if (editingMessage != null) {
            composerText = editingMessage.entity.content
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, activeChannel?.id, activeDm?.thread?.id) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = SecurityUtils.copyMediaToInternalStorage(context, uri)
            onSetPendingMedia(savedPath ?: uri.toString())
        }
    }

    val conversationReady = (mode == WorkspaceMode.SERVER && activeChannel != null) ||
        (mode == WorkspaceMode.DIRECT_MESSAGES && activeDm != null)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ChatCanvasBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top Header Bar
        Surface(
            color = ChatCanvasBg,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                if (showMenuButton) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_channels_drawer")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Open channels and servers",
                            tint = TextPrimary
                        )
                    }
                }

                if (mode == WorkspaceMode.SERVER && activeChannel != null) {
                    Icon(
                        imageVector = if (ChannelType.fromRaw(activeChannel.type) == ChannelType.VOICE) {
                            Icons.Rounded.VolumeUp
                        } else {
                            Icons.Rounded.Tag
                        },
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeChannel.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (activeChannel.topic.isNotBlank()) {
                            Text(
                                text = activeChannel.topic,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else if (mode == WorkspaceMode.DIRECT_MESSAGES && activeDm != null) {
                    UserAvatarWithStatus(
                        user = activeDm.otherUser,
                        size = 32.dp,
                        statusCutoutColor = ChatCanvasBg
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeDm.otherUser.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val status = UserStatus.fromRaw(activeDm.otherUser.status)
                        val sub = activeDm.otherUser.customStatus.takeIf { it.isNotBlank() } ?: status.label
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (status == UserStatus.ONLINE) StatusOnline else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = "Concord",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                    )
                }

                if (mode == WorkspaceMode.SERVER && voiceChannels.isNotEmpty()) {
                    IconButton(
                        onClick = { onQuickJoinVoice(voiceChannels.first()) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("quick_voice_join")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "Join voice channel",
                            tint = StatusOnline
                        )
                    }
                }

                if (mode == WorkspaceMode.SERVER && showMembersToggle) {
                    IconButton(
                        onClick = onToggleMembers,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_members_panel")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Group,
                            contentDescription = "Toggle server members",
                            tint = TextSecondary
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = SubtleOutline.copy(alpha = 0.55f))

        // Chat Message List
        Box(modifier = Modifier.weight(1f)) {
            if (!conversationReady) {
                EmptyConversationState(
                    title = if (mode == WorkspaceMode.DIRECT_MESSAGES) "Start a Direct Message" else "Select a Channel",
                    subtitle = "Pick a conversation from the sidebar or start a new chat."
                )
            } else if (messages.isEmpty()) {
                val targetName = if (mode == WorkspaceMode.SERVER) {
                    "#${activeChannel?.name ?: "general"}"
                } else {
                    "@${activeDm?.otherUser?.username ?: "friend"}"
                }
                EmptyConversationState(
                    title = "Welcome to $targetName",
                    subtitle = "No messages yet. Break the ice with an emoji or share a photo!"
                )
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(messages, key = { it.entity.id }) { msgUi ->
                        MessageRowItem(
                            msgUi = msgUi,
                            onLongClick = { actionTargetMessage = msgUi },
                            onReactionTap = { emoji -> onToggleReaction(msgUi.entity.id, emoji) },
                            onAddReactionTap = { reactionEmojiPickerTarget = msgUi },
                            onImageTap = onOpenImagePreview,
                            onAvatarTap = { msgUi.sender?.let(onUserAvatarClick) }
                        )
                    }
                }
            }
        }

        // Message Composer
        if (conversationReady) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ChatCanvasBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                if (replyTarget != null || editingMessage != null) {
                    Surface(
                        color = ElevatedSurface,
                        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (editingMessage != null) Icons.Rounded.Edit else Icons.AutoMirrored.Rounded.Reply,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (editingMessage != null) {
                                    "Editing message"
                                } else {
                                    "Replying to ${replyTarget?.sender?.displayName ?: "Member"}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    onSetReplyTarget(null)
                                    onSetEditingMessage(null)
                                    if (editingMessage != null) composerText = ""
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Cancel",
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (pendingMediaUri != null) {
                    Surface(
                        color = ElevatedSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleOutline),
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .widthIn(max = 220.dp)
                    ) {
                        Box(modifier = Modifier.padding(6.dp)) {
                            AsyncImage(
                                model = pendingMediaUri,
                                contentDescription = "Selected photo attachment",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Surface(
                                shape = CircleShape,
                                color = ObsidianRail.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(26.dp)
                                    .clickable { onSetPendingMedia(null) }
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Remove attachment",
                                    tint = Color.White,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = ElevatedSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SubtleOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("attach_media_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = "Attach photo",
                                tint = TextSecondary
                            )
                        }

                        val hint = if (mode == WorkspaceMode.SERVER) {
                            "Message #${activeChannel?.name ?: "channel"}"
                        } else {
                            "Message @${activeDm?.otherUser?.username ?: "friend"}"
                        }

                        OutlinedTextField(
                            value = composerText,
                            onValueChange = { composerText = it },
                            placeholder = {
                                Text(
                                    text = hint,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = ElectricCyan
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (composerText.isNotBlank() || pendingMediaUri != null) {
                                        onSendOrSave(composerText)
                                        composerText = ""
                                    }
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("message_composer_input")
                        )

                        IconButton(
                            onClick = { showComposerEmojiPicker = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("composer_emoji_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEmotions,
                                contentDescription = "Insert emoji",
                                tint = TextSecondary
                            )
                        }

                        val canSend = composerText.isNotBlank() || pendingMediaUri != null
                        Surface(
                            shape = CircleShape,
                            color = if (canSend) ConcordBlurple else HighestSurface,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .clickable(enabled = canSend) {
                                    onSendOrSave(composerText)
                                    composerText = ""
                                }
                                .testTag("send_message_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send message",
                                    tint = if (canSend) Color.White else TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Message Action Bottom Sheet
    val target = actionTargetMessage
    if (target != null) {
        val isMine = target.entity.senderId == currentUser?.id
        val canDelete = isMine || (mode == WorkspaceMode.SERVER && myRole.canDeleteAnyMessage)
        ModalBottomSheet(
            onDismissRequest = { actionTargetMessage = null },
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickReactionStrip(
                    onEmojiSelected = { emoji ->
                        onToggleReaction(target.entity.id, emoji)
                        actionTargetMessage = null
                    },
                    onMoreEmojis = {
                        reactionEmojiPickerTarget = target
                        actionTargetMessage = null
                    }
                )

                HorizontalDivider(color = SubtleOutline)

                ActionSheetItem(
                    icon = Icons.AutoMirrored.Rounded.Reply,
                    label = "Reply",
                    onClick = {
                        onSetReplyTarget(target)
                        actionTargetMessage = null
                    }
                )
                if (isMine) {
                    ActionSheetItem(
                        icon = Icons.Rounded.Edit,
                        label = "Edit Message",
                        onClick = {
                            onSetEditingMessage(target)
                            actionTargetMessage = null
                        }
                    )
                }
                if (canDelete) {
                    ActionSheetItem(
                        icon = Icons.Rounded.Delete,
                        label = "Delete Message",
                        tint = DangerRed,
                        onClick = {
                            onDeleteMessage(target.entity.id)
                            actionTargetMessage = null
                        }
                    )
                }
            }
        }
    }

    // Emoji picker for adding a reaction to a message
    val reactTarget = reactionEmojiPickerTarget
    if (reactTarget != null) {
        EmojiPickerSheet(
            title = "React to message",
            onEmojiSelected = { emoji ->
                onToggleReaction(reactTarget.entity.id, emoji)
            },
            onDismiss = { reactionEmojiPickerTarget = null }
        )
    }

    // Emoji picker for inserting into composer text
    if (showComposerEmojiPicker) {
        EmojiPickerSheet(
            title = "Insert Emoji",
            onEmojiSelected = { emoji ->
                composerText += emoji
            },
            onDismiss = { showComposerEmojiPicker = false }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun MessageRowItem(
    msgUi: ChatMessageUi,
    onLongClick: () -> Unit,
    onReactionTap: (String) -> Unit,
    onAddReactionTap: () -> Unit,
    onImageTap: (String) -> Unit,
    onAvatarTap: () -> Unit
) {
    val msg = msgUi.entity
    val topPadding = if (msgUi.isGroupedWithPrevious) 2.dp else 12.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = {},
                onLongClick = onLongClick
            )
            .padding(top = topPadding, bottom = 4.dp, start = 4.dp, end = 4.dp)
            .testTag("message_item_${msg.id}")
    ) {
        if (msg.replyToMessageId != null && msg.replyPreviewAuthor != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 18.dp, bottom = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(10.dp)
                        .border(
                            width = 1.5.dp,
                            color = TextMuted.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(topStart = 6.dp)
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.AlternateEmail,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = msg.replyPreviewAuthor,
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = msg.replyPreviewText ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (msgUi.isGroupedWithPrevious) {
                Box(modifier = Modifier.width(42.dp))
            } else {
                Box(
                    modifier = Modifier
                        .clickable(onClick = onAvatarTap)
                        .padding(top = 2.dp)
                ) {
                    UserAvatarWithStatus(
                        user = msgUi.sender,
                        size = 40.dp,
                        statusCutoutColor = ChatCanvasBg
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (!msgUi.isGroupedWithPrevious) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val nameColor = msgUi.senderRole?.color ?: TextPrimary
                        Text(
                            text = msgUi.sender?.displayName ?: "Member",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = nameColor,
                            modifier = Modifier.clickable(onClick = onAvatarTap)
                        )
                        msgUi.senderRole?.let { role ->
                            RoleBadgePill(role = role)
                        }
                        Text(
                            text = formatMessageTime(msg.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }

                if (msg.content.isNotBlank()) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = msg.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (msg.isEdited) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(edited)",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                if (!msg.mediaUri.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    AsyncImage(
                        model = msg.mediaUri,
                        contentDescription = "Shared image attachment",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 220.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, SubtleOutline, RoundedCornerShape(14.dp))
                            .clickable { onImageTap(msg.mediaUri) }
                            .testTag("message_media_${msg.id}")
                    )
                }

                if (msgUi.reactions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        msgUi.reactions.forEach { reaction ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (reaction.reactedByMe) ConcordBlurple.copy(alpha = 0.24f) else ElevatedSurface,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (reaction.reactedByMe) ConcordBlurple else SubtleOutline
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onReactionTap(reaction.emoji) }
                                    .testTag("reaction_chip_${msg.id}_${reaction.emoji}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(text = reaction.emoji, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${reaction.count}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (reaction.reactedByMe) Color.White else TextSecondary
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SubtleOutline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onAddReactionTap)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mood,
                                contentDescription = "Add reaction",
                                tint = TextMuted,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .size(16.dp)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onLongClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mood,
                    contentDescription = "Message actions",
                    tint = TextMuted.copy(alpha = 0.65f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ActionSheetItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = TextPrimary,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = tint)
    }
}

@Composable
private fun EmptyConversationState(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_chat),
            contentDescription = "Empty chat illustration",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .widthIn(max = 260.dp)
                .height(170.dp)
                .clip(RoundedCornerShape(20.dp))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
    }
}
