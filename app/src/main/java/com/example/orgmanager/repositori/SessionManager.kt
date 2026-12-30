package com.example.orgmanager.repositori

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.example.orgmanager.modeldata.OrgDataRepository
import com.example.orgmanager.modeldata.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SessionState(
    val isLoggedIn: Boolean = false,
    val user: User? = null
)

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _session = MutableStateFlow(
        SessionState(
            isLoggedIn = !prefs.getString(KEY_TOKEN, null).isNullOrBlank(),
            user = getSavedUser()
        )
    )
    val session: StateFlow<SessionState> = _session.asStateFlow()

    fun saveSession(token: String, refreshToken: String, user: User) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.name)
            .putString(KEY_USER_NIM, user.nim)
            .putString(KEY_USER_ROLE, user.role)
            .putString(KEY_USER_DIVISION, user.divisionName)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_PHONE, user.noTelepon)
            .apply()
        OrgDataRepository.currentUser = user
        _session.value = SessionState(isLoggedIn = true, user = user)
    }

    fun updateSavedUser(user: User) {
        prefs.edit()
            .putString(KEY_USER_NAME, user.name)
            .putString(KEY_USER_DIVISION, user.divisionName)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_PHONE, user.noTelepon)
            .apply()
        OrgDataRepository.currentUser = user
        _session.value = _session.value.copy(user = user)
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun updateTokens(token: String, refreshToken: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()
    }

    fun getSavedUser(): User? {
        return try {
            val token = getToken() ?: return null
            if (token.isBlank()) return null
            val id = prefs.getString(KEY_USER_ID, null) ?: return null
            val name = prefs.getString(KEY_USER_NAME, null) ?: return null
            val nim = prefs.getString(KEY_USER_NIM, null) ?: return null
            val role = prefs.getString(KEY_USER_ROLE, "MEMBER") ?: "MEMBER"
            val division = prefs.getString(KEY_USER_DIVISION, "Divisi Kominfo") ?: "Divisi Kominfo"
            val email = prefs.getString(KEY_USER_EMAIL, "") ?: ""
            val phone = prefs.getString(KEY_USER_PHONE, "-") ?: "-"
            User(
                id = id,
                name = name,
                nim = nim,
                role = role,
                divisionName = division,
                email = email,
                noTelepon = phone
            )
        } catch (_: Exception) {
            clearSession()
            null
        }
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_NIM)
            .remove(KEY_USER_ROLE)
            .remove(KEY_USER_DIVISION)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_PHONE)
            .apply()
        OrgDataRepository.currentUser = null
        _session.value = SessionState(isLoggedIn = false, user = null)
    }

    fun getBaseUrl(): String {
        val saved = prefs.getString(KEY_BASE_URL, null)
        return normalizeBaseUrl(saved ?: defaultBaseUrl())
    }

    fun setBaseUrl(url: String) {
        if (url.isBlank()) {
            prefs.edit().remove(KEY_BASE_URL).apply()
        } else {
            prefs.edit().putString(KEY_BASE_URL, normalizeBaseUrl(url)).apply()
        }
    }

    fun defaultBaseUrl(): String {
        return if (isEmulator()) {
            "http://10.0.2.2:3000/api/v1/"
        } else {
            "http://127.0.0.1:3000/api/v1/"
        }
    }

    private fun normalizeBaseUrl(raw: String): String {
        var u = raw.trim()
        if (!u.startsWith("http://") && !u.startsWith("https://")) {
            u = "http://$u"
        }
        u = u.trimEnd('/')
        if (u.endsWith("/api")) {
            u = "$u/v1"
        } else if (!u.endsWith("/api/v1")) {
            u = "$u/api/v1"
        }
        return "$u/"
    }

    private fun isEmulator(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk" == Build.PRODUCT
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu"))
    }

    companion object {
        private const val PREFS_NAME = "sinergi_session"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_REFRESH_TOKEN = "jwt_refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_NIM = "user_nim"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_DIVISION = "user_division"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_BASE_URL = "api_base_url"
    }
}
