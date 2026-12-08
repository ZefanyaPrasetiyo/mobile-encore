package com.example.mobile_encore.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Dispatcher
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import com.example.mobile_encore.BuildConfig
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

private val httpClient = OkHttpClient()
private val jsontype = "application/json; charset=utf-8".toMediaType()

suspend fun api(
    path: String,
    method: String = "Get",
    bodyJson: String? = null,
    token: String? = null
): String = withContext(Dispatchers.IO) {
    val base = BuildConfig.API_BASE_URL.trimEnd('/')
    val cleanPath = path.trimStart('/')
    val fullUrl = "$base/$cleanPath"

    val requestBody = when (method.uppercase()) {
        "GET", "DELETE" -> null
        else -> (bodyJson ?: "{}").toRequestBody(jsontype)
    }

    val requestBuilder = Request.Builder()
        .url(fullUrl)
        .method(method.uppercase(), requestBody)

    if (!token.isNullOrBlank())  {
        requestBuilder.addHeader("Authorization", "Bearer $token")
    }

    httpClient.newCall(requestBuilder.build()).execute().use { response ->
        val rawBody = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
            throw Exception("Error ${response.code}: $rawBody")
            }
        rawBody
        }
    }