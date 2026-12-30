package com.example.orgmanager.modeldata

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(
        val divisions: List<Divisi> = emptyList(),
        val users: List<User>,
        val announcements: List<Announcement>,
        val events: List<Event>,
        val notulensiList: List<NotulensiRapat>,
        val iuranList: List<IuranKas>,
        val perizinanList: List<PerizinanChat>,
        val absensiList: List<AbsensiDivisi>
    ) : DashboardUiState
    data class Error(val message: String, val isUnauthorized: Boolean = false) : DashboardUiState
}

sealed interface DetailNotulensiUiState {
    data object Loading : DetailNotulensiUiState
    data class Success(val notulensi: NotulensiRapat) : DetailNotulensiUiState
    data class Error(val message: String) : DetailNotulensiUiState
}

data class KegiatanForm(
    val title: String = "",
    val date: String = "28 Nov 2026",
    val location: String = "Ruang Rapat Utama",
    val status: String = "Direncanakan"
)

data class FormKegiatanUiState(
    val form: KegiatanForm = KegiatanForm(),
    val isEntryValid: Boolean = false,
    val validationMessage: String? = null,
    val isSubmitting: Boolean = false,
    val isInitialLoading: Boolean = false,
    val loadError: String? = null,
    val submitError: String? = null
)
