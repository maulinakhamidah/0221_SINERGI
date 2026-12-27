package com.example.orgmanager.repositori

import android.app.Application
import com.example.orgmanager.apiservice.AuthInterceptor
import com.example.orgmanager.apiservice.DynamicBaseUrlInterceptor
import com.example.orgmanager.apiservice.SinergiApiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {  
    val sessionManager: SessionManager
    val apiService: SinergiApiService
    val repository: SinergiRepository
}

class ContainerDataApp(context: Application) : ContainerApp {
    override val sessionManager: SessionManager by lazy { SessionManager(context) }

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

    override val apiService: SinergiApiService by lazy {
        retrofit.create(SinergiApiService::class.java)
    }

    override val repository: SinergiRepository by lazy {
        SinergiRepository(apiService, sessionManager)
    }
}
