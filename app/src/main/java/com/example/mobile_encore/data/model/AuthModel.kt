package com.example.mobile_encore.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    @SerialName("full_name") val fullName: String,
    val email: String,
    val password: String
)

@Serializable
data class OAuthRegisterRequest(
    val provider: String,
    @SerialName("id_token") val idToken: String
)

@Serializable
data class UserDto(
    val id: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    val email: String? = null,
    val role: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class AuthResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null,
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("token_type") val tokenType: String? = null,
    @SerialName("expires_in") val expiresIn: Long? = null
)

@Serializable
data class AuthResponseWrapper(
    val data: AuthResponse,
    val message: String? = null
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)