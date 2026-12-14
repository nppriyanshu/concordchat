package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.ChannelEntity
import com.example.data.local.entity.DirectThreadEntity
import com.example.data.local.entity.MessageEntity
import com.example.data.local.entity.MessageReactionEntity
import com.example.data.local.entity.ServerEntity
import com.example.data.local.entity.ServerMemberEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.VoiceParticipantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY displayName ASC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:identifier) OR LOWER(username) = LOWER(:identifier) LIMIT 1")
    suspend fun findByIdentifier(identifier: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsers(users: List<UserEntity>)

    @Query("UPDATE users SET status = :status WHERE id = :userId")
    suspend fun updateStatus(userId: String, status: String)

    @Query("UPDATE users SET customStatus = :customStatus WHERE id = :userId")
    suspend fun updateCustomStatus(userId: String, customStatus: String)

    @Query("UPDATE users SET displayName = :displayName, bio = :bio, customStatus = :customStatus WHERE id = :userId")
    suspend fun updateProfile(userId: String, displayName: String, bio: String, customStatus: String)
}

@Dao
interface ServerDao {
    @Query(
        """
        SELECT s.* FROM servers s
        INNER JOIN server_members sm ON s.id = sm.serverId
        WHERE sm.userId = :userId
        ORDER BY s.createdAt ASC
        """
    )
    fun observeServersForUser(userId: String): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE UPPER(inviteCode) = UPPER(:inviteCode) LIMIT 1")
    suspend fun findServerByInviteCode(inviteCode: String): ServerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertServer(server: ServerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertServers(servers: List<ServerEntity>)

    @Query("SELECT * FROM server_members WHERE serverId = :serverId")
    fun observeMemberships(serverId: String): Flow<List<ServerMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMembership(member: ServerMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemberships(members: List<ServerMemberEntity>)

    @Query("UPDATE server_members SET role = :role WHERE serverId = :serverId AND userId = :userId")
    suspend fun updateMemberRole(serverId: String, userId: String, role: String)

    @Query("DELETE FROM server_members WHERE serverId = :serverId AND userId = :userId")
    suspend fun removeMember(serverId: String, userId: String)

    @Query("SELECT * FROM channels WHERE serverId = :serverId ORDER BY type ASC, position ASC, createdAt ASC")
    fun observeChannels(serverId: String): Flow<List<ChannelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChannel(channel: ChannelEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChannels(channels: List<ChannelEntity>)

    @Query("DELETE FROM channels WHERE id = :channelId")
    suspend fun deleteChannel(channelId: String)
}

@Dao
interface VoiceDao {
    @Query("SELECT * FROM voice_participants WHERE serverId = :serverId")
    fun observeVoiceParticipantsForServer(serverId: String): Flow<List<VoiceParticipantEntity>>

    @Query("SELECT * FROM voice_participants WHERE userId = :userId LIMIT 1")
    fun observeActiveVoiceForUser(userId: String): Flow<VoiceParticipantEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun joinVoice(participant: VoiceParticipantEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipants(participants: List<VoiceParticipantEntity>)

    @Query("DELETE FROM voice_participants WHERE userId = :userId")
    suspend fun leaveAllVoiceForUser(userId: String)

    @Query("UPDATE voice_participants SET isMuted = :muted, isSpeaking = CASE WHEN :muted THEN 0 ELSE isSpeaking END WHERE userId = :userId")
    suspend fun setMuted(userId: String, muted: Boolean)

    @Query("UPDATE voice_participants SET isDeafened = :deafened, isMuted = CASE WHEN :deafened THEN 1 ELSE isMuted END, isSpeaking = 0 WHERE userId = :userId")
    suspend fun setDeafened(userId: String, deafened: Boolean)

    @Query("UPDATE voice_participants SET isSpeaking = :speaking WHERE userId = :userId")
    suspend fun setSpeaking(userId: String, speaking: Boolean)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    fun observeMessages(conversationId: String): Flow<List<MessageEntity>>

    @Query(
        """
        SELECT r.* FROM message_reactions r
        INNER JOIN messages m ON r.messageId = m.id
        WHERE m.conversationId = :conversationId
        """
    )
    fun observeReactionsForConversation(conversationId: String): Flow<List<MessageReactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Query("UPDATE messages SET content = :content, isEdited = 1 WHERE id = :messageId")
    suspend fun editMessage(messageId: String, content: String)

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessage(messageId: String)

    @Query("SELECT COUNT(*) FROM message_reactions WHERE messageId = :messageId AND userId = :userId AND emoji = :emoji")
    suspend fun hasReaction(messageId: String, userId: String, emoji: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addReaction(reaction: MessageReactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addReactions(reactions: List<MessageReactionEntity>)

    @Query("DELETE FROM message_reactions WHERE messageId = :messageId AND userId = :userId AND emoji = :emoji")
    suspend fun removeReaction(messageId: String, userId: String, emoji: String)
}

@Dao
interface DirectThreadDao {
    @Query(
        """
        SELECT * FROM direct_threads
        WHERE participantOneId = :userId OR participantTwoId = :userId
        ORDER BY updatedAt DESC
        """
    )
    fun observeThreadsForUser(userId: String): Flow<List<DirectThreadEntity>>

    @Query(
        """
        SELECT * FROM direct_threads
        WHERE (participantOneId = :userA AND participantTwoId = :userB)
           OR (participantOneId = :userB AND participantTwoId = :userA)
        LIMIT 1
        """
    )
    suspend fun findThreadBetween(userA: String, userB: String): DirectThreadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThread(thread: DirectThreadEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThreads(threads: List<DirectThreadEntity>)

    @Query("UPDATE direct_threads SET lastMessagePreview = :preview, updatedAt = :updatedAt WHERE id = :threadId")
    suspend fun updateThreadPreview(threadId: String, preview: String, updatedAt: Long)
}
