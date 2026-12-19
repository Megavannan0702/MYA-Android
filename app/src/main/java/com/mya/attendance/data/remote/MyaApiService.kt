package com.mya.attendance.data.remote

import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class ApiException(val code: Int, override val message: String) : IOException(message)

class MyaApiService {
    val gson = Gson()
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend inline fun <reified T> get(
        baseUrl: String,
        path: String,
        token: String? = null
    ): T = request(baseUrl, "GET", path, null, token, T::class.java)

    suspend inline fun <reified T> post(
        baseUrl: String,
        path: String,
        body: Any,
        token: String? = null
    ): T = request(baseUrl, "POST", path, body, token, T::class.java)

    suspend inline fun <reified T> put(
        baseUrl: String,
        path: String,
        body: Any,
        token: String? = null
    ): T = request(baseUrl, "PUT", path, body, token, T::class.java)

    suspend inline fun <reified T> delete(
        baseUrl: String,
        path: String,
        token: String? = null
    ): T = request(baseUrl, "DELETE", path, null, token, T::class.java)

    suspend fun <T> request(
        baseUrl: String,
        method: String,
        path: String,
        body: Any?,
        token: String?,
        clazz: Class<T>
    ): T = withContext(Dispatchers.IO) {
        val cleanBase = baseUrl.trim().trimEnd('/')
        if (cleanBase.isEmpty()) {
            throw ApiException(0, "Server URL is empty. Enter your Vercel HTTPS URL or switch to Demo Mode.")
        }
        if (!cleanBase.startsWith("https://") && !cleanBase.startsWith("http://")) {
            throw ApiException(0, "Server URL must start with https:// (or http:// in debug builds).")
        }
        val url = "$cleanBase$path"
        val reqBuilder = Request.Builder().url(url).header("Accept", "application/json")
        if (!token.isNullOrBlank()) {
            reqBuilder.header("Authorization", "Bearer $token")
        }
        val reqBody = body?.let { gson.toJson(it).toRequestBody(jsonMedia) }
        when (method) {
            "GET" -> reqBuilder.get()
            "POST" -> reqBuilder.post(reqBody ?: "{}".toRequestBody(jsonMedia))
            "PUT" -> reqBuilder.put(reqBody ?: "{}".toRequestBody(jsonMedia))
            "DELETE" -> reqBuilder.delete()
        }
        client.newCall(reqBuilder.build()).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val msg = extractError(raw).ifBlank { "Request failed (HTTP ${resp.code})" }
                throw ApiException(resp.code, msg)
            }
            if (raw.isBlank()) {
                return@withContext gson.fromJson("{}", clazz)
            }
            return@withContext gson.fromJson(raw, clazz)
        }
    }

    private fun extractError(raw: String): String {
        return try {
            val obj = JsonParser.parseString(raw).asJsonObject
            obj.get("error")?.asString ?: obj.get("message")?.asString ?: ""
        } catch (_: Exception) {
            ""
        }
    }
}
