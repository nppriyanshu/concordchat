package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.DirectThreadDao
import com.example.data.local.dao.MessageDao
import com.example.data.local.dao.ServerDao
import com.example.data.local.dao.UserDao
import com.example.data.local.dao.VoiceDao
import com.example.data.local.entity.ChannelEntity
import com.example.data.local.entity.DirectThreadEntity
import com.example.data.local.entity.MessageEntity
import com.example.data.local.entity.MessageReactionEntity
import com.example.data.local.entity.ServerEntity
import com.example.data.local.entity.ServerMemberEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.VoiceParticipantEntity

@Database(
    entities = [
        UserEntity::class,
        ServerEntity::class,
        ServerMemberEntity::class,
        ChannelEntity::class,
        VoiceParticipantEntity::class,
        DirectThreadEntity::class,
        MessageEntity::class,
        MessageReactionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ConcordDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun serverDao(): ServerDao
    abstract fun voiceDao(): VoiceDao
    abstract fun messageDao(): MessageDao
    abstract fun directThreadDao(): DirectThreadDao

    companion object {
        @Volatile
        private var INSTANCE: ConcordDatabase? = null

        fun getInstance(context: Context): ConcordDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ConcordDatabase::class.java,
                    "concord_workspace.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
