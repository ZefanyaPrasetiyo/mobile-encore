package com.example.mobile_encore.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import com.example.mobile_encore.BuildConfig
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

// HTTP client dengan timeout
private val httpClient = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .build()

private val jsontype = "application/json; charset=utf-8".toMediaType()

/**
 * Fungsi untuk memanggil API backend
 *
 * @param path URL path tanpa base URL (contoh: "events" atau "orders")
 * @param method HTTP method: GET, POST, PATCH, DELETE
 * @param bodyJson JSON string untuk body (hanya untuk POST/PATCH)
 * @param token Bearer token untuk authentication (opsional)
 * @return JSON response string
 */
suspend fun api(
    path: String,
    method: String = "GET",
    bodyJson: String? = null,
    token: String? = null
): String = withContext(Dispatchers.IO) {
    // Gabungkan base URL dengan path
    val base = BuildConfig.API_BASE_URL.trimEnd('/')
    val cleanPath = path.trimStart('/')
    val fullUrl = "$base/$cleanPath"

    android.util.Log.d("Api", "Request: $method $fullUrl")

    // Body hanya untuk POST, PATCH, PUT
    val requestBody = when (method.uppercase()) {
        "GET", "DELETE" -> null
        else -> (bodyJson ?: "{}").toRequestBody(jsontype)
    }

    // Build request
    val requestBuilder = Request.Builder()
        .url(fullUrl)
        .method(method.uppercase(), requestBody)

    // Tambahkan token jika ada
    if (!token.isNullOrBlank()) {
        requestBuilder.addHeader("Authorization", "Bearer $token")
    }

    // Eksekusi request
    httpClient.newCall(requestBuilder.build()).execute().use { response ->
        val rawBody = response.body?.string().orEmpty()

        android.util.Log.d("Api", "Response: ${response.code} $fullUrl, body: $rawBody")

        // Jika gagal, throw exception dengan detail
        if (!response.isSuccessful) {
            val errorMsg = when (response.code) {
                400 -> "Request tidak valid"
                401 -> "Token tidak valid atau sudah expired"
                403 -> "Akses ditolak"
                404 -> "Data tidak ditemukan"
                500 -> "Server error"
                else -> "Error ${response.code}"
            }
            android.util.Log.e("Api", "Error: $errorMsg, body: $rawBody")
            throw Exception("$errorMsg: $rawBody")
        }

        rawBody
    }
}