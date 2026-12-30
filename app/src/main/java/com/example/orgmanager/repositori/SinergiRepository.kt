package com.example.orgmanager.repositori

import com.example.orgmanager.apiservice.SinergiApiService
import com.example.orgmanager.modeldata.AbsensiDivisi
import com.example.orgmanager.modeldata.Announcement
import com.example.orgmanager.modeldata.ApiErrorParser
import com.example.orgmanager.modeldata.CheckinPresensiRequest
import com.example.orgmanager.modeldata.CreateAnnouncementRequest
import com.example.orgmanager.modeldata.CreateDivisiRequest
import com.example.orgmanager.modeldata.CreateEventRequest
import com.example.orgmanager.modeldata.CreateIuranRequest
import com.example.orgmanager.modeldata.CreateNotulensiRequest
import com.example.orgmanager.modeldata.CreatePerizinanRequest
import com.example.orgmanager.modeldata.CreateUserAdminRequest
import com.example.orgmanager.modeldata.Divisi
import com.example.orgmanager.modeldata.Event
import com.example.orgmanager.modeldata.IuranKas
import com.example.orgmanager.modeldata.LoginRequest
import com.example.orgmanager.modeldata.MarkIuranLunasRequest
import com.example.orgmanager.modeldata.NotulensiRapat
import com.example.orgmanager.modeldata.OrgDataRepository
import com.example.orgmanager.modeldata.PerizinanChat
import com.example.orgmanager.modeldata.RefreshTokenRequest
import com.example.orgmanager.modeldata.RegisterRequest
import com.example.orgmanager.modeldata.UpdatePerizinanStatusRequest
import com.example.orgmanager.modeldata.UpdatePresensiRequest
import com.example.orgmanager.modeldata.UpdateProfileRequest
import com.example.orgmanager.modeldata.User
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
        email: String = "",
        noTelepon: String = "-",
        password: String,
        role: String,
        divisionName: String
    ): Result<User> {
        return try {
            val res = api.register(
                RegisterRequest(
                    name = name.trim(),
                    nim = nim.trim(),
                    email = email.trim(),
                    noTelepon = noTelepon.trim().ifBlank { "-" },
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

    suspend fun refreshSessionToken(): Result<Unit> {
        val currentRefresh = sessionManager.getRefreshToken()
            ?: return Result.failure(Exception("Refresh token tidak tersedia"))
        return runCatchingApi {
            val res = api.refreshToken(RefreshTokenRequest(currentRefresh))
            val user = res.user ?: sessionManager.getSavedUser() ?: return@runCatchingApi
            sessionManager.saveSession(res.token, res.refreshToken, user)
        }
    }

    suspend fun syncAllData(search: String? = null): Result<Unit> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotBlank() }
            coroutineScope {
                val divDef = async { api.getDivisi(cleanSearch).data }
                val usersDef = async { api.getUsers(cleanSearch).data }
                val eventsDef = async { api.getKegiatan(cleanSearch).data }
                val annDef = async { api.getPengumuman(cleanSearch).data }
                val notulDef = async { api.getNotulensi(search = cleanSearch).data }
                val iuranDef = async { api.getIuranKas(cleanSearch).data }
                val izinDef = async { api.getPerizinan(cleanSearch).data }
                val absenDef = async { api.getPresensi(cleanSearch).data }

                val divs = divDef.await()
                val users = usersDef.await()
                val events = eventsDef.await()
                val anns = annDef.await()
                val notul = notulDef.await()
                val iuran = iuranDef.await()
                val izin = izinDef.await()
                val absen = absenDef.await()

                OrgDataRepository.divisions.apply { clear(); addAll(divs) }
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

    suspend fun getEventById(id: String): Event? {
        OrgDataRepository.events.find { it.id == id }?.let { return it }
        return try {
            api.getKegiatan().data.find { it.id == id }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getNotulensiById(id: String): NotulensiRapat? {
        OrgDataRepository.notulensiList.find { it.id == id }?.let { return it }
        return try {
            api.getNotulensi().data.find { it.id == id }
        } catch (_: Exception) {
            null
        }
    }

    // 0. Divisi & Anggota/Profil (CRUDS)
    suspend fun createDivisi(req: CreateDivisiRequest): Result<Divisi> =
        runCatchingApi { api.createDivisi(req).data!! }

    suspend fun updateDivisi(id: String, req: CreateDivisiRequest): Result<Divisi> =
        runCatchingApi { api.updateDivisi(id, req).data!! }

    suspend fun deleteDivisi(id: String): Result<Unit> =
        runCatchingApi { api.deleteDivisi(id); Unit }

    suspend fun createMember(req: CreateUserAdminRequest): Result<User> =
        runCatchingApi { api.createUser(req).data!! }

    suspend fun updateMyProfile(req: UpdateProfileRequest): Result<User> =
        runCatchingApi {
            val updated = api.updateMyProfile(req).data!!
            sessionManager.updateSavedUser(updated)
            updated
        }

    suspend fun deleteMember(id: String): Result<Unit> =
        runCatchingApi { api.deleteUser(id); Unit }

    // 1. Pengumuman (CRUDS)
    suspend fun createAnnouncement(
        title: String,
        content: String,
        date: String,
        kategori: String = "Umum",
        prioritas: String = "Info"
    ): Result<Announcement> =
        runCatchingApi {
            api.createPengumuman(CreateAnnouncementRequest(title, content, date, kategori, prioritas)).data!!
        }

    suspend fun updateAnnouncement(
        id: String,
        title: String,
        content: String,
        date: String,
        kategori: String = "Umum",
        prioritas: String = "Info"
    ): Result<Announcement> =
        runCatchingApi {
            api.updatePengumuman(id, CreateAnnouncementRequest(title, content, date, kategori, prioritas)).data!!
        }

    suspend fun deleteAnnouncement(id: String): Result<Unit> =
        runCatchingApi { api.deletePengumuman(id); Unit }

    // 2. Kegiatan (CRUDS)
    suspend fun createEvent(
        title: String,
        date: String,
        location: String,
        status: String = "Direncanakan"
    ): Result<Event> =
        runCatchingApi { api.createKegiatan(CreateEventRequest(title, date, location, status)).data!! }

    suspend fun updateEvent(
        id: String,
        title: String,
        date: String,
        location: String,
        status: String = "Direncanakan"
    ): Result<Event> =
        runCatchingApi { api.updateKegiatan(id, CreateEventRequest(title, date, location, status)).data!! }

    suspend fun deleteEvent(id: String): Result<Unit> =
        runCatchingApi { api.deleteKegiatan(id); Unit }

    // 3. Notulensi (CRUDS)
    suspend fun createNotulensi(req: CreateNotulensiRequest): Result<NotulensiRapat> =
        runCatchingApi { api.createNotulensi(req).data!! }

    suspend fun updateNotulensi(id: String, req: CreateNotulensiRequest): Result<NotulensiRapat> =
        runCatchingApi { api.updateNotulensi(id, req).data!! }

    suspend fun deleteNotulensi(id: String): Result<Unit> =
        runCatchingApi { api.deleteNotulensi(id); Unit }

    // 4. Iuran Kas (CRUDS)
    suspend fun createIuran(req: CreateIuranRequest): Result<IuranKas> =
        runCatchingApi { api.createIuranKas(req).data!! }

    suspend fun updateIuran(id: String, req: CreateIuranRequest): Result<IuranKas> =
        runCatchingApi { api.updateIuranKas(id, req).data!! }

    suspend fun markIuranLunas(id: String, tanggalBayar: String): Result<IuranKas> =
        runCatchingApi { api.markIuranLunas(id, MarkIuranLunasRequest(tanggalBayar)).data!! }

    suspend fun deleteIuran(id: String): Result<Unit> =
        runCatchingApi { api.deleteIuranKas(id); Unit }

    // 5. Perizinan (CRUDS)
    suspend fun createPerizinan(req: CreatePerizinanRequest): Result<PerizinanChat> =
        runCatchingApi { api.createPerizinan(req).data!! }

    suspend fun updatePerizinanStatus(id: String, status: String): Result<PerizinanChat> =
        runCatchingApi { api.updatePerizinanStatus(id, UpdatePerizinanStatusRequest(status)).data!! }

    suspend fun deletePerizinan(id: String): Result<Unit> =
        runCatchingApi { api.deletePerizinan(id); Unit }

    // 6. Presensi (CRUDS)
    suspend fun checkinPresensi(req: CheckinPresensiRequest): Result<AbsensiDivisi> =
        runCatchingApi { api.checkinPresensi(req).data!! }

    suspend fun updatePresensi(id: String, statusKehadiran: String, jamPresensi: String?): Result<AbsensiDivisi> =
        runCatchingApi { api.updatePresensi(id, UpdatePresensiRequest(statusKehadiran, jamPresensi)).data!! }

    suspend fun deletePresensi(id: String): Result<Unit> =
        runCatchingApi { api.deletePresensi(id); Unit }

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
