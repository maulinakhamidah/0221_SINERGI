package com.example.orgmanager.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.orgmanager.modeldata.CheckinPresensiRequest
import com.example.orgmanager.modeldata.CreateIuranRequest
import com.example.orgmanager.modeldata.CreateNotulensiRequest
import com.example.orgmanager.modeldata.CreatePerizinanRequest
import com.example.orgmanager.modeldata.DashboardUiState
import com.example.orgmanager.modeldata.OrgDataRepository
import com.example.orgmanager.repositori.SessionManager
import com.example.orgmanager.repositori.SinergiRepository
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: SinergiRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var dashboardUiState: DashboardUiState by mutableStateOf(DashboardUiState.Loading)
        private set

    var users by mutableStateOf(OrgDataRepository.users.toList())
        private set
    var announcements by mutableStateOf(OrgDataRepository.announcements.toList())
        private set
    var events by mutableStateOf(OrgDataRepository.events.toList())
        private set
    var notulensiList by mutableStateOf(OrgDataRepository.notulensiList.toList())
        private set
    var iuranList by mutableStateOf(OrgDataRepository.iuranKasList.toList())
        private set
    var perizinanList by mutableStateOf(OrgDataRepository.perizinanList.toList())
        private set
    var absensiList by mutableStateOf(OrgDataRepository.absensiList.toList())
        private set

    var searchQuery by mutableStateOf("")
        private set

    var isSyncing by mutableStateOf(false)
        private set
    var syncError by mutableStateOf<String?>(null)
        private set
    var actionMessage by mutableStateOf<String?>(null)
        private set

    init {
        syncFromServer()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun clearActionMessage() {
        actionMessage = null
    }

    fun syncFromServer() {
        viewModelScope.launch {
            if (dashboardUiState !is DashboardUiState.Success) {
                dashboardUiState = DashboardUiState.Loading
            }
            isSyncing = true
            syncError = null
            val res = repository.syncAllData()
            isSyncing = false
            res.onSuccess {
                refreshLocalSnapshots()
            }.onFailure { err ->
                val msg = err.message ?: "Gagal memuat data"
                syncError = msg
                val isAuthErr = msg.contains("401") || msg.contains("403") || msg.contains("Token", ignoreCase = true)
                if (dashboardUiState !is DashboardUiState.Success) {
                    dashboardUiState = DashboardUiState.Error(msg, isUnauthorized = isAuthErr)
                } else {
                    actionMessage = msg
                }
            }
        }
    }

    private fun refreshLocalSnapshots() {
        users = OrgDataRepository.users.toList()
        announcements = OrgDataRepository.announcements.toList()
        events = OrgDataRepository.events.toList()
        notulensiList = OrgDataRepository.notulensiList.toList()
        iuranList = OrgDataRepository.iuranKasList.toList()
        perizinanList = OrgDataRepository.perizinanList.toList()
        absensiList = OrgDataRepository.absensiList.toList()
        dashboardUiState = DashboardUiState.Success(
            users = users,
            announcements = announcements,
            events = events,
            notulensiList = notulensiList,
            iuranList = iuranList,
            perizinanList = perizinanList,
            absensiList = absensiList
        )
    }

    fun addAnnouncement(title: String, content: String, date: String) {
        viewModelScope.launch {
            repository.createAnnouncement(title, content, date).onSuccess { created ->
                OrgDataRepository.announcements.add(0, created)
                refreshLocalSnapshots()
                actionMessage = "Pengumuman ditambahkan"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun updateAnnouncement(id: String, title: String, content: String, date: String) {
        viewModelScope.launch {
            repository.updateAnnouncement(id, title, content, date).onSuccess { updated ->
                val idx = OrgDataRepository.announcements.indexOfFirst { it.id == id }
                if (idx != -1) OrgDataRepository.announcements[idx] = updated
                refreshLocalSnapshots()
                actionMessage = "Pengumuman diperbarui"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun deleteAnnouncement(id: String) {
        viewModelScope.launch {
            repository.deleteAnnouncement(id).onSuccess {
                OrgDataRepository.announcements.removeAll { it.id == id }
                refreshLocalSnapshots()
                actionMessage = "Pengumuman dihapus"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun deleteEvent(id: String) {
        viewModelScope.launch {
            repository.deleteEvent(id).onSuccess {
                OrgDataRepository.events.removeAll { it.id == id }
                refreshLocalSnapshots()
                actionMessage = "Agenda kegiatan dihapus"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun addNotulensi(req: CreateNotulensiRequest) {
        viewModelScope.launch {
            repository.createNotulensi(req).onSuccess { created ->
                OrgDataRepository.notulensiList.add(0, created)
                refreshLocalSnapshots()
                actionMessage = "Notulensi berhasil diunggah"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun updateNotulensi(id: String, req: CreateNotulensiRequest) {
        viewModelScope.launch {
            repository.updateNotulensi(id, req).onSuccess { updated ->
                val idx = OrgDataRepository.notulensiList.indexOfFirst { it.id == id }
                if (idx != -1) OrgDataRepository.notulensiList[idx] = updated
                refreshLocalSnapshots()
                actionMessage = "Notulensi diperbarui"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun deleteNotulensi(id: String) {
        viewModelScope.launch {
            repository.deleteNotulensi(id).onSuccess {
                OrgDataRepository.notulensiList.removeAll { it.id == id }
                refreshLocalSnapshots()
                actionMessage = "Notulensi dihapus"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun addIuran(req: CreateIuranRequest) {
        viewModelScope.launch {
            repository.createIuran(req).onSuccess { created ->
                OrgDataRepository.iuranKasList.add(0, created)
                refreshLocalSnapshots()
                actionMessage = "Iuran kas dicatat"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun updateIuran(id: String, req: CreateIuranRequest) {
        viewModelScope.launch {
            repository.updateIuran(id, req).onSuccess { updated ->
                val idx = OrgDataRepository.iuranKasList.indexOfFirst { it.id == id }
                if (idx != -1) OrgDataRepository.iuranKasList[idx] = updated
                refreshLocalSnapshots()
                actionMessage = "Data iuran diperbarui"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun markIuranLunas(id: String, tanggalBayar: String = "23 Nov 2026") {
        viewModelScope.launch {
            repository.markIuranLunas(id, tanggalBayar).onSuccess { updated ->
                val idx = OrgDataRepository.iuranKasList.indexOfFirst { it.id == id }
                if (idx != -1) OrgDataRepository.iuranKasList[idx] = updated
                refreshLocalSnapshots()
                actionMessage = "Status iuran diubah ke LUNAS"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun deleteIuran(id: String) {
        viewModelScope.launch {
            repository.deleteIuran(id).onSuccess {
                OrgDataRepository.iuranKasList.removeAll { it.id == id }
                refreshLocalSnapshots()
                actionMessage = "Data iuran dihapus"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun addPerizinan(req: CreatePerizinanRequest, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.createPerizinan(req).onSuccess { created ->
                OrgDataRepository.perizinanList.add(0, created)
                refreshLocalSnapshots()
                actionMessage = "Permohonan izin terkirim"
                onDone()
            }.onFailure { actionMessage = it.message }
        }
    }

    fun updatePerizinanStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updatePerizinanStatus(id, status).onSuccess {
                syncFromServer()
                actionMessage = "Status perizinan diperbarui"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun deletePerizinan(id: String) {
        viewModelScope.launch {
            repository.deletePerizinan(id).onSuccess {
                OrgDataRepository.perizinanList.removeAll { it.id == id }
                refreshLocalSnapshots()
                actionMessage = "Data perizinan dihapus"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun checkinPresensi(req: CheckinPresensiRequest, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.checkinPresensi(req).onSuccess { created ->
                val idx = OrgDataRepository.absensiList.indexOfFirst { it.id == created.id || it.nim == created.nim }
                if (idx != -1) OrgDataRepository.absensiList[idx] = created else OrgDataRepository.absensiList.add(created)
                refreshLocalSnapshots()
                actionMessage = "Presensi berhasil dicatat"
                onDone()
            }.onFailure { actionMessage = it.message }
        }
    }

    fun updatePresensiStatus(id: String, statusKehadiran: String, jamPresensi: String?) {
        viewModelScope.launch {
            repository.updatePresensi(id, statusKehadiran, jamPresensi).onSuccess { updated ->
                val idx = OrgDataRepository.absensiList.indexOfFirst { it.id == id }
                if (idx != -1) OrgDataRepository.absensiList[idx] = updated
                refreshLocalSnapshots()
                actionMessage = "Status presensi diperbarui"
            }.onFailure { actionMessage = it.message }
        }
    }

    fun logout() {
        repository.logout()
    }
}
