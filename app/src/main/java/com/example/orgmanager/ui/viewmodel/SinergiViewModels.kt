package com.example.orgmanager.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.orgmanager.SinergiApplication
import com.example.orgmanager.data.model.AbsensiDivisi
import com.example.orgmanager.data.model.Announcement
import com.example.orgmanager.data.model.CheckinPresensiRequest
import com.example.orgmanager.data.model.CreateIuranRequest
import com.example.orgmanager.data.model.CreateNotulensiRequest
import com.example.orgmanager.data.model.CreatePerizinanRequest
import com.example.orgmanager.data.model.Event
import com.example.orgmanager.data.model.IuranKas
import com.example.orgmanager.data.model.NotulensiRapat
import com.example.orgmanager.data.model.OrgDataRepository
import com.example.orgmanager.data.model.PerizinanChat
import com.example.orgmanager.data.model.User
import com.example.orgmanager.data.remote.SessionManager
import com.example.orgmanager.data.repository.SinergiRepository
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: SinergiRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun clearError() {
        errorMessage = null
    }

    fun currentServerUrl(): String = sessionManager.getBaseUrl()

    fun updateServerUrl(url: String) {
        sessionManager.setBaseUrl(url)
    }

    fun login(nim: String, password: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val res = repository.login(nim, password)
            isLoading = false
            res.onSuccess { user ->
                onSuccess(user.role)
            }.onFailure { err ->
                errorMessage = err.message ?: "Login gagal"
            }
        }
    }

    fun register(
        name: String,
        nim: String,
        password: String,
        role: String,
        divisionName: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val res = repository.register(name, nim, password, role, divisionName)
            isLoading = false
            res.onSuccess {
                onSuccess()
            }.onFailure { err ->
                errorMessage = err.message ?: "Registrasi gagal"
            }
        }
    }
}

class DashboardViewModel(
    private val repository: SinergiRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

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

    var isSyncing by mutableStateOf(false)
        private set
    var syncError by mutableStateOf<String?>(null)
        private set

    init {
        syncFromServer()
    }

    fun syncFromServer() {
        viewModelScope.launch {
            isSyncing = true
            syncError = null
            val res = repository.syncAllData()
            isSyncing = false
            res.onSuccess {
                refreshLocalSnapshots()
            }.onFailure { err ->
                syncError = err.message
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
    }

    fun addAnnouncement(title: String, content: String, date: String) {
        viewModelScope.launch {
            repository.createAnnouncement(title, content, date).onSuccess { created ->
                OrgDataRepository.announcements.add(0, created)
                announcements = OrgDataRepository.announcements.toList()
            }.onFailure { syncError = it.message }
        }
    }

    fun deleteAnnouncement(id: String) {
        viewModelScope.launch {
            repository.deleteAnnouncement(id).onSuccess {
                OrgDataRepository.announcements.removeAll { it.id == id }
                announcements = OrgDataRepository.announcements.toList()
            }.onFailure { syncError = it.message }
        }
    }

    fun addEvent(title: String, date: String, location: String) {
        viewModelScope.launch {
            repository.createEvent(title, date, location).onSuccess { created ->
                OrgDataRepository.events.add(0, created)
                events = OrgDataRepository.events.toList()
            }.onFailure { syncError = it.message }
        }
    }

    fun deleteEvent(id: String) {
        viewModelScope.launch {
            repository.deleteEvent(id).onSuccess {
                OrgDataRepository.events.removeAll { it.id == id }
                events = OrgDataRepository.events.toList()
            }.onFailure { syncError = it.message }
        }
    }

    fun addNotulensi(req: CreateNotulensiRequest) {
        viewModelScope.launch {
            repository.createNotulensi(req).onSuccess { created ->
                OrgDataRepository.notulensiList.add(0, created)
                notulensiList = OrgDataRepository.notulensiList.toList()
            }.onFailure { syncError = it.message }
        }
    }

    fun addIuran(req: CreateIuranRequest) {
        viewModelScope.launch {
            repository.createIuran(req).onSuccess { created ->
                OrgDataRepository.iuranKasList.add(0, created)
                iuranList = OrgDataRepository.iuranKasList.toList()
            }.onFailure { syncError = it.message }
        }
    }

    fun markIuranLunas(id: String, tanggalBayar: String = "23 Nov 2026") {
        viewModelScope.launch {
            repository.markIuranLunas(id, tanggalBayar).onSuccess { updated ->
                val idx = OrgDataRepository.iuranKasList.indexOfFirst { it.id == id }
                if (idx != -1) OrgDataRepository.iuranKasList[idx] = updated
                iuranList = OrgDataRepository.iuranKasList.toList()
            }.onFailure { syncError = it.message }
        }
    }

    fun addPerizinan(req: CreatePerizinanRequest, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.createPerizinan(req).onSuccess { created ->
                OrgDataRepository.perizinanList.add(0, created)
                perizinanList = OrgDataRepository.perizinanList.toList()
                onDone()
            }.onFailure { syncError = it.message }
        }
    }

    fun updatePerizinanStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updatePerizinanStatus(id, status).onSuccess {
                syncFromServer()
            }.onFailure { syncError = it.message }
        }
    }

    fun checkinPresensi(req: CheckinPresensiRequest, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.checkinPresensi(req).onSuccess { created ->
                OrgDataRepository.absensiList.add(created)
                absensiList = OrgDataRepository.absensiList.toList()
                onDone()
            }.onFailure { syncError = it.message }
        }
    }

    fun updatePresensiStatus(id: String, statusKehadiran: String, jamPresensi: String?) {
        viewModelScope.launch {
            repository.updatePresensi(id, statusKehadiran, jamPresensi).onSuccess { updated ->
                val idx = OrgDataRepository.absensiList.indexOfFirst { it.id == id }
                if (idx != -1) OrgDataRepository.absensiList[idx] = updated
                absensiList = OrgDataRepository.absensiList.toList()
            }.onFailure { syncError = it.message }
        }
    }

    fun currentServerUrl(): String = sessionManager.getBaseUrl()

    fun updateServerUrl(url: String) {
        sessionManager.setBaseUrl(url)
        syncFromServer()
    }

    fun logout() {
        repository.logout()
    }
}

private fun CreationExtras.sinergiApp(): SinergiApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SinergiApplication)

object SinergiViewModelFactory {
    val Factory = viewModelFactory {
        initializer {
            val app = sinergiApp()
            AuthViewModel(app.container.repository, app.container.sessionManager)
        }
        initializer {
            val app = sinergiApp()
            DashboardViewModel(app.container.repository, app.container.sessionManager)
        }
    }
}
