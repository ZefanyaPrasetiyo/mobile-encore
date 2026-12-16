package com.example.mobile_encore.data.repository

import android.content.Context
import com.example.mobile_encore.data.model.AuthResponse
import com.example.mobile_encore.data.model.LoginRequest
import com.example.mobile_encore.data.model.RegisterRequest
import com.example.mobile_encore.data.network.TokenManager
import com.example.mobile_encore.data.network.api
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

/**
 * AuthRepository untuk handle login, register, logout
 */
class AuthRepository(context: Context) {
    private val tokenManager = TokenManager(context)

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    /**
     * Register user baru
     */
    suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): Result<String> = runCatching {
        val request = RegisterRequest(
            fullName = fullName,
            email = email,
            password = password
        )

        val bodyJson = json.encodeToString(request)

        val response = api(
            path = "auth/register",
            method = "POST",
            bodyJson = bodyJson
        )

        val parsed = json.decodeFromString<AuthResponse>(response)
        parsed.message ?: "Registrasi berhasil"
    }

    /**
     * Login dengan email dan password
     */
    suspend fun login(
        email: String,
        password: String
    ): Result<AuthResponse> = runCatching {
        val request = LoginRequest(
            email = email,
            password = password
        )

        val bodyJson = json.encodeToString(request)

        val response = api(
            path = "auth/login",
            method = "POST",
            bodyJson = bodyJson
        )

        val parsed = json.decodeFromString<AuthResponse>(response)

        // Simpan token jika ada
        val accessToken = parsed.accessToken
        val refreshToken = parsed.refreshToken

        if (!accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()) {
            tokenManager.saveTokens(accessToken, refreshToken)
        }

        parsed
    }

    /**
     * Logout - hapus token
     */
    suspend fun logout(): Result<Unit> = runCatching {
        val token = tokenManager.getAccessToken()

        // Call backend logout endpoint (opsional)
        if (!token.isNullOrBlank()) {
            try {
                api(
                    path = "auth/logout",
                    method = "POST",
                    token = token
                )
            } catch (e: Exception) {
                // Ignore error, tetap hapus token local
            }
        }

        // Hapus token dari storage
        tokenManager.clearTokens()
    }

    /**
     * Cek apakah user sudah login
     */
    suspend fun isLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }

    /**
     * Get current access token
     */
    suspend fun getAccessToken(): String? {
        return tokenManager.getAccessToken()
    }
}
