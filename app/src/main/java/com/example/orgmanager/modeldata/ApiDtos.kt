package com.example.orgmanager.modeldata

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

@Serializable
data class LoginRequest(
    val nim: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val name: String,
    val nim: String,
    val email: String = "",
    val noTelepon: String = "-",
    val password: String,
    val role: String,
    val divisionName: String
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)

@Serializable
data class AuthResponse(
    val success: Boolean = true,
    val message: String = "",
    val token: String = "",
    val refreshToken: String = "",
    val user: User? = null
)

@Serializable
data class ListResponse<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: List<T> = emptyList()
)

@Serializable
data class ItemResponse<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null
)

@Serializable
data class MessageResponse(
    val success: Boolean = true,
    val message: String = ""
)

@Serializable
data class CreateEventRequest(
    val title: String,
    val date: String,
    val location: String,
    val status: String = "Direncanakan"
)

@Serializable
data class CreateAnnouncementRequest(
    val title: String,
    val content: String,
    val date: String,
    val kategori: String = "Umum",
    val prioritas: String = "Info"
)

@Serializable
data class CreateDivisiRequest(
    val namaDivisi: String,
    val deskripsi: String,
    val koordinator: String,
    val kuota: Int = 20
)

@Serializable
data class UpdateProfileRequest(
    val name: String,
    val email: String,
    val noTelepon: String,
    val divisionName: String
)

@Serializable
data class CreateUserAdminRequest(
    val name: String,
    val nim: String,
    val email: String = "",
    val noTelepon: String = "-",
    val divisionName: String,
    val role: String = "MEMBER",
    val password: String = ""
)

@Serializable
data class CreateNotulensiRequest(
    val judulRapat: String,
    val divisionName: String,
    val tanggal: String,
    val isiNotulensi: String,
    val namaSekretaris: String,
    val namaFileLampiran: String,
    val fileUri: String? = null
)

@Serializable
data class CreateIuranRequest(
    val namaAnggota: String,
    val nim: String,
    val divisionName: String,
    val jumlahIuran: Long,
    val bulan: String,
    val tanggalBayar: String,
    val status: String,
    val dicatatOleh: String
)

@Serializable
data class MarkIuranLunasRequest(
    val tanggalBayar: String
)

@Serializable
data class CreatePerizinanRequest(
    val senderName: String,
    val senderNim: String,
    val divisionName: String,
    val tanggal: String,
    val jam: String,
    val agenda: String,
    val alasan: String,
    val tipeIzin: String,
    val status: String = "Menunggu",
    val waktuKirim: String = "Baru saja"
)

@Serializable
data class UpdatePerizinanStatusRequest(
    val status: String
)

@Serializable
data class CheckinPresensiRequest(
    val namaAnggota: String,
    val nim: String,
    val divisionName: String,
    val tanggal: String,
    val jamPresensi: String,
    val agendaKegiatan: String,
    val statusKehadiran: String = "HADIR"
)

@Serializable
data class UpdatePresensiRequest(
    val statusKehadiran: String,
    val jamPresensi: String? = null
)

@Serializable
data class ApiErrorBody(
    val success: Boolean? = null,
    val message: String? = null
)

object ApiErrorParser {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun extractMessage(throwable: Throwable): String {
        if (throwable is HttpException) {
            val raw = try {
                throwable.response()?.errorBody()?.string()
            } catch (_: Exception) {
                null
            }
            if (!raw.isNullOrBlank()) {
                try {
                    val parsed = json.decodeFromString<ApiErrorBody>(raw)
                    if (!parsed.message.isNullOrBlank()) return parsed.message
                } catch (_: Exception) {
                }
            }
            return "Terjadi kesalahan server (${throwable.code()})"
        }
        return when (throwable) {
            is SocketTimeoutException -> "Koneksi timeout ke backend SINERGI."
            is ConnectException, is UnknownHostException ->
                "Tidak dapat terhubung ke server backend (pastikan `npm start` menyala)."
            is IOException -> "Gangguan jaringan saat menghubungi server."
            else -> throwable.message ?: "Terjadi kesalahan tidak terduga"
        }
    }
}
