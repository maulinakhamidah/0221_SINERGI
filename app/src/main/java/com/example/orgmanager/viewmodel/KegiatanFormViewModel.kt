package com.example.orgmanager.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.orgmanager.modeldata.DetailNotulensiUiState
import com.example.orgmanager.modeldata.FormKegiatanUiState
import com.example.orgmanager.modeldata.KegiatanForm
import com.example.orgmanager.modeldata.OrgDataRepository
import com.example.orgmanager.repositori.SinergiRepository
import com.example.orgmanager.uicontroller.DestinasiDetailNotulensi
import com.example.orgmanager.uicontroller.DestinasiEditKegiatan
import kotlinx.coroutines.launch

class EntryKegiatanViewModel(
    private val repository: SinergiRepository
) : ViewModel() {

    var uiState by mutableStateOf(FormKegiatanUiState())
        private set

    fun updateForm(newForm: KegiatanForm) {
        val valid = newForm.title.isNotBlank() && newForm.date.isNotBlank() && newForm.location.isNotBlank()
        uiState = uiState.copy(
            form = newForm,
            isEntryValid = valid,
            validationMessage = if (valid) null else "Nama kegiatan, tanggal, dan lokasi wajib diisi",
            submitError = null
        )
    }

    fun saveKegiatan(onSuccess: () -> Unit) {
        val form = uiState.form
        if (form.title.isBlank() || form.date.isBlank() || form.location.isBlank()) {
            uiState = uiState.copy(validationMessage = "Semua kolom kegiatan wajib diisi")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, submitError = null)
            repository.createEvent(
                title = form.title.trim(),
                date = form.date.trim(),
                location = form.location.trim(),
                status = form.status
            )
                .onSuccess { created ->
                    OrgDataRepository.events.add(0, created)
                    uiState = uiState.copy(isSubmitting = false)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isSubmitting = false,
                        submitError = err.message ?: "Gagal menyimpan kegiatan"
                    )
                }
        }
    }
}

class EditKegiatanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: SinergiRepository
) : ViewModel() {

    private val eventId: String = checkNotNull(savedStateHandle[DestinasiEditKegiatan.eventIdArg])

    var uiState by mutableStateOf(FormKegiatanUiState(isInitialLoading = true))
        private set

    init {
        loadKegiatan()
    }

    fun loadKegiatan() {
        viewModelScope.launch {
            uiState = uiState.copy(isInitialLoading = true, loadError = null)
            val event = repository.getEventById(eventId)
            if (event != null) {
                uiState = uiState.copy(
                    isInitialLoading = false,
                    form = KegiatanForm(
                        title = event.title,
                        date = event.date,
                        location = event.location,
                        status = event.status
                    ),
                    isEntryValid = true
                )
            } else {
                uiState = uiState.copy(
                    isInitialLoading = false,
                    loadError = "Data kegiatan tidak ditemukan"
                )
            }
        }
    }

    fun updateForm(newForm: KegiatanForm) {
        val valid = newForm.title.isNotBlank() && newForm.date.isNotBlank() && newForm.location.isNotBlank()
        uiState = uiState.copy(
            form = newForm,
            isEntryValid = valid,
            validationMessage = if (valid) null else "Nama kegiatan, tanggal, dan lokasi wajib diisi",
            submitError = null
        )
    }

    fun updateKegiatan(onSuccess: () -> Unit) {
        val form = uiState.form
        if (form.title.isBlank() || form.date.isBlank() || form.location.isBlank()) {
            uiState = uiState.copy(validationMessage = "Semua kolom kegiatan wajib diisi")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, submitError = null)
            repository.updateEvent(
                id = eventId,
                title = form.title.trim(),
                date = form.date.trim(),
                location = form.location.trim(),
                status = form.status
            )
                .onSuccess { updated ->
                    val idx = OrgDataRepository.events.indexOfFirst { it.id == eventId }
                    if (idx != -1) OrgDataRepository.events[idx] = updated
                    uiState = uiState.copy(isSubmitting = false)
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isSubmitting = false,
                        submitError = err.message ?: "Gagal memperbarui kegiatan"
                    )
                }
        }
    }
}

class DetailNotulensiViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: SinergiRepository
) : ViewModel() {

    private val notulensiId: String = checkNotNull(savedStateHandle[DestinasiDetailNotulensi.notulensiIdArg])

    var uiState: DetailNotulensiUiState by mutableStateOf(DetailNotulensiUiState.Loading)
        private set

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            uiState = DetailNotulensiUiState.Loading
            val item = repository.getNotulensiById(notulensiId)
            uiState = if (item != null) {
                DetailNotulensiUiState.Success(item)
            } else {
                DetailNotulensiUiState.Error("Data notulensi tidak ditemukan")
            }
        }
    }

    fun deleteNotulensi(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteNotulensi(notulensiId)
                .onSuccess {
                    OrgDataRepository.notulensiList.removeAll { it.id == notulensiId }
                    onSuccess()
                }
                .onFailure { err ->
                    uiState = DetailNotulensiUiState.Error(err.message ?: "Gagal menghapus notulensi")
                }
        }
    }
}
