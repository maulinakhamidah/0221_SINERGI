package com.example.orgmanager.data.remote

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.example.orgmanager.data.model.OrgDataRepository
import com.example.orgmanager.data.model.User

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(token: String, refreshToken: String, user: User) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.name)
            .putString(KEY_USER_NIM, user.nim)
            .putString(KEY_USER_ROLE, user.role)
            .putString(KEY_USER_DIVISION, user.divisionName)
            .apply()
        OrgDataRepository.currentUser = user
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getSavedUser(): User? {
        val token = getToken() ?: return null
        if (token.isBlank()) return null
        val id = prefs.getString(KEY_USER_ID, null) ?: return null
        val name = prefs.getString(KEY_USER_NAME, null) ?: return null
        val nim = prefs.getString(KEY_USER_NIM, null) ?: return null
        val role = prefs.getString(KEY_USER_ROLE, "MEMBER") ?: "MEMBER"
        val division = prefs.getString(KEY_USER_DIVISION, "Divisi Kominfo") ?: "Divisi Kominfo"
        return User(id = id, name = name, nim = nim, role = role, divisionName = division)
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
            .apply()
        OrgDataRepository.currentUser = null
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
            "http://10.0.2.2:3000/api/"
        } else {
            // Gunakan `adb reverse tcp:3000 tcp:3000` untuk HP via USB atau ganti IP Wi-Fi laptop
            "http://127.0.0.1:3000/api/"
        }
    }

    private fun normalizeBaseUrl(raw: String): String {
        var u = raw.trim()
        if (!u.startsWith("http://") && !u.startsWith("https://")) {
            u = "http://$u"
        }
        if (!u.endsWith("/")) u += "/"
        if (!u.endsWith("api/")) u = u.trimEnd('/') + "/api/"
        return u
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
        private const val KEY_BASE_URL = "api_base_url"
    }
}
