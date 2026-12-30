package com.example.orgmanager.apiservice

import com.example.orgmanager.repositori.SessionManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        val isAuthRoute = path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        val token = sessionManager.getToken()

        val requestBuilder = original.newBuilder().header("Accept", "application/json")
        if (!isAuthRoute && !token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())
        if (!isAuthRoute && response.code == 401) {
            val refreshToken = sessionManager.getRefreshToken()
            if (!refreshToken.isNullOrBlank()) {
                val newToken = tryRefreshAccessToken(refreshToken)
                if (!newToken.isNullOrBlank()) {
                    response.close()
                    val retried = original.newBuilder()
                        .header("Accept", "application/json")
                        .header("Authorization", "Bearer $newToken")
                        .build()
                    return chain.proceed(retried)
                } else {
                    sessionManager.clearSession()
                }
            } else {
                sessionManager.clearSession()
            }
        }
        return response
    }

    private fun tryRefreshAccessToken(refreshToken: String): String? {
        return try {
            val baseUrl = sessionManager.getBaseUrl().trimEnd('/')
            val refreshUrl = "$baseUrl/auth/refresh"
            val payload = JSONObject().put("refreshToken", refreshToken).toString()
            val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())

            val client = OkHttpClient.Builder().build()
            val req = Request.Builder()
                .url(refreshUrl)
                .post(body)
                .header("Accept", "application/json")
                .build()

            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return null
                val raw = res.body?.string() ?: return null
                val json = JSONObject(raw)
                val newToken = json.optString("token", "")
                val newRefresh = json.optString("refreshToken", refreshToken)
                if (newToken.isNotBlank()) {
                    sessionManager.updateTokens(newToken, newRefresh)
                    newToken
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}

class DynamicBaseUrlInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val configuredBase = sessionManager.getBaseUrl().toHttpUrlOrNull()
        if (configuredBase != null) {
            val newUrl = original.url.newBuilder()
                .scheme(configuredBase.scheme)
                .host(configuredBase.host)
                .port(configuredBase.port)
                .build()
            return chain.proceed(original.newBuilder().url(newUrl).build())
        }
        return chain.proceed(original)
    }
}
