package com.example.mobile_encore.data.network

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * TokenManager untuk menyimpan dan mengambil access token & refresh token
 * Menggunakan DataStore (async, secure)
 *
 * Cara pakai:
 * val tokenManager = TokenManager(context)
 * tokenManager.saveTokens(accessToken, refreshToken)
 * val token = tokenManager.getAccessToken()
 */

// Extension untuk DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "encore_token_store")

class TokenManager(private val context: Context) {
    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
    }

    // Ambil access token
    suspend fun getAccessToken(): String? {
        val token = context.dataStore.data.map { preferences ->
            preferences[ACCESS_TOKEN_KEY]
        }.first()
        android.util.Log.d("TokenManager", "getAccessToken: ${token?.take(20)}...")
        return token
    }

    // Ambil refresh token
    suspend fun getRefreshToken(): String? {
        return context.dataStore.data.map { preferences ->
            preferences[REFRESH_TOKEN_KEY]
        }.first()
    }

    // Simpan kedua token
    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            preferences[REFRESH_TOKEN_KEY] = refreshToken
        }
    }

    // Hanya update access token (setelah refresh)
    suspend fun saveAccessToken(accessToken: String) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
        }
    }

    // Hapus semua token (logout)
    suspend fun clearTokens() {
        context.dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }

    // Cek apakah user sudah login
    suspend fun isLoggedIn(): Boolean {
        val access = getAccessToken()
        return !access.isNullOrBlank()
    }
}
