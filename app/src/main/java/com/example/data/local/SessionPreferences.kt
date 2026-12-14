package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "concord_session")

class SessionPreferences(private val context: Context) {
    private val keyCurrentUserId = stringPreferencesKey("current_user_id")
    private val keyLastServerId = stringPreferencesKey("last_server_id")
    private val keyLastChannelId = stringPreferencesKey("last_channel_id")

    val currentUserId: Flow<String?> = context.sessionDataStore.data.map { prefs ->
        prefs[keyCurrentUserId]
    }

    val lastServerId: Flow<String?> = context.sessionDataStore.data.map { prefs ->
        prefs[keyLastServerId]
    }

    val lastChannelId: Flow<String?> = context.sessionDataStore.data.map { prefs ->
        prefs[keyLastChannelId]
    }

    suspend fun setCurrentUserId(userId: String?) {
        context.sessionDataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(keyCurrentUserId)
                prefs.remove(keyLastServerId)
                prefs.remove(keyLastChannelId)
            } else {
                prefs[keyCurrentUserId] = userId
            }
        }
    }

    suspend fun setLastSelection(serverId: String?, channelId: String?) {
        context.sessionDataStore.edit { prefs ->
            if (serverId == null) prefs.remove(keyLastServerId) else prefs[keyLastServerId] = serverId
            if (channelId == null) prefs.remove(keyLastChannelId) else prefs[keyLastChannelId] = channelId
        }
    }
}
