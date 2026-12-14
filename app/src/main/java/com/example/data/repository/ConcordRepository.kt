package com.example.data.repository

import com.example.data.local.ConcordDatabase
import com.example.data.local.ConcordDatabaseSeeder
import com.example.data.local.SecurityUtils
import com.example.data.local.SessionPreferences
import com.example.data.local.entity.ChannelEntity
import com.example.data.local.entity.DirectThreadEntity
import com.example.data.local.entity.MessageEntity
import com.example.data.local.entity.MessageReactionEntity
import com.example.data.local.entity.ServerEntity
import com.example.data.local.entity.ServerMemberEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.VoiceParticipantEntity
import com.example.domain.model.ChannelType
import com.example.domain.model.ChannelUi
import com.example.domain.model.ChatMessageUi
import com.example.domain.model.DirectThreadUi
import com.example.domain.model.MemberRole
import com.example.domain.model.MemberUi
import com.example.domain.model.ReactionSummary
import com.example.domain.model.UserStatus
import com.example.domain.model.VoiceParticipantUi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class ConcordRepository(
    private val db: ConcordDatabase,
    private val sessionPrefs: SessionPreferences
) {
    private val userDao = db.userDao()
    private val serverDao = db.serverDao()
    private val voiceDao = db.voiceDao()
    private val messageDao = db.messageDao()
    private val directThreadDao = db.directThreadDao()

    suspend fun ensureSeeded() {
        ConcordDatabaseSeeder.seedIfEmpty(db)
    }

    val currentUserIdFlow: Flow<String?> = sessionPrefs.currentUserId

    val currentUserFlow: Flow<UserEntity?> = sessionPrefs.currentUserId.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) flowOf(null) else userDao.observeUser(uid)
    }

    fun observeAllUsers(): Flow<List<UserEntity>> = userDao.observeAllUsers()

    val lastServerIdFlow: Flow<String?> = sessionPrefs.lastServerId
    val lastChannelIdFlow: Flow<String?> = sessionPrefs.lastChannelId

    suspend fun saveLastSelection(serverId: String?, channelId: String?) {
        sessionPrefs.setLastSelection(serverId, channelId)
    }

    suspend fun signIn(identifier: String, password: String): Result<UserEntity> {
        ensureSeeded()
        val trimmed = identifier.trim()
        if (trimmed.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your username/email and password."))
        }
        val user = userDao.findByIdentifier(trimmed)
            ?: return Result.failure(IllegalArgumentException("No account found for \"$trimmed\"."))
        val hash = SecurityUtils.hashPassword(password)
        if (user.passwordHash != hash) {
            return Result.failure(IllegalArgumentException("Incorrect password. Try again."))
        }
        if (user.status == UserStatus.OFFLINE.name) {
            userDao.updateStatus(user.id, UserStatus.ONLINE.name)
        }
        sessionPrefs.setCurrentUserId(user.id)
        return Result.success(user)
    }

    suspend fun quickSignInAs(userId: String): Result<UserEntity> {
        ensureSeeded()
        val user = userDao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("Account not found."))
        if (user.status == UserStatus.OFFLINE.name) {
            userDao.updateStatus(user.id, UserStatus.ONLINE.name)
        }
        sessionPrefs.setCurrentUserId(user.id)
        return Result.success(user)
    }

    suspend fun register(
        displayName: String,
        username: String,
        email: String,
        password: String,
        avatarColorHex: Long
    ): Result<UserEntity> {
        ensureSeeded()
        val cleanName = displayName.trim()
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_.]"), "")
        val cleanEmail = email.trim().lowercase()

        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Display name must be at least 2 characters."))
        }
        if (cleanUsername.length < 3) {
            return Result.failure(IllegalArgumentException("Username must be at least 3 characters."))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (userDao.findByIdentifier(cleanUsername) != null) {
            return Result.failure(IllegalArgumentException("Username @$cleanUsername is already taken."))
        }
        if (userDao.findByIdentifier(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("An account with that email already exists."))
        }

        val now = System.currentTimeMillis()
        val newUser = UserEntity(
            id = "u_${UUID.randomUUID().toString().take(8)}",
            username = cleanUsername,
            displayName = cleanName,
            email = cleanEmail,
            passwordHash = SecurityUtils.hashPassword(password),
            avatarColorHex = avatarColorHex,
            avatarInitials = SecurityUtils.computeInitials(cleanName),
            status = UserStatus.ONLINE.name,
            customStatus = "Just joined Concord",
            bio = "New community member",
            createdAt = now
        )
        userDao.upsertUser(newUser)
        // Auto-join default starter server so new users immediately see an active community
        serverDao.upsertMembership(
            ServerMemberEntity(
                serverId = "srv_design",
                userId = newUser.id,
                role = MemberRole.MEMBER.name,
                joinedAt = now
            )
        )
        sessionPrefs.setCurrentUserId(newUser.id)
        return Result.success(newUser)
    }

    suspend fun signOut(userId: String) {
        voiceDao.leaveAllVoiceForUser(userId)
        userDao.updateStatus(userId, UserStatus.OFFLINE.name)
        sessionPrefs.setCurrentUserId(null)
    }

    suspend fun updateStatus(userId: String, status: UserStatus) {
        userDao.updateStatus(userId, status.name)
    }

    suspend fun updateProfile(userId: String, displayName: String, bio: String, customStatus: String) {
        val cleanName = displayName.trim().ifBlank { "Member" }
        userDao.updateProfile(userId, cleanName, bio.trim(), customStatus.trim())
    }

    fun observeServersForUser(userId: String): Flow<List<ServerEntity>> =
        serverDao.observeServersForUser(userId)

    suspend fun createServer(
        ownerId: String,
        name: String,
        description: String,
        iconEmoji: String,
        accentColorHex: Long,
        initialTextChannel: String = "general",
        initialVoiceChannel: String = "Lounge"
    ): Result<ServerEntity> {
        val cleanName = name.trim()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Server name must be at least 2 characters."))
        }
        val now = System.currentTimeMillis()
        val serverId = "srv_${UUID.randomUUID().toString().take(8)}"
        val inviteCode = cleanName.replace(Regex("[^A-Za-z0-9]"), "").take(4).uppercase().padEnd(4, 'X') +
            (10..99).random().toString()

        val server = ServerEntity(
            id = serverId,
            name = cleanName,
            description = description.trim().ifBlank { "Welcome to $cleanName!" },
            iconEmoji = iconEmoji.ifBlank { "💬" },
            accentColorHex = accentColorHex,
            inviteCode = inviteCode,
            ownerId = ownerId,
            createdAt = now
        )
        serverDao.upsertServer(server)
        serverDao.upsertMembership(
            ServerMemberEntity(serverId = serverId, userId = ownerId, role = MemberRole.OWNER.name, joinedAt = now)
        )
        val textChName = initialTextChannel.trim().lowercase().replace(" ", "-").ifBlank { "general" }
        val voiceChName = initialVoiceChannel.trim().ifBlank { "Lounge" }
        val textChannel = ChannelEntity(
            id = "ch_${UUID.randomUUID().toString().take(8)}",
            serverId = serverId,
            name = textChName,
            topic = "Main hangout for $cleanName",
            type = ChannelType.TEXT.name,
            position = 0,
            createdAt = now
        )
        val voiceChannel = ChannelEntity(
            id = "ch_${UUID.randomUUID().toString().take(8)}",
            serverId = serverId,
            name = voiceChName,
            topic = "Drop-in voice chat",
            type = ChannelType.VOICE.name,
            position = 0,
            createdAt = now + 1
        )
        serverDao.upsertChannels(listOf(textChannel, voiceChannel))
        messageDao.insertMessage(
            MessageEntity(
                id = "msg_${UUID.randomUUID().toString().take(8)}",
                conversationId = textChannel.id,
                conversationType = "CHANNEL",
                senderId = ownerId,
                content = "Welcome to **$cleanName**! Share invite code `$inviteCode` to bring friends in.",
                mediaUri = null,
                replyToMessageId = null,
                replyPreviewAuthor = null,
                replyPreviewText = null,
                isEdited = false,
                createdAt = now + 2
            )
        )
        return Result.success(server)
    }

    suspend fun joinServerByInvite(userId: String, inviteCode: String): Result<ServerEntity> {
        val code = inviteCode.trim().uppercase()
        if (code.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter an invite code (e.g. DEVLAB, NIGHT8, SYNTH26)."))
        }
        val server = serverDao.findServerByInviteCode(code)
            ?: return Result.failure(IllegalArgumentException("Invalid invite code \"$code\"."))
        serverDao.upsertMembership(
            ServerMemberEntity(
                serverId = server.id,
                userId = userId,
                role = MemberRole.MEMBER.name,
                joinedAt = System.currentTimeMillis()
            )
        )
        return Result.success(server)
    }

    suspend fun createChannel(
        serverId: String,
        name: String,
        topic: String,
        type: ChannelType
    ): Result<ChannelEntity> {
        val formatted = if (type == ChannelType.TEXT) {
            name.trim().lowercase().replace(Regex("\\s+"), "-").replace(Regex("[^a-z0-9\\-_]"), "")
        } else {
            name.trim()
        }
        if (formatted.length < 2) {
            return Result.failure(IllegalArgumentException("Channel name must be at least 2 characters."))
        }
        val channel = ChannelEntity(
            id = "ch_${UUID.randomUUID().toString().take(8)}",
            serverId = serverId,
            name = formatted,
            topic = topic.trim().ifBlank {
                if (type == ChannelType.TEXT) "Conversation in #$formatted" else "Voice room"
            },
            type = type.name,
            position = 10,
            createdAt = System.currentTimeMillis()
        )
        serverDao.upsertChannel(channel)
        return Result.success(channel)
    }

    suspend fun deleteChannel(channelId: String) {
        serverDao.deleteChannel(channelId)
    }

    fun observeChannelsWithVoice(serverId: String): Flow<List<ChannelUi>> {
        return combine(
            serverDao.observeChannels(serverId),
            voiceDao.observeVoiceParticipantsForServer(serverId),
            userDao.observeAllUsers()
        ) { channels, participants, users ->
            val userMap = users.associateBy { it.id }
            channels.map { ch ->
                val type = ChannelType.fromRaw(ch.type)
                val voiceUsers = if (type == ChannelType.VOICE) {
                    participants.filter { it.channelId == ch.id }.map { vp ->
                        VoiceParticipantUi(state = vp, user = userMap[vp.userId])
                    }
                } else emptyList()
                ChannelUi(entity = ch, type = type, voiceParticipants = voiceUsers)
            }
        }
    }

    fun observeServerMembers(serverId: String): Flow<List<MemberUi>> {
        return combine(
            serverDao.observeMemberships(serverId),
            userDao.observeAllUsers()
        ) { memberships, users ->
            val userMap = users.associateBy { it.id }
            memberships.mapNotNull { member ->
                val user = userMap[member.userId] ?: return@mapNotNull null
                MemberUi(
                    user = user,
                    role = MemberRole.fromRaw(member.role),
                    status = UserStatus.fromRaw(user.status)
                )
            }.sortedWith(
                compareByDescending<MemberUi> { it.role.rank }
                    .thenBy { if (it.status == UserStatus.OFFLINE) 1 else 0 }
                    .thenBy { it.user.displayName.lowercase() }
            )
        }
    }

    suspend fun updateMemberRole(serverId: String, targetUserId: String, role: MemberRole) {
        serverDao.updateMemberRole(serverId, targetUserId, role.name)
    }

    fun observeDirectThreads(userId: String): Flow<List<DirectThreadUi>> {
        return combine(
            directThreadDao.observeThreadsForUser(userId),
            userDao.observeAllUsers()
        ) { threads, users ->
            val userMap = users.associateBy { it.id }
            threads.mapNotNull { thread ->
                val otherId = if (thread.participantOneId == userId) thread.participantTwoId else thread.participantOneId
                val otherUser = userMap[otherId] ?: return@mapNotNull null
                DirectThreadUi(thread = thread, otherUser = otherUser)
            }
        }
    }

    suspend fun openOrCreateDirectThread(currentUserId: String, otherUserId: String): DirectThreadEntity {
        val existing = directThreadDao.findThreadBetween(currentUserId, otherUserId)
        if (existing != null) return existing
        val sortedIds = listOf(currentUserId, otherUserId).sorted()
        val thread = DirectThreadEntity(
            id = "dm_${sortedIds[0]}_${sortedIds[1]}",
            participantOneId = sortedIds[0],
            participantTwoId = sortedIds[1],
            lastMessagePreview = "Say hello!",
            updatedAt = System.currentTimeMillis()
        )
        directThreadDao.upsertThread(thread)
        return thread
    }

    fun observeMessages(
        conversationId: String,
        currentUserId: String,
        serverId: String?
    ): Flow<List<ChatMessageUi>> {
        val membershipsFlow = if (serverId != null) {
            serverDao.observeMemberships(serverId)
        } else {
            flowOf(emptyList())
        }
        return combine(
            messageDao.observeMessages(conversationId),
            messageDao.observeReactionsForConversation(conversationId),
            userDao.observeAllUsers(),
            membershipsFlow
        ) { messages, reactions, users, memberships ->
            val userMap = users.associateBy { it.id }
            val roleMap = memberships.associate { it.userId to MemberRole.fromRaw(it.role) }
            val reactionsByMessage = reactions.groupBy { it.messageId }

            messages.mapIndexed { index, msg ->
                val prev = messages.getOrNull(index - 1)
                val grouped = prev != null &&
                    prev.senderId == msg.senderId &&
                    msg.replyToMessageId == null &&
                    (msg.createdAt - prev.createdAt) < 5 * 60_000L

                val msgReactions = (reactionsByMessage[msg.id] ?: emptyList())
                    .groupBy { it.emoji }
                    .map { (emoji, list) ->
                        ReactionSummary(
                            emoji = emoji,
                            count = list.size,
                            reactedByMe = list.any { it.userId == currentUserId }
                        )
                    }

                ChatMessageUi(
                    entity = msg,
                    sender = userMap[msg.senderId],
                    senderRole = roleMap[msg.senderId],
                    reactions = msgReactions,
                    isGroupedWithPrevious = grouped
                )
            }
        }
    }

    suspend fun sendMessage(
        conversationId: String,
        conversationType: String,
        senderId: String,
        content: String,
        mediaUri: String? = null,
        replyTo: ChatMessageUi? = null
    ) {
        val cleanText = content.trim()
        if (cleanText.isEmpty() && mediaUri == null) return
        val now = System.currentTimeMillis()
        val message = MessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            conversationId = conversationId,
            conversationType = conversationType,
            senderId = senderId,
            content = cleanText,
            mediaUri = mediaUri,
            replyToMessageId = replyTo?.entity?.id,
            replyPreviewAuthor = replyTo?.sender?.displayName,
            replyPreviewText = replyTo?.entity?.content?.take(60)?.ifBlank { "Image attachment" },
            isEdited = false,
            createdAt = now
        )
        messageDao.insertMessage(message)
        if (conversationType == "DM") {
            val preview = cleanText.ifBlank { "Sent an image" }.take(60)
            directThreadDao.updateThreadPreview(conversationId, preview, now)
        }
    }

    suspend fun editMessage(messageId: String, newContent: String) {
        val clean = newContent.trim()
        if (clean.isNotEmpty()) {
            messageDao.editMessage(messageId, clean)
        }
    }

    suspend fun deleteMessage(messageId: String) {
        messageDao.deleteMessage(messageId)
    }

    suspend fun toggleReaction(messageId: String, userId: String, emoji: String) {
        if (messageDao.hasReaction(messageId, userId, emoji) > 0) {
            messageDao.removeReaction(messageId, userId, emoji)
        } else {
            messageDao.addReaction(
                MessageReactionEntity(
                    messageId = messageId,
                    userId = userId,
                    emoji = emoji,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun observeActiveVoice(userId: String): Flow<VoiceParticipantEntity?> =
        voiceDao.observeActiveVoiceForUser(userId)

    suspend fun joinVoiceChannel(channelId: String, serverId: String, userId: String) {
        voiceDao.leaveAllVoiceForUser(userId)
        voiceDao.joinVoice(
            VoiceParticipantEntity(
                channelId = channelId,
                serverId = serverId,
                userId = userId,
                isMuted = false,
                isDeafened = false,
                isSpeaking = false,
                joinedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun leaveVoiceChannel(userId: String) {
        voiceDao.leaveAllVoiceForUser(userId)
    }

    suspend fun setVoiceMuted(userId: String, muted: Boolean) {
        voiceDao.setMuted(userId, muted)
    }

    suspend fun setVoiceDeafened(userId: String, deafened: Boolean) {
        voiceDao.setDeafened(userId, deafened)
    }

    suspend fun setVoiceSpeaking(userId: String, speaking: Boolean) {
        voiceDao.setSpeaking(userId, speaking)
    }
}
