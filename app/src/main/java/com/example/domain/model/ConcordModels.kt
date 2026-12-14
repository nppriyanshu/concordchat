package com.example.domain.model

import androidx.compose.ui.graphics.Color
import com.example.data.local.entity.ChannelEntity
import com.example.data.local.entity.DirectThreadEntity
import com.example.data.local.entity.MessageEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.VoiceParticipantEntity
import com.example.ui.theme.RoleAdmin
import com.example.ui.theme.RoleMember
import com.example.ui.theme.RoleModerator
import com.example.ui.theme.RoleOwner
import com.example.ui.theme.RoleVip
import com.example.ui.theme.StatusDnd
import com.example.ui.theme.StatusIdle
import com.example.ui.theme.StatusOffline
import com.example.ui.theme.StatusOnline

enum class UserStatus(val label: String, val color: Color) {
    ONLINE("Online", StatusOnline),
    IDLE("Idle", StatusIdle),
    DND("Do Not Disturb", StatusDnd),
    OFFLINE("Offline", StatusOffline);

    companion object {
        fun fromRaw(raw: String): UserStatus =
            entries.firstOrNull { it.name == raw.uppercase() } ?: OFFLINE
    }
}

enum class MemberRole(
    val label: String,
    val rank: Int,
    val color: Color,
    val canManageChannels: Boolean,
    val canManageRoles: Boolean,
    val canDeleteAnyMessage: Boolean
) {
    OWNER("Owner", 5, RoleOwner, true, true, true),
    ADMIN("Admin", 4, RoleAdmin, true, true, true),
    MODERATOR("Moderator", 3, RoleModerator, true, false, true),
    VIP("VIP", 2, RoleVip, false, false, false),
    MEMBER("Member", 1, RoleMember, false, false, false);

    companion object {
        fun fromRaw(raw: String): MemberRole =
            entries.firstOrNull { it.name == raw.uppercase() } ?: MEMBER
    }
}

enum class ChannelType {
    TEXT,
    VOICE;

    companion object {
        fun fromRaw(raw: String): ChannelType =
            entries.firstOrNull { it.name == raw.uppercase() } ?: TEXT
    }
}

data class ReactionSummary(
    val emoji: String,
    val count: Int,
    val reactedByMe: Boolean
)

data class ChatMessageUi(
    val entity: MessageEntity,
    val sender: UserEntity?,
    val senderRole: MemberRole?,
    val reactions: List<ReactionSummary>,
    val isGroupedWithPrevious: Boolean
)

data class MemberUi(
    val user: UserEntity,
    val role: MemberRole,
    val status: UserStatus
)

data class VoiceParticipantUi(
    val state: VoiceParticipantEntity,
    val user: UserEntity?
)

data class ChannelUi(
    val entity: ChannelEntity,
    val type: ChannelType,
    val voiceParticipants: List<VoiceParticipantUi> = emptyList()
)

data class DirectThreadUi(
    val thread: DirectThreadEntity,
    val otherUser: UserEntity
)
