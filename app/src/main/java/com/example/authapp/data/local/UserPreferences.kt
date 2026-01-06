package com.example.authapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Membuat extension property untuk context
private val Context.dataStore by preferencesDataStore("auth_prefs")


class UserPreferences(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
    }

    // Ambil Token
    val accessToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ACCESS_TOKEN_KEY]
    }

    // Simpan Token
    suspend fun saveAuthToken(token: String, name: String) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = token
            preferences[USER_NAME_KEY] = name
        }
    }

    // Hapus Token (Logout)
    suspend fun clearAuthToken() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

}