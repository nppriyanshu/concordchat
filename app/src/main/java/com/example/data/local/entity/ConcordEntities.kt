package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true), Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val email: String,
    val passwordHash: String,
    val avatarColorHex: Long,
    val avatarInitials: String,
    val status: String,
    val customStatus: String,
    val bio: String,
    val createdAt: Long
)

@Entity(tableName = "servers")
data class ServerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val iconEmoji: String,
    val accentColorHex: Long,
    val inviteCode: String,
    val ownerId: String,
    val createdAt: Long
)

@Entity(
    tableName = "server_members",
    primaryKeys = ["serverId", "userId"]
)
data class ServerMemberEntity(
    val serverId: String,
    val userId: String,
    val role: String,
    val joinedAt: Long
)

@Entity(
    tableName = "channels",
    indices = [Index(value = ["serverId"])]
)
data class ChannelEntity(
    @PrimaryKey val id: String,
    val serverId: String,
    val name: String,
    val topic: String,
    val type: String,
    val position: Int,
    val createdAt: Long
)

@Entity(
    tableName = "voice_participants",
    primaryKeys = ["channelId", "userId"]
)
data class VoiceParticipantEntity(
    val channelId: String,
    val serverId: String,
    val userId: String,
    val isMuted: Boolean,
    val isDeafened: Boolean,
    val isSpeaking: Boolean,
    val joinedAt: Long
)

@Entity(tableName = "direct_threads")
data class DirectThreadEntity(
    @PrimaryKey val id: String,
    val participantOneId: String,
    val participantTwoId: String,
    val lastMessagePreview: String,
    val updatedAt: Long
)

@Entity(
    tableName = "messages",
    indices = [Index(value = ["conversationId", "createdAt"])]
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val conversationType: String,
    val senderId: String,
    val content: String,
    val mediaUri: String?,
    val replyToMessageId: String?,
    val replyPreviewAuthor: String?,
    val replyPreviewText: String?,
    val isEdited: Boolean,
    val createdAt: Long
)

@Entity(
    tableName = "message_reactions",
    primaryKeys = ["messageId", "userId", "emoji"]
)
data class MessageReactionEntity(
    val messageId: String,
    val userId: String,
    val emoji: String,
    val createdAt: Long
)
