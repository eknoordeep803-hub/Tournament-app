package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "booyah_arena_session")

class SessionPreferences(private val context: Context) {

    private val activePlayerIdKey = longPreferencesKey("active_player_id")

    val activePlayerIdFlow: Flow<Long?> = context.sessionDataStore.data.map { prefs ->
        prefs[activePlayerIdKey]?.takeIf { it > 0L }
    }

    suspend fun setActivePlayerId(playerId: Long) {
        context.sessionDataStore.edit { prefs ->
            prefs[activePlayerIdKey] = playerId
        }
    }

    suspend fun clearActivePlayer() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(activePlayerIdKey)
        }
    }
}
