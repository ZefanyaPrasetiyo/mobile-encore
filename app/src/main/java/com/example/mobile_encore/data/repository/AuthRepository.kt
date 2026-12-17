package com.example.mobile_encore.data.repository

import android.content.Context
import com.example.mobile_encore.data.model.AuthResponse
import com.example.mobile_encore.data.model.AuthResponseWrapper
import com.example.mobile_encore.data.model.LoginRequest
import com.example.mobile_encore.data.model.RegisterRequest
import com.example.mobile_encore.data.model.UserDto
import com.example.mobile_encore.data.network.TokenManager
import com.example.mobile_encore.data.network.api
import kotlinx.serialization.Serializable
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

        val parsed = json.decodeFromString<AuthResponseWrapper>(response).data

        // Simpan token jika ada
        val accessToken = parsed.accessToken
        val refreshToken = parsed.refreshToken

        android.util.Log.d("AuthRepository", "Login response - accessToken: ${accessToken?.take(20)}..., refreshToken: ${refreshToken?.take(20)}...")

        if (!accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()) {
            tokenManager.saveTokens(accessToken, refreshToken)
            android.util.Log.d("AuthRepository", "Tokens saved successfully")
        } else {
            android.util.Log.w("AuthRepository", "No tokens to save - accessToken null: ${accessToken == null}, refreshToken null: ${refreshToken == null}")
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

    /**
     * Get current user data
     */
    suspend fun getUserData(): UserDto? {
        return try {
            val token = tokenManager.getAccessToken()
            if (token.isNullOrBlank()) {
                return null
            }

            val response = api(
                path = "auth/me",
                method = "GET",
                token = token
            )

            val wrapper = json.decodeFromString<UserDataWrapper>(response)
            wrapper.data
        } catch (e: Exception) {
            android.util.Log.e("AuthRepository", "Failed to get user data", e)
            null
        }
    }
}

@Serializable
private data class UserDataWrapper(
    val data: UserDto
)
