package com.example.mobile_encore.data.repository

import com.example.mobile_encore.data.model.AuthResponse
import com.example.mobile_encore.data.model.LoginRequest
import com.example.mobile_encore.data.model.OAuthRegisterRequest
import com.example.mobile_encore.data.model.RegisterRequest
import com.example.mobile_encore.data.network.api
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AuthRepository(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }
) {
    suspend fun register(
        full_name: String,
        email: String,
        password: String
    ): Result<AuthResponse> = runCatching {
        val payload = json.encodeToString(
            RegisterRequest(
                fullName = full_name.trim(),
                email = email.trim(),
                password = password
            )
        )
        val raw = api(
            path = "auth/register",
            method = "POST",
            bodyJson = payload
        )
        json.decodeFromString<AuthResponse>(raw)
    }

    suspend fun registerWithOAuth(
        provider: String,
        idToken: String
    ): Result<AuthResponse> = runCatching {
        val payload = json.encodeToString(
            OAuthRegisterRequest(
                provider = provider,
                idToken = idToken
            )
        )
        val raw = api(
            path = "auth/oauth/register",
            method = "POST",
            bodyJson = payload
        )
        json.decodeFromString<AuthResponse>(raw)
    }

    suspend fun loginRepository(
        email: String,
        password: String
    ): Result<AuthResponse> = runCatching {
        val payload = json.encodeToString(
            LoginRequest(
                email = email,
                password = password
            )
        )
        val raw = api(
            path = "/auth/login",
            method = "POST",
            bodyJson = payload
        )
        json.decodeFromString<AuthResponse>(raw)
    }

}