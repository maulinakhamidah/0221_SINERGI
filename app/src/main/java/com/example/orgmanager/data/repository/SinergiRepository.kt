package com.example.orgmanager.data.repository

import com.example.orgmanager.data.model.AbsensiDivisi
import com.example.orgmanager.data.model.Announcement
import com.example.orgmanager.data.model.ApiErrorParser
import com.example.orgmanager.data.model.CheckinPresensiRequest
import com.example.orgmanager.data.model.CreateAnnouncementRequest
import com.example.orgmanager.data.model.CreateEventRequest
import com.example.orgmanager.data.model.CreateIuranRequest
import com.example.orgmanager.data.model.CreateNotulensiRequest
import com.example.orgmanager.data.model.CreatePerizinanRequest
import com.example.orgmanager.data.model.Event
import com.example.orgmanager.data.model.IuranKas
import com.example.orgmanager.data.model.LoginRequest
import com.example.orgmanager.data.model.MarkIuranLunasRequest
import com.example.orgmanager.data.model.NotulensiRapat
import com.example.orgmanager.data.model.OrgDataRepository
import com.example.orgmanager.data.model.PerizinanChat
import com.example.orgmanager.data.model.RegisterRequest
import com.example.orgmanager.data.model.UpdatePerizinanStatusRequest
import com.example.orgmanager.data.model.UpdatePresensiRequest
import com.example.orgmanager.data.model.User
import com.example.orgmanager.data.remote.SessionManager
import com.example.orgmanager.data.remote.SinergiApiService
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class SinergiRepository(
    private val api: SinergiApiService,
    private val sessionManager: SessionManager
) {
    suspend fun login(nim: String, password: String): Result<User> {
        return try {
            val res = api.login(LoginRequest(nim = nim.trim(), password = password))
            val user = res.user ?: return Result.failure(Exception("Data user tidak ditemukan"))
            sessionManager.saveSession(res.token, res.refreshToken, user)
            syncAllData()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.extractMessage(e)))
        }
    }

    suspend fun register(
        name: String,
        nim: String,
        password: String,
        role: String,
        divisionName: String
    ): Result<User> {
        return try {
            val res = api.register(
                RegisterRequest(
                    name = name.trim(),
                    nim = nim.trim(),
                    password = password,
                    role = role,
                    divisionName = divisionName
                )
            )
            val user = res.user ?: return Result.failure(Exception("Registrasi gagal"))
            sessionManager.saveSession(res.token, res.refreshToken, user)
            syncAllData()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.extractMessage(e)))
        }
    }

    suspend fun syncAllData(): Result<Unit> {
        return try {
            coroutineScope {
                val usersDef = async { api.getUsers().data }
                val eventsDef = async { api.getKegiatan().data }
                val annDef = async { api.getPengumuman().data }
                val notulDef = async { api.getNotulensi().data }
                val iuranDef = async { api.getIuranKas().data }
                val izinDef = async { api.getPerizinan().data }
                val absenDef = async { api.getPresensi().data }

                val users = usersDef.await()
                val events = eventsDef.await()
                val anns = annDef.await()
                val notul = notulDef.await()
                val iuran = iuranDef.await()
                val izin = izinDef.await()
                val absen = absenDef.await()

                OrgDataRepository.users.apply { clear(); addAll(users) }
                OrgDataRepository.events.apply { clear(); addAll(events) }
                OrgDataRepository.announcements.apply { clear(); addAll(anns) }
                OrgDataRepository.notulensiList.apply { clear(); addAll(notul) }
                OrgDataRepository.iuranKasList.apply { clear(); addAll(iuran) }
                OrgDataRepository.perizinanList.apply { clear(); addAll(izin) }
                OrgDataRepository.absensiList.apply { clear(); addAll(absen) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.extractMessage(e)))
        }
    }

    suspend fun createAnnouncement(title: String, content: String, date: String): Result<Announcement> =
        runCatchingApi {
            api.createPengumuman(CreateAnnouncementRequest(title, content, date)).data!!
        }

    suspend fun deleteAnnouncement(id: String): Result<Unit> =
        runCatchingApi { api.deletePengumuman(id); Unit }

    suspend fun createEvent(title: String, date: String, location: String): Result<Event> =
        runCatchingApi { api.createKegiatan(CreateEventRequest(title, date, location)).data!! }

    suspend fun deleteEvent(id: String): Result<Unit> =
        runCatchingApi { api.deleteKegiatan(id); Unit }

    suspend fun createNotulensi(req: CreateNotulensiRequest): Result<NotulensiRapat> =
        runCatchingApi { api.createNotulensi(req).data!! }

    suspend fun createIuran(req: CreateIuranRequest): Result<IuranKas> =
        runCatchingApi { api.createIuranKas(req).data!! }

    suspend fun markIuranLunas(id: String, tanggalBayar: String): Result<IuranKas> =
        runCatchingApi { api.markIuranLunas(id, MarkIuranLunasRequest(tanggalBayar)).data!! }

    suspend fun createPerizinan(req: CreatePerizinanRequest): Result<PerizinanChat> =
        runCatchingApi { api.createPerizinan(req).data!! }

    suspend fun updatePerizinanStatus(id: String, status: String): Result<PerizinanChat> =
        runCatchingApi { api.updatePerizinanStatus(id, UpdatePerizinanStatusRequest(status)).data!! }

    suspend fun checkinPresensi(req: CheckinPresensiRequest): Result<AbsensiDivisi> =
        runCatchingApi { api.checkinPresensi(req).data!! }

    suspend fun updatePresensi(id: String, statusKehadiran: String, jamPresensi: String?): Result<AbsensiDivisi> =
        runCatchingApi { api.updatePresensi(id, UpdatePresensiRequest(statusKehadiran, jamPresensi)).data!! }

    fun logout() {
        sessionManager.clearSession()
    }

    private suspend inline fun <T> runCatchingApi(block: () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.extractMessage(e)))
        }
    }
}
