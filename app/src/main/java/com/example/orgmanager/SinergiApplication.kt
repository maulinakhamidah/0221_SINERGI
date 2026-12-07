package com.example.orgmanager

import android.app.Application
import com.example.orgmanager.data.remote.SessionManager
import com.example.orgmanager.data.remote.SinergiApiService
import com.example.orgmanager.data.repository.SinergiRepository
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        val path = req.url.encodedPath
        val isPublic = path.endsWith("/auth/login") || path.endsWith("/auth/register")
        val token = sessionManager.getToken()

        val builder = req.newBuilder().header("Accept", "application/json")
        if (!isPublic && !token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }
        return chain.proceed(builder.build())
    }
}

class DynamicBaseUrlInterceptor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val target = sessionManager.getBaseUrl().toHttpUrlOrNull()
        if (target != null) {
            val newUrl = original.url.newBuilder()
                .scheme(target.scheme)
                .host(target.host)
                .port(target.port)
                .build()
            return chain.proceed(original.newBuilder().url(newUrl).build())
        }
        return chain.proceed(original)
    }
}

class SinergiContainer(context: Application) {
    val sessionManager: SessionManager by lazy { SessionManager(context) }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(DynamicBaseUrlInterceptor(sessionManager))
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(sessionManager.defaultBaseUrl())
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    val apiService: SinergiApiService by lazy {
        retrofit.create(SinergiApiService::class.java)
    }

    val repository: SinergiRepository by lazy {
        SinergiRepository(apiService, sessionManager)
    }
}

class SinergiApplication : Application() {
    lateinit var container: SinergiContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = SinergiContainer(this)
        container.sessionManager.getSavedUser()?.let { saved ->
            com.example.orgmanager.data.model.OrgDataRepository.currentUser = saved
        }
    }
}
