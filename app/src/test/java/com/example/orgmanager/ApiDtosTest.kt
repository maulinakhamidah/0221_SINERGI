package com.example.orgmanager

import com.example.orgmanager.modeldata.ApiErrorParser
import com.example.orgmanager.modeldata.AuthResponse
import com.example.orgmanager.modeldata.CreateAnnouncementRequest
import com.example.orgmanager.modeldata.CreateDivisiRequest
import com.example.orgmanager.modeldata.CreateEventRequest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException

class ApiDtosTest {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun createRequests_serializeExpectedSrsFields() {
        val eventJson = json.encodeToString(
            CreateEventRequest("Rapat Kerja", "30 Des 2026", "Aula", "Berlangsung")
        )
        assertTrue(eventJson.contains("Berlangsung"))

        val annJson = json.encodeToString(
            CreateAnnouncementRequest("Edaran", "Isi edaran", "30 Des 2026", "Rapat", "Urgent")
        )
        assertTrue(annJson.contains("Urgent"))
        assertTrue(annJson.contains("Rapat"))

        val divJson = json.encodeToString(
            CreateDivisiRequest("Divisi Riset", "Riset teknologi", "Maulina", 15)
        )
        assertTrue(divJson.contains("Divisi Riset"))
    }

    @Test
    fun authResponse_parsesTokenRefreshTokenAndUser() {
        val raw = """
            {
              "success": true,
              "token": "abc.def.ghi",
              "refreshToken": "ref.123.456",
              "user": {
                "id": "1",
                "name": "Maulina Khamidah",
                "nim": "20240140221",
                "role": "ADMIN",
                "divisionName": "Ketua & BPH",
                "email": "maulina@sinergi.umy.ac.id",
                "noTelepon": "081234567890"
              }
            }
        """.trimIndent()
        val parsed = json.decodeFromString<AuthResponse>(raw)
        assertEquals("abc.def.ghi", parsed.token)
        assertEquals("ref.123.456", parsed.refreshToken)
        assertEquals("ADMIN", parsed.user?.role)
        assertEquals("081234567890", parsed.user?.noTelepon)
    }

    @Test
    fun apiErrorParser_returnsFriendlyMessageForTimeout() {
        val msg = ApiErrorParser.extractMessage(SocketTimeoutException("timeout"))
        assertTrue(msg.contains("timeout", ignoreCase = true))
    }
}
