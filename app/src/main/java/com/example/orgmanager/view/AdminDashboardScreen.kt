package com.example.orgmanager.view

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import java.io.File
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.orgmanager.ui.theme.SinergiGradients
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.orgmanager.modeldata.Announcement
import com.example.orgmanager.modeldata.CreateDivisiRequest
import com.example.orgmanager.modeldata.CreateIuranRequest
import com.example.orgmanager.modeldata.CreateNotulensiRequest
import com.example.orgmanager.modeldata.CreatePerizinanRequest
import com.example.orgmanager.modeldata.CreateUserAdminRequest
import com.example.orgmanager.modeldata.DashboardUiState
import com.example.orgmanager.modeldata.Divisi
import com.example.orgmanager.modeldata.IuranKas
import com.example.orgmanager.modeldata.NotulensiRapat
import com.example.orgmanager.modeldata.OrgDataRepository
import com.example.orgmanager.modeldata.UpdateProfileRequest
import com.example.orgmanager.repositori.LocalFileStorage
import com.example.orgmanager.ui.theme.IndigoPrimary
import com.example.orgmanager.ui.theme.SkyAccent
import com.example.orgmanager.viewmodel.DashboardViewModel
import com.example.orgmanager.viewmodel.PenyediaViewModel

private data class PendingDelete(
    val title: String,
    val message: String,
    val onConfirm: () -> Unit
)

@Composable
fun AdminDashboardScreen(
    needRefresh: Boolean = false,
    onRefreshConsumed: () -> Unit = {},
    onNavigateToEntryKegiatan: () -> Unit = {},
    onNavigateToEditKegiatan: (String) -> Unit = {},
    onNavigateToDetailNotulensi: (String) -> Unit = {},
    onLogout: () -> Unit,
    dashboardViewModel: DashboardViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState = dashboardViewModel.dashboardUiState

    LaunchedEffect(needRefresh) {
        if (needRefresh) {
            dashboardViewModel.syncFromServer()
            onRefreshConsumed()
        }
    }

    LaunchedEffect(dashboardViewModel.actionMessage) {
        val msg = dashboardViewModel.actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            dashboardViewModel.clearActionMessage()
        }
    }

    val searchQuery = dashboardViewModel.searchQuery
    var selectedDivFilter by remember { mutableStateOf("Semua") }
    var selectedAbsensiDivFilter by remember { mutableStateOf("Semua") }
    var selectedEventFilter by remember { mutableStateOf("Semua") }
    var selectedAnnouncementFilter by remember { mutableStateOf("Semua") }

    val availableDivisions = listOf(
        "Semua",
        "Ketua & BPH",
        "Divisi Kominfo",
        "Divisi PSDM",
        "Divisi Hubungan Masyarakat",
        "Divisi Dana Usaha",
        "Divisi Minat & Bakat"
    )

    var showAddAnnouncementDialog by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<Announcement?>(null) }

    var showAddNotulensiDialog by remember { mutableStateOf(false) }
    var editingNotulensi by remember { mutableStateOf<NotulensiRapat?>(null) }

    var showAddIuranDialog by remember { mutableStateOf(false) }
    var editingIuran by remember { mutableStateOf<IuranKas?>(null) }

    var showDivisiDialog by remember { mutableStateOf(false) }
    var editingDivisi by remember { mutableStateOf<Divisi?>(null) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    var showChatPerizinanDialog by remember { mutableStateOf(false) }
    var showAbsensiDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PendingDelete?>(null) }
    var previewLocalFile by remember { mutableStateOf<File?>(null) }

    val adminUser = OrgDataRepository.currentUser ?: OrgDataRepository.users.first()
    val context = LocalContext.current
    val semantic = rememberSinergiSemanticColors()

    var selectedLocalPath by remember { mutableStateOf<String?>(null) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            var name: String? = null
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        name = cursor.getString(nameIndex)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            val finalName = name ?: uri.lastPathSegment ?: "Notulensi_Rapat.pdf"
            val copiedPath = LocalFileStorage.copyUriToLocalFile(context, uri, finalName)
            selectedLocalPath = copiedPath ?: uri.toString()
            selectedFileName = finalName
            Toast.makeText(context, "Disimpan lokal: $finalName", Toast.LENGTH_SHORT).show()
        }
    }

    previewLocalFile?.let { file ->
        LocalFilePreviewDialog(
            file = file,
            onDismiss = { previewLocalFile = null }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(target.title) },
            text = { Text(target.message) },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDelete = null
                        target.onConfirm()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari Akun") },
            text = { Text("Apakah Anda yakin ingin logout dari SINERGI?") },
            confirmButton = {
                SinergiGlossyButton(
                    onClick = {
                        showLogoutDialog = false
                        dashboardViewModel.logout()
                        onLogout()
                    },
                    gradientColors = SinergiGradients.PrimaryButton,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Logout",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            SinergiTopBar(
                title = "Dashboard Pengurus",
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = { dashboardViewModel.syncFromServer() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            when (selectedTab) {
                0 -> SinergiGlossyFab(
                    onClick = onNavigateToEntryKegiatan,
                    gradientColors = SinergiGradients.PrimaryButton
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Kegiatan", tint = Color.White)
                }
                1 -> SinergiGlossyFab(
                    onClick = {
                        editingNotulensi = null
                        selectedLocalPath = null
                        selectedFileName = null
                        showAddNotulensiDialog = true
                    },
                    gradientColors = SinergiGradients.VioletPink
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Upload Notulensi", tint = Color.White)
                }
                2 -> SinergiGlossyFab(
                    onClick = {
                        editingIuran = null
                        showAddIuranDialog = true
                    },
                    gradientColors = SinergiGradients.EmeraldTeal
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Catat Kas", tint = Color.White)
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                    label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Description, contentDescription = "Notulensi") },
                    label = { Text("Notulensi") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Kas") },
                    label = { Text("Kas") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Group, contentDescription = "Anggota") },
                    label = { Text("Anggota") }
                )
            }
        }
    ) { innerPadding ->
        SinergiGradientBackground(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
            if (dashboardViewModel.isSyncing && uiState is DashboardUiState.Success) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when (uiState) {
                is DashboardUiState.Loading -> LoadingScreenState()
                is DashboardUiState.Error -> ErrorScreenState(
                    message = uiState.message,
                    onRetry = dashboardViewModel::syncFromServer
                )
                is DashboardUiState.Success -> {
                    val announcementList = uiState.announcements.filter {
                        val matchQuery = searchQuery.isBlank() ||
                            it.title.contains(searchQuery, ignoreCase = true) ||
                            it.content.contains(searchQuery, ignoreCase = true) ||
                            it.kategori.contains(searchQuery, ignoreCase = true)
                        val matchPrio = selectedAnnouncementFilter == "Semua" ||
                            it.prioritas.equals(selectedAnnouncementFilter, ignoreCase = true)
                        matchQuery && matchPrio
                    }
                    val eventList = uiState.events.filter {
                        val matchQuery = searchQuery.isBlank() ||
                            it.title.contains(searchQuery, ignoreCase = true) ||
                            it.location.contains(searchQuery, ignoreCase = true) ||
                            it.status.contains(searchQuery, ignoreCase = true)
                        val matchStatusTab = when (selectedEventFilter) {
                            "Mendatang" -> it.status.equals("Direncanakan", ignoreCase = true) ||
                                it.status.equals("Berlangsung", ignoreCase = true)
                            "Riwayat Selesai" -> it.status.equals("Selesai", ignoreCase = true) ||
                                it.status.equals("Dibatalkan", ignoreCase = true)
                            else -> true
                        }
                        matchQuery && matchStatusTab
                    }
                    val notulensiList = uiState.notulensiList.filter {
                        searchQuery.isBlank() ||
                            it.judulRapat.contains(searchQuery, ignoreCase = true) ||
                            it.isiNotulensi.contains(searchQuery, ignoreCase = true) ||
                            it.divisionName.contains(searchQuery, ignoreCase = true)
                    }
                    val iuranList = uiState.iuranList.filter {
                        searchQuery.isBlank() ||
                            it.namaAnggota.contains(searchQuery, ignoreCase = true) ||
                            it.nim.contains(searchQuery, ignoreCase = true) ||
                            it.divisionName.contains(searchQuery, ignoreCase = true)
                    }
                    val divisionList = uiState.divisions.filter {
                        searchQuery.isBlank() ||
                            it.namaDivisi.contains(searchQuery, ignoreCase = true) ||
                            it.koordinator.contains(searchQuery, ignoreCase = true) ||
                            it.deskripsi.contains(searchQuery, ignoreCase = true)
                    }
                    val userList = uiState.users.filter {
                        searchQuery.isBlank() ||
                            it.name.contains(searchQuery, ignoreCase = true) ||
                            it.nim.contains(searchQuery, ignoreCase = true) ||
                            it.divisionName.contains(searchQuery, ignoreCase = true)
                    }
                    val perizinanList = uiState.perizinanList
                    val absensiList = uiState.absensiList
                    val totalKasLunas = uiState.iuranList.filter { it.status == "LUNAS" }.sumOf { it.jumlahIuran }
                    val countHadirAll = absensiList.count { it.statusKehadiran == "HADIR" }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = dashboardViewModel::onSearchQueryChange,
                        placeholder = { Text("Cari data pengumuman, kegiatan, notulensi, kas, anggota...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { dashboardViewModel.onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )

                    when (selectedTab) {
                        0 -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    SinergiGlossyHeroCard(
                                        gradientColors = SinergiGradients.HeroBanner
                                    ) {
                                        Text(
                                            text = "Halo, ${adminUser.name}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${adminUser.divisionName} • ${FormatUtils.formatRupiah(totalKasLunas)} Kas Terkumpul",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            SummaryChip(label = "Anggota: ${uiState.users.size}", modifier = Modifier.weight(1f))
                                            SummaryChip(label = "Hadir: $countHadirAll/${absensiList.size}", modifier = Modifier.weight(1f))
                                            SummaryChip(label = "Izin: ${perizinanList.size}", modifier = Modifier.weight(1f))
                                        }
                                    }
                                }

                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        SinergiGlossyButton(
                                            onClick = { showAbsensiDialog = true },
                                            gradientColors = SinergiGradients.PrimaryButton,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Text(
                                                text = "Kelola Presensi",
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                        SinergiGlossyOutlinedButton(
                                            onClick = { showChatPerizinanDialog = true },
                                            borderColors = SinergiGradients.VioletPink,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Text("Perizinan (${perizinanList.size})", fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SinergiSectionHeader(
                                        title = "Pengumuman Resmi",
                                        subtitle = "${announcementList.size} pengumuman",
                                        actionText = "+ Tambah",
                                        onActionClick = {
                                            editingAnnouncement = null
                                            showAddAnnouncementDialog = true
                                        }
                                    )
                                }

                                item {
                                    SinergiPillChipRow(
                                        options = listOf("Semua", "Urgent", "Penting", "Info"),
                                        selectedOption = selectedAnnouncementFilter,
                                        onSelect = { selectedAnnouncementFilter = it }
                                    )
                                }

                                if (announcementList.isEmpty()) {
                                    item {
                                        Text(
                                            text = "Pengumuman tidak ditemukan",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                    }
                                }

                                items(announcementList) { item ->
                                    val (prioBg, prioFg) = when (item.prioritas.lowercase()) {
                                        "urgent" -> semantic.errorBg to semantic.errorText
                                        "penting" -> semantic.warningBg to semantic.warningText
                                        else -> semantic.infoBg to semantic.infoText
                                    }
                                    SinergiGlossyCard(
                                        accentGradient = SinergiGradients.AmberRose
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = item.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                SinergiStatusBadge(
                                                    text = item.prioritas,
                                                    bgColor = prioBg,
                                                    textColor = prioFg
                                                )
                                            }
                                            Text(
                                                text = item.content,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${item.kategori} • ${item.date}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Row {
                                                    IconButton(
                                                        onClick = {
                                                            editingAnnouncement = item
                                                            showAddAnnouncementDialog = true
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Edit,
                                                            contentDescription = "Edit Pengumuman",
                                                            tint = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            pendingDelete = PendingDelete(
                                                                title = "Hapus Pengumuman",
                                                                message = "Yakin ingin menghapus pengumuman \"${item.title}\"?",
                                                                onConfirm = { dashboardViewModel.deleteAnnouncement(item.id) }
                                                            )
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Delete,
                                                            contentDescription = "Hapus Pengumuman",
                                                            tint = MaterialTheme.colorScheme.error
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SinergiSectionHeader(
                                        title = "Agenda Kegiatan",
                                        subtitle = "${eventList.size} agenda",
                                        actionText = "+ Tambah",
                                        onActionClick = onNavigateToEntryKegiatan
                                    )
                                }

                                item {
                                    SinergiPillChipRow(
                                        options = listOf("Semua", "Mendatang", "Riwayat Selesai"),
                                        selectedOption = selectedEventFilter,
                                        onSelect = { selectedEventFilter = it }
                                    )
                                }

                                item {
                                    SinergiGlossyOutlinedButton(
                                        onClick = {
                                            try {
                                                val savedPdf = LocalFileStorage.exportLaporanKegiatanPdf(
                                                    context = context,
                                                    events = uiState.events,
                                                    absensiList = uiState.absensiList
                                                )
                                                previewLocalFile = savedPdf
                                                Toast.makeText(
                                                    context,
                                                    "PDF disimpan: ${savedPdf.name}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } catch (_: Exception) {
                                                Toast.makeText(
                                                    context,
                                                    "Gagal menyimpan berkas PDF, periksa kapasitas penyimpanan",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        borderColors = SinergiGradients.EmeraldTeal,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Download,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ekspor Laporan Kegiatan & Presensi (PDF)", fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                if (eventList.isEmpty()) {
                                    item {
                                        Text(
                                            text = "Tidak ada kegiatan yang sesuai kriteria pencarian",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                    }
                                }

                                items(eventList) { ev ->
                                    val (evBg, evFg) = when (ev.status.lowercase()) {
                                        "berlangsung" -> semantic.warningBg to semantic.warningText
                                        "selesai" -> semantic.successBg to semantic.successText
                                        "dibatalkan" -> semantic.errorBg to semantic.errorText
                                        else -> semantic.infoBg to semantic.infoText
                                    }
                                    SinergiGlossyCard(
                                        accentGradient = SinergiGradients.EmeraldTeal
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                SinergiStatusBadge(
                                                    text = ev.status.ifBlank { "Direncanakan" },
                                                    bgColor = evBg,
                                                    textColor = evFg
                                                )
                                                Text(
                                                    text = ev.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.CalendarToday,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = ev.date,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.LocationOn,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = ev.location,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Row {
                                                IconButton(onClick = { onNavigateToEditKegiatan(ev.id) }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Edit,
                                                        contentDescription = "Edit Kegiatan",
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        pendingDelete = PendingDelete(
                                                            title = "Hapus Agenda Kegiatan",
                                                            message = "Yakin ingin menghapus kegiatan \"${ev.title}\"?",
                                                            onConfirm = { dashboardViewModel.deleteEvent(ev.id) }
                                                        )
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Hapus Kegiatan",
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            val filteredNotulensi = if (selectedDivFilter == "Semua") {
                                notulensiList
                            } else {
                                notulensiList.filter { it.divisionName.contains(selectedDivFilter, ignoreCase = true) }
                            }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    SinergiSectionHeader(
                                        title = "Arsip Notulensi Rapat",
                                        subtitle = "Tap kartu untuk detail atau tekan + Upload PDF",
                                        actionText = "+ Upload PDF",
                                        onActionClick = {
                                            editingNotulensi = null
                                            selectedLocalPath = null
                                            selectedFileName = null
                                            showAddNotulensiDialog = true
                                        }
                                    )
                                }

                                item {
                                    SinergiPillChipRow(
                                        options = availableDivisions,
                                        selectedOption = selectedDivFilter,
                                        onSelect = { selectedDivFilter = it }
                                    )
                                }

                                if (filteredNotulensi.isEmpty()) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(32.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Belum ada notulensi rapat untuk divisi ini.",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else {
                                    items(filteredNotulensi) { n ->
                                        SinergiGlossyCard(
                                            accentGradient = SinergiGradients.VioletPink,
                                            onClick = { onNavigateToDetailNotulensi(n.id) }
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    SinergiStatusBadge(
                                                        text = n.divisionName,
                                                        bgColor = semantic.infoBg,
                                                        textColor = semantic.infoText
                                                    )
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = n.tanggal,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        IconButton(
                                                            onClick = {
                                                                editingNotulensi = n
                                                                selectedLocalPath = n.fileUri
                                                                selectedFileName = n.namaFileLampiran
                                                                showAddNotulensiDialog = true
                                                            }
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Edit,
                                                                contentDescription = "Edit Notulensi",
                                                                tint = MaterialTheme.colorScheme.primary
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                pendingDelete = PendingDelete(
                                                                    title = "Hapus Notulensi",
                                                                    message = "Yakin ingin menghapus notulensi \"${n.judulRapat}\"?",
                                                                    onConfirm = { dashboardViewModel.deleteNotulensi(n.id) }
                                                                )
                                                            }
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Delete,
                                                                contentDescription = "Hapus Notulensi",
                                                                tint = MaterialTheme.colorScheme.error
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = n.judulRapat,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = n.isiNotulensi,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            previewLocalFile = LocalFileStorage.resolveOrGenerateNotulensiFile(context, n)
                                                        },
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(44.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.AttachFile,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = n.namaFileLampiran,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            val saved = LocalFileStorage.saveNotulensiPdfLocally(context, n)
                                                            previewLocalFile = saved
                                                            Toast.makeText(context, "PDF disimpan lokal: ${saved.name}", Toast.LENGTH_SHORT).show()
                                                        },
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier.height(44.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Download,
                                                            contentDescription = "Simpan Lokal",
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            val isSpecificDivision = selectedDivFilter != "Semua"
                            val currentDivisionItems = if (isSpecificDivision) {
                                iuranList.filter {
                                    it.divisionName.contains(selectedDivFilter, ignoreCase = true) ||
                                        selectedDivFilter.contains(it.divisionName, ignoreCase = true)
                                }
                            } else {
                                iuranList
                            }

                            val divTotalLunas = currentDivisionItems.filter { it.status == "LUNAS" }.sumOf { it.jumlahIuran }
                            val divTotalTunggakan = currentDivisionItems.filter { it.status != "LUNAS" }.sumOf { it.jumlahIuran }
                            val divLunasCount = currentDivisionItems.count { it.status == "LUNAS" }
                            val divTotalCount = currentDivisionItems.size
                            val divPercent = if (divTotalCount > 0) (divLunasCount.toFloat() / divTotalCount.toFloat()).coerceIn(0f, 1f) else 0f

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    SinergiSectionHeader(
                                        title = "Buku Kas Organisasi",
                                        subtitle = "Rekap iuran per divisi"
                                    )
                                }

                                item {
                                    SinergiPillChipRow(
                                        options = availableDivisions,
                                        selectedOption = selectedDivFilter,
                                        onSelect = { selectedDivFilter = it },
                                        labelMapper = { if (it == "Semua") "Semua Divisi" else it }
                                    )
                                }

                                item {
                                    SinergiGlossyHeroCard(
                                        gradientColors = SinergiGradients.EmeraldTeal
                                    ) {
                                        Text(
                                            text = if (isSpecificDivision) selectedDivFilter else "Total Kas Seluruh Divisi",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = FormatUtils.formatRupiah(divTotalLunas),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        LinearProgressIndicator(
                                            progress = { divPercent },
                                            color = Color.White,
                                            trackColor = Color.White.copy(alpha = 0.28f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "$divLunasCount/$divTotalCount anggota lunas",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Tunggakan: ${FormatUtils.formatRupiah(divTotalTunggakan)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.9f)
                                            )
                                        }
                                    }
                                }

                                if (currentDivisionItems.isEmpty()) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(32.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "Belum ada catatan iuran untuk divisi ini.",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else {
                                    items(currentDivisionItems) { item ->
                                        IuranItemCard(
                                            item = item,
                                            onMarkPaid = {
                                                dashboardViewModel.markIuranLunas(item.id, "23 Nov 2026")
                                            },
                                            onEdit = {
                                                editingIuran = item
                                                showAddIuranDialog = true
                                            },
                                            onDelete = {
                                                pendingDelete = PendingDelete(
                                                    title = "Hapus Data Iuran",
                                                    message = "Yakin ingin menghapus data kas \"${item.namaAnggota}\" (${item.bulan})?",
                                                    onConfirm = { dashboardViewModel.deleteIuran(item.id) }
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        3 -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    SinergiGlossyOutlinedButton(
                                        onClick = { showEditProfileDialog = true },
                                        borderColors = SinergiGradients.BrandHeader,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Edit Profil Saya (${adminUser.name})", fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SinergiSectionHeader(
                                        title = "Struktur Divisi Organisasi",
                                        subtitle = "${divisionList.size} divisi aktif",
                                        actionText = "+ Tambah",
                                        onActionClick = {
                                            editingDivisi = null
                                            showDivisiDialog = true
                                        }
                                    )
                                }

                                items(divisionList) { div ->
                                    SinergiGlossyCard(
                                        accentGradient = SinergiGradients.VioletPink
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = div.namaDivisi,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Koordinator: ${div.koordinator} • Kuota: ${div.kuota}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                if (div.deskripsi.isNotBlank()) {
                                                    Text(
                                                        text = div.deskripsi,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        editingDivisi = div
                                                        showDivisiDialog = true
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Edit,
                                                        contentDescription = "Edit Divisi",
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        pendingDelete = PendingDelete(
                                                            title = "Hapus Divisi",
                                                            message = "Yakin ingin menghapus divisi \"${div.namaDivisi}\"? Akun anggota tetap aman.",
                                                            onConfirm = { dashboardViewModel.deleteDivisi(div.id) }
                                                        )
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Hapus Divisi",
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    SinergiSectionHeader(
                                        title = "Direktori Anggota & Pengurus",
                                        subtitle = "${userList.size} orang terdaftar",
                                        actionText = "+ Tambah",
                                        onActionClick = { showAddMemberDialog = true }
                                    )
                                }

                                if (userList.isEmpty()) {
                                    item {
                                        Text(
                                            text = "Anggota tidak ditemukan.",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                } else {
                                    items(userList) { u ->
                                        val isAdmin = u.role == "ADMIN"
                                        SinergiGlossyCard(
                                            accentGradient = if (isAdmin) SinergiGradients.BrandHeader else SinergiGradients.EmeraldTeal
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(44.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                Brush.linearGradient(
                                                                    if (isAdmin) SinergiGradients.VioletPink else SinergiGradients.EmeraldTeal
                                                                )
                                                            )
                                                            .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = FormatUtils.getInitials(u.name),
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 14.sp,
                                                            color = Color.White
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(
                                                            text = u.name,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = "NIM ${u.nim} • ${u.divisionName}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        Text(
                                                            text = "WA: ${u.noTelepon.ifBlank { "-" }} • ${u.email.ifBlank { "-" }}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }

                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    SinergiStatusBadge(
                                                        text = if (isAdmin) "Pengurus" else "Anggota",
                                                        bgColor = if (isAdmin) semantic.infoBg else MaterialTheme.colorScheme.surfaceVariant,
                                                        textColor = if (isAdmin) semantic.infoText else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    if (u.id != adminUser.id) {
                                                        IconButton(
                                                            onClick = {
                                                                pendingDelete = PendingDelete(
                                                                    title = "Hapus Anggota",
                                                                    message = "Yakin ingin menghapus akun \"${u.name}\" (NIM ${u.nim})?",
                                                                    onConfirm = { dashboardViewModel.deleteMember(u.id) }
                                                                )
                                                            }
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Delete,
                                                                contentDescription = "Hapus Anggota",
                                                                tint = MaterialTheme.colorScheme.error
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }

    if (showChatPerizinanDialog) {
        var inputAgenda by remember { mutableStateOf("Rapat Evaluasi Program Kerja") }
        var inputTanggal by remember { mutableStateOf("23 Nov 2026") }
        var inputJam by remember { mutableStateOf("16:00 WIB") }
        var inputAlasan by remember { mutableStateOf("") }
        var inputTipe by remember { mutableStateOf("Izin Kuliah") }
        val perizinanList = dashboardViewModel.perizinanList

        AlertDialog(
            onDismissRequest = { showChatPerizinanDialog = false },
            title = { Text("Perizinan Kehadiran") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (perizinanList.isEmpty()) {
                        Text(
                            text = "Belum ada perizinan yang masuk.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        perizinanList.forEach { p ->
                            val isApproved = p.status == "Disetujui"
                            val isRejected = p.status == "Ditolak"
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = p.senderName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(
                                                text = "${p.divisionName} • ${p.tanggal} (${p.jam})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        SinergiStatusBadge(
                                            text = p.status,
                                            bgColor = when {
                                                isApproved -> semantic.successBg
                                                isRejected -> semantic.errorBg
                                                else -> semantic.warningBg
                                            },
                                            textColor = when {
                                                isApproved -> semantic.successText
                                                isRejected -> semantic.errorText
                                                else -> semantic.warningText
                                            }
                                        )
                                    }
                                    Text(text = "\"${p.alasan}\"", style = MaterialTheme.typography.bodySmall)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (!isApproved) {
                                            Button(
                                                onClick = { dashboardViewModel.updatePerizinanStatus(p.id, "Disetujui") },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                            ) {
                                                Text("Setujui", fontSize = 12.sp)
                                            }
                                        }
                                        if (!isRejected) {
                                            OutlinedButton(
                                                onClick = { dashboardViewModel.updatePerizinanStatus(p.id, "Ditolak") },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                border = BorderStroke(1.dp, semantic.warningText.copy(alpha = 0.6f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                            ) {
                                                Text("Tolak", fontSize = 12.sp, color = semantic.warningText)
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                pendingDelete = PendingDelete(
                                                    title = "Hapus Perizinan",
                                                    message = "Yakin ingin menghapus data izin dari \"${p.senderName}\"?",
                                                    onConfirm = { dashboardViewModel.deletePerizinan(p.id) }
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                        ) {
                                            Text(
                                                text = "Hapus",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.error,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Catat Izin Baru", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)

                    OutlinedTextField(
                        value = inputAgenda,
                        onValueChange = { inputAgenda = it },
                        label = { Text("Agenda") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SinergiDatePickerField(
                            value = inputTanggal,
                            onDateSelected = { inputTanggal = it },
                            label = "Tanggal",
                            modifier = Modifier.weight(1.15f)
                        )
                        OutlinedTextField(
                            value = inputJam,
                            onValueChange = { inputJam = it },
                            label = { Text("Jam") },
                            singleLine = true,
                            modifier = Modifier.weight(0.85f)
                        )
                    }

                    OutlinedTextField(
                        value = inputAlasan,
                        onValueChange = { inputAlasan = it.take(255) },
                        label = { Text("Alasan") },
                        supportingText = { Text("${inputAlasan.length}/255 karakter") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (inputAgenda.isNotBlank() && inputTanggal.isNotBlank() && inputJam.isNotBlank() && inputAlasan.isNotBlank()) {
                                dashboardViewModel.addPerizinan(
                                    CreatePerizinanRequest(
                                        senderName = adminUser.name,
                                        senderNim = adminUser.nim,
                                        divisionName = adminUser.divisionName,
                                        tanggal = inputTanggal.trim(),
                                        jam = inputJam.trim(),
                                        agenda = inputAgenda.trim(),
                                        alasan = inputAlasan.trim(),
                                        tipeIzin = inputTipe,
                                        status = "Disetujui",
                                        waktuKirim = "16:20 WIB"
                                    )
                                ) {
                                    inputAlasan = ""
                                }
                            } else {
                                Toast.makeText(context, "Agenda, tanggal, jam, dan alasan izin wajib diisi", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Kirim Izin")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChatPerizinanDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    if (showAbsensiDialog) {
        val absensiList = dashboardViewModel.absensiList
        AlertDialog(
            onDismissRequest = { showAbsensiDialog = false },
            title = { Text("Presensi Divisi") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SinergiPillChipRow(
                        options = availableDivisions,
                        selectedOption = selectedAbsensiDivFilter,
                        onSelect = { selectedAbsensiDivFilter = it },
                        labelMapper = { if (it == "Semua") "Semua Divisi" else it }
                    )

                    val filtered = if (selectedAbsensiDivFilter == "Semua") {
                        absensiList
                    } else {
                        absensiList.filter { it.divisionName.contains(selectedAbsensiDivFilter, ignoreCase = true) }
                    }

                    filtered.forEach { abs ->
                        val (statusBg, statusFg) = when (abs.statusKehadiran) {
                            "HADIR" -> semantic.successBg to semantic.successText
                            "IZIN" -> semantic.warningBg to semantic.warningText
                            "SAKIT" -> semantic.orangeBg to semantic.orangeText
                            else -> semantic.errorBg to semantic.errorText
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = abs.namaAnggota, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(
                                            text = "${abs.divisionName} • ${abs.jamPresensi}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        SinergiStatusBadge(
                                            text = abs.statusKehadiran,
                                            bgColor = statusBg,
                                            textColor = statusFg
                                        )
                                        IconButton(
                                            onClick = {
                                                pendingDelete = PendingDelete(
                                                    title = "Hapus Presensi",
                                                    message = "Yakin ingin menghapus rekaman presensi \"${abs.namaAnggota}\"?",
                                                    onConfirm = { dashboardViewModel.deletePresensi(abs.id) }
                                                )
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus Presensi",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("HADIR", "IZIN", "SAKIT", "ALPHA").forEach { st ->
                                        FilterChip(
                                            selected = abs.statusKehadiran == st,
                                            onClick = {
                                                val jam = if (st == "HADIR") "16:15 WIB" else if (st == "ALPHA") "-" else "16:00 WIB"
                                                dashboardViewModel.updatePresensiStatus(abs.id, st, jam)
                                            },
                                            label = { Text(st, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAbsensiDialog = false }) {
                    Text("Selesai")
                }
            }
        )
    }

    if (showAddAnnouncementDialog) {
        val currentEdit = editingAnnouncement
        var newTitle by remember(currentEdit) { mutableStateOf(currentEdit?.title ?: "") }
        var newContent by remember(currentEdit) { mutableStateOf(currentEdit?.content ?: "") }
        var newDate by remember(currentEdit) { mutableStateOf(currentEdit?.date ?: "23 Nov 2026") }
        var newKategori by remember(currentEdit) { mutableStateOf(currentEdit?.kategori ?: "Umum") }
        var newPrioritas by remember(currentEdit) { mutableStateOf(currentEdit?.prioritas ?: "Info") }

        AlertDialog(
            onDismissRequest = { showAddAnnouncementDialog = false },
            title = { Text(if (currentEdit == null) "Buat Pengumuman" else "Edit Pengumuman") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Judul") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newContent,
                        onValueChange = { newContent = it },
                        label = { Text("Isi Pengumuman") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    Text("Kategori", style = MaterialTheme.typography.labelLarge)
                    SinergiPillChipRow(
                        options = listOf("Rapat", "Administrasi", "Acara", "Umum"),
                        selectedOption = newKategori,
                        onSelect = { newKategori = it }
                    )
                    Text("Prioritas Urgensi", style = MaterialTheme.typography.labelLarge)
                    SinergiPillChipRow(
                        options = listOf("Urgent", "Penting", "Info"),
                        selectedOption = newPrioritas,
                        onSelect = { newPrioritas = it }
                    )
                    SinergiDatePickerField(
                        value = newDate,
                        onDateSelected = { newDate = it },
                        label = "Tanggal",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotBlank() && newContent.isNotBlank()) {
                            if (currentEdit == null) {
                                dashboardViewModel.addAnnouncement(
                                    title = newTitle.trim(),
                                    content = newContent.trim(),
                                    date = newDate.trim(),
                                    kategori = newKategori,
                                    prioritas = newPrioritas
                                )
                            } else {
                                dashboardViewModel.updateAnnouncement(
                                    id = currentEdit.id,
                                    title = newTitle.trim(),
                                    content = newContent.trim(),
                                    date = newDate.trim(),
                                    kategori = newKategori,
                                    prioritas = newPrioritas
                                )
                            }
                            showAddAnnouncementDialog = false
                        }
                    }
                ) {
                    Text(if (currentEdit == null) "Publikasikan" else "Simpan Perubahan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAnnouncementDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showAddNotulensiDialog) {
        val currentEdit = editingNotulensi
        var judulRapatInput by remember(currentEdit) { mutableStateOf(currentEdit?.judulRapat ?: "") }
        var divisiInput by remember(currentEdit) {
            mutableStateOf(
                currentEdit?.divisionName ?: if (selectedDivFilter != "Semua") selectedDivFilter else availableDivisions[1]
            )
        }
        var isiNotulensiInput by remember(currentEdit) { mutableStateOf(currentEdit?.isiNotulensi ?: "") }
        var tanggalInput by remember(currentEdit) { mutableStateOf(currentEdit?.tanggal ?: "23 Nov 2026") }
        var customFileName by remember(currentEdit) { mutableStateOf(currentEdit?.namaFileLampiran ?: "") }

        AlertDialog(
            onDismissRequest = {
                showAddNotulensiDialog = false
                selectedLocalPath = null
                selectedFileName = null
            },
            title = { Text(if (currentEdit == null) "Upload Notulensi Rapat" else "Edit Notulensi Rapat") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = judulRapatInput,
                        onValueChange = { judulRapatInput = it },
                        label = { Text("Topik Rapat") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Divisi", style = MaterialTheme.typography.labelLarge)
                    SinergiPillChipRow(
                        options = availableDivisions.drop(1),
                        selectedOption = divisiInput,
                        onSelect = { divisiInput = it }
                    )

                    SinergiDatePickerField(
                        value = tanggalInput,
                        onDateSelected = { tanggalInput = it },
                        label = "Tanggal",
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = isiNotulensiInput,
                        onValueChange = { isiNotulensiInput = it },
                        label = { Text("Ringkasan Pembahasan") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    OutlinedButton(
                        onClick = { filePickerLauncher.launch("*/*") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = selectedFileName ?: "Pilih File PDF Notulensi",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!selectedLocalPath.isNullOrBlank()) {
                        Text(
                            text = "File PDF/dokumen siap diunggah & tersimpan lokal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedTextField(
                        value = if (customFileName.isNotBlank()) customFileName else (selectedFileName ?: "Notulensi_${divisiInput.replace(" ", "_")}.pdf"),
                        onValueChange = { customFileName = it },
                        label = { Text("Nama Berkas Lampiran") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (judulRapatInput.isNotBlank() && isiNotulensiInput.isNotBlank()) {
                            val finalAttachmentName = when {
                                customFileName.isNotBlank() -> customFileName.trim()
                                selectedFileName != null -> selectedFileName!!
                                else -> "Notulensi_${divisiInput.replace(" ", "_")}.pdf"
                            }

                            val req = CreateNotulensiRequest(
                                judulRapat = judulRapatInput.trim(),
                                divisionName = divisiInput,
                                tanggal = tanggalInput.trim(),
                                isiNotulensi = isiNotulensiInput.trim(),
                                namaSekretaris = "Sekretaris $divisiInput",
                                namaFileLampiran = finalAttachmentName,
                                fileUri = selectedLocalPath
                            )
                            if (currentEdit == null) {
                                dashboardViewModel.addNotulensi(req)
                            } else {
                                dashboardViewModel.updateNotulensi(currentEdit.id, req)
                            }
                            selectedLocalPath = null
                            selectedFileName = null
                            showAddNotulensiDialog = false
                        } else {
                            Toast.makeText(context, "Topik dan ringkasan wajib diisi", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(if (currentEdit == null) "Simpan" else "Simpan Perubahan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddNotulensiDialog = false
                        selectedLocalPath = null
                        selectedFileName = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    if (showAddIuranDialog) {
        val currentEdit = editingIuran
        var namaAnggotaInput by remember(currentEdit) { mutableStateOf(currentEdit?.namaAnggota ?: "") }
        var nimAnggotaInput by remember(currentEdit) { mutableStateOf(currentEdit?.nim ?: "") }
        var divisiInput by remember(currentEdit) {
            mutableStateOf(
                currentEdit?.divisionName ?: if (selectedDivFilter != "Semua") selectedDivFilter else availableDivisions[1]
            )
        }
        var nominalInput by remember(currentEdit) { mutableStateOf(currentEdit?.jumlahIuran?.toString() ?: "20000") }
        var bulanInput by remember(currentEdit) { mutableStateOf(currentEdit?.bulan ?: "November 2026") }
        var statusLunas by remember(currentEdit) { mutableStateOf(currentEdit == null || currentEdit.status == "LUNAS") }

        AlertDialog(
            onDismissRequest = { showAddIuranDialog = false },
            title = { Text(if (currentEdit == null) "Catat Iuran Kas" else "Edit Iuran Kas") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = namaAnggotaInput,
                        onValueChange = { namaAnggotaInput = it },
                        label = { Text("Nama Anggota") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nimAnggotaInput,
                        onValueChange = { nimAnggotaInput = it },
                        label = { Text("NIM") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Divisi", style = MaterialTheme.typography.labelLarge)
                    SinergiPillChipRow(
                        options = availableDivisions.drop(1),
                        selectedOption = divisiInput,
                        onSelect = { divisiInput = it }
                    )
                    OutlinedTextField(
                        value = nominalInput,
                        onValueChange = { nominalInput = it },
                        label = { Text("Nominal (Rp)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bulanInput,
                        onValueChange = { bulanInput = it },
                        label = { Text("Periode Bulan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = statusLunas,
                            onClick = { statusLunas = true },
                            label = { Text("Lunas") }
                        )
                        FilterChip(
                            selected = !statusLunas,
                            onClick = { statusLunas = false },
                            label = { Text("Belum Lunas") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (namaAnggotaInput.isNotBlank()) {
                            val req = CreateIuranRequest(
                                namaAnggota = namaAnggotaInput.trim(),
                                nim = nimAnggotaInput.trim(),
                                divisionName = divisiInput,
                                jumlahIuran = nominalInput.toLongOrNull() ?: 20000L,
                                bulan = bulanInput.trim(),
                                tanggalBayar = if (statusLunas) "23 Nov 2026" else "-",
                                status = if (statusLunas) "LUNAS" else "BELUM LUNAS",
                                dicatatOleh = "Bendahara $divisiInput"
                            )
                            if (currentEdit == null) {
                                dashboardViewModel.addIuran(req)
                            } else {
                                dashboardViewModel.updateIuran(currentEdit.id, req)
                            }
                            showAddIuranDialog = false
                        }
                    }
                ) {
                    Text(if (currentEdit == null) "Simpan" else "Simpan Perubahan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddIuranDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showDivisiDialog) {
        val currentEdit = editingDivisi
        var namaDivInput by remember(currentEdit) { mutableStateOf(currentEdit?.namaDivisi ?: "") }
        var koordinatorInput by remember(currentEdit) { mutableStateOf(currentEdit?.koordinator ?: "") }
        var kuotaInput by remember(currentEdit) { mutableStateOf((currentEdit?.kuota ?: 20).toString()) }
        var deskripsiInput by remember(currentEdit) { mutableStateOf(currentEdit?.deskripsi ?: "") }

        AlertDialog(
            onDismissRequest = { showDivisiDialog = false },
            title = { Text(if (currentEdit == null) "Tambah Divisi Baru" else "Edit Divisi") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = namaDivInput,
                        onValueChange = { namaDivInput = it },
                        label = { Text("Nama Divisi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = koordinatorInput,
                        onValueChange = { koordinatorInput = it },
                        label = { Text("Koordinator Divisi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = kuotaInput,
                        onValueChange = { kuotaInput = it },
                        label = { Text("Kuota Anggota") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = deskripsiInput,
                        onValueChange = { deskripsiInput = it },
                        label = { Text("Deskripsi / Tupoksi") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (namaDivInput.isNotBlank() && koordinatorInput.isNotBlank()) {
                            val req = CreateDivisiRequest(
                                namaDivisi = namaDivInput.trim(),
                                deskripsi = deskripsiInput.trim(),
                                koordinator = koordinatorInput.trim(),
                                kuota = kuotaInput.toIntOrNull() ?: 20
                            )
                            if (currentEdit == null) {
                                dashboardViewModel.addDivisi(req) { showDivisiDialog = false }
                            } else {
                                dashboardViewModel.updateDivisi(currentEdit.id, req) { showDivisiDialog = false }
                            }
                        } else {
                            Toast.makeText(context, "Nama divisi dan koordinator wajib diisi", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(if (currentEdit == null) "Simpan" else "Perbarui")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDivisiDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showAddMemberDialog) {
        var namaInput by remember { mutableStateOf("") }
        var nimInput by remember { mutableStateOf("") }
        var emailInput by remember { mutableStateOf("") }
        var phoneInput by remember { mutableStateOf("") }
        var divInput by remember { mutableStateOf(availableDivisions[1]) }
        var roleInput by remember { mutableStateOf("MEMBER") }

        AlertDialog(
            onDismissRequest = { showAddMemberDialog = false },
            title = { Text("Tambah Anggota Baru") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = namaInput,
                        onValueChange = { namaInput = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nimInput,
                        onValueChange = { nimInput = it },
                        label = { Text("NIM") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email Aktif") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("No. Telepon / WhatsApp") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Divisi", style = MaterialTheme.typography.labelLarge)
                    SinergiPillChipRow(
                        options = availableDivisions.drop(1),
                        selectedOption = divInput,
                        onSelect = { divInput = it }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = roleInput == "MEMBER", onClick = { roleInput = "MEMBER" }, label = { Text("Anggota") })
                        FilterChip(selected = roleInput == "ADMIN", onClick = { roleInput = "ADMIN" }, label = { Text("Pengurus") })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (namaInput.isNotBlank() && nimInput.trim().length >= 5) {
                            dashboardViewModel.addMember(
                                CreateUserAdminRequest(
                                    name = namaInput.trim(),
                                    nim = nimInput.trim(),
                                    email = emailInput.trim(),
                                    noTelepon = phoneInput.trim().ifBlank { "-" },
                                    divisionName = divInput,
                                    role = roleInput
                                )
                            ) {
                                showAddMemberDialog = false
                            }
                        } else {
                            Toast.makeText(context, "Nama dan NIM minimal 5 digit wajib diisi", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMemberDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showEditProfileDialog) {
        var namaProf by remember { mutableStateOf(adminUser.name) }
        var emailProf by remember { mutableStateOf(adminUser.email) }
        var phoneProf by remember { mutableStateOf(adminUser.noTelepon) }
        var divProf by remember { mutableStateOf(adminUser.divisionName) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profil Saya") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = namaProf,
                        onValueChange = { namaProf = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailProf,
                        onValueChange = { emailProf = it },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneProf,
                        onValueChange = { phoneProf = it },
                        label = { Text("No. Telepon / WhatsApp") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Divisi", style = MaterialTheme.typography.labelLarge)
                    SinergiPillChipRow(
                        options = availableDivisions.drop(1),
                        selectedOption = divProf,
                        onSelect = { divProf = it }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (namaProf.isNotBlank()) {
                            dashboardViewModel.updateMyProfile(
                                UpdateProfileRequest(
                                    name = namaProf.trim(),
                                    email = emailProf.trim(),
                                    noTelepon = phoneProf.trim().ifBlank { "-" },
                                    divisionName = divProf
                                )
                            ) {
                                showEditProfileDialog = false
                            }
                        }
                    }
                ) {
                    Text("Simpan Profil")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun AbsensiPillBadge(
    label: String,
    count: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(bgColor, bgColor.copy(alpha = 0.72f))
                )
            )
            .border(
                width = 0.8.dp,
                color = textColor.copy(alpha = 0.28f),
                shape = shape
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = count, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textColor)
        Text(text = label, fontWeight = FontWeight.Medium, fontSize = 11.sp, color = textColor)
    }
}

@Composable
fun IuranItemCard(
    item: IuranKas,
    onMarkPaid: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val semantic = rememberSinergiSemanticColors()
    val isLunas = item.status == "LUNAS"

    SinergiGlossyCard(
        modifier = modifier,
        accentGradient = if (isLunas) SinergiGradients.EmeraldTeal else SinergiGradients.AmberRose
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (isLunas) SinergiGradients.EmeraldTeal else SinergiGradients.AmberRose
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = FormatUtils.getInitials(item.namaAnggota),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = item.namaAnggota,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${item.divisionName} • ${item.nim}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = FormatUtils.formatRupiah(item.jumlahIuran),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SinergiStatusBadge(
                        text = if (isLunas) "Lunas" else "Belum Lunas",
                        bgColor = if (isLunas) semantic.successBg else semantic.warningBg,
                        textColor = if (isLunas) semantic.successText else semantic.warningText
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.bulan} • Bayar: ${item.tanggalBayar}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isLunas) {
                        TextButton(
                            onClick = onMarkPaid,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Lunas", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (onEdit != null) {
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Kas",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Kas",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
