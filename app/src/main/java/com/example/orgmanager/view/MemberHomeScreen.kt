package com.example.orgmanager.view

import android.widget.Toast
import java.io.File
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.orgmanager.modeldata.CheckinPresensiRequest
import com.example.orgmanager.modeldata.CreatePerizinanRequest
import com.example.orgmanager.modeldata.DashboardUiState
import com.example.orgmanager.modeldata.OrgDataRepository
import com.example.orgmanager.modeldata.UpdateProfileRequest
import com.example.orgmanager.repositori.LocalFileStorage
import com.example.orgmanager.ui.theme.SinergiGradients
import com.example.orgmanager.viewmodel.DashboardViewModel
import com.example.orgmanager.viewmodel.PenyediaViewModel

@Composable
fun MemberHomeScreen(
    needRefresh: Boolean = false,
    onRefreshConsumed: () -> Unit = {},
    onNavigateToDetailNotulensi: (String) -> Unit = {},
    onLogout: () -> Unit,
    dashboardViewModel: DashboardViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val semantic = rememberSinergiSemanticColors()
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

    val memberUser = OrgDataRepository.currentUser
        ?: dashboardViewModel.users.firstOrNull { it.role != "ADMIN" }
        ?: OrgDataRepository.users[1]
    val searchQuery = dashboardViewModel.searchQuery

    var selectedNavTab by remember { mutableIntStateOf(0) }
    var selectedNotulensiDivFilter by remember { mutableStateOf("Semua") }
    var selectedKasDivFilter by remember { mutableStateOf("Semua") }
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
    var showChatPerizinanDialog by remember { mutableStateOf(false) }
    var showAbsensiDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var previewLocalFile by remember { mutableStateOf<File?>(null) }

    previewLocalFile?.let { file ->
        LocalFilePreviewDialog(
            file = file,
            onDismiss = { previewLocalFile = null }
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
                title = "SINERGI",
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
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedNavTab == 0,
                    onClick = { selectedNavTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                    label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = selectedNavTab == 1,
                    onClick = { selectedNavTab = 1 },
                    icon = { Icon(Icons.Default.Description, contentDescription = "Rapat & Izin") },
                    label = { Text("Rapat & Izin") }
                )
                NavigationBarItem(
                    selected = selectedNavTab == 2,
                    onClick = { selectedNavTab = 2 },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Kas") },
                    label = { Text("Kas") }
                )
                NavigationBarItem(
                    selected = selectedNavTab == 3,
                    onClick = { selectedNavTab = 3 },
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
                    val announcements = uiState.announcements.filter {
                        val matchQuery = searchQuery.isBlank() ||
                            it.title.contains(searchQuery, ignoreCase = true) ||
                            it.content.contains(searchQuery, ignoreCase = true) ||
                            it.kategori.contains(searchQuery, ignoreCase = true)
                        val matchPrio = selectedAnnouncementFilter == "Semua" ||
                            it.prioritas.equals(selectedAnnouncementFilter, ignoreCase = true)
                        matchQuery && matchPrio
                    }
                    val events = uiState.events.filter {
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
                    val myPerizinanList = uiState.perizinanList.filter {
                        it.senderNim == memberUser.nim ||
                            it.senderName.equals(memberUser.name, ignoreCase = true)
                    }
                    val absensiList = uiState.absensiList
                    val divisionNotulensi = uiState.notulensiList.filter {
                        val matchDiv = selectedNotulensiDivFilter == "Semua" ||
                            it.divisionName.equals(selectedNotulensiDivFilter, ignoreCase = true) ||
                            it.divisionName.contains(selectedNotulensiDivFilter.removePrefix("Divisi "), ignoreCase = true)
                        val matchQuery = searchQuery.isBlank() ||
                            it.judulRapat.contains(searchQuery, ignoreCase = true) ||
                            it.isiNotulensi.contains(searchQuery, ignoreCase = true) ||
                            it.divisionName.contains(searchQuery, ignoreCase = true)
                        matchDiv && matchQuery
                    }
                    val myIuran = uiState.iuranList.find {
                        it.nim == memberUser.nim || it.namaAnggota.equals(memberUser.name, ignoreCase = true)
                    }
                    val allIuranList = uiState.iuranList.filter {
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

                    val myAbsensiRecord = absensiList.lastOrNull {
                        it.nim == memberUser.nim || it.namaAnggota.equals(memberUser.name, ignoreCase = true)
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = dashboardViewModel::onSearchQueryChange,
                        placeholder = { Text("Cari pengumuman, agenda, atau notulensi...") },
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

                    when (selectedNavTab) {
                        0 -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    SinergiGlossyHeroCard(
                                        gradientColors = SinergiGradients.HeroBanner
                                    ) {
                                        Text(
                                            text = "Halo, ${memberUser.name}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${memberUser.divisionName} • NIM ${memberUser.nim}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            SummaryChip(
                                                label = "Presensi: ${myAbsensiRecord?.statusKehadiran ?: "Belum"}",
                                                modifier = Modifier.weight(1f)
                                            )
                                            SummaryChip(
                                                label = "Kas: ${if (myIuran?.status == "LUNAS") "Lunas" else "Belum"}",
                                                modifier = Modifier.weight(1f)
                                            )
                                            SummaryChip(
                                                label = "Anggota: ${uiState.users.size}",
                                                modifier = Modifier.weight(1f)
                                            )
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
                                                text = "Isi Presensi",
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
                                            Text("Ajukan Izin", fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SinergiSectionHeader(
                                        title = "Pengumuman Resmi",
                                        subtitle = "${announcements.size} pengumuman aktif"
                                    )
                                }

                                item {
                                    SinergiPillChipRow(
                                        options = listOf("Semua", "Urgent", "Penting", "Info"),
                                        selectedOption = selectedAnnouncementFilter,
                                        onSelect = { selectedAnnouncementFilter = it }
                                    )
                                }

                                if (announcements.isEmpty()) {
                                    item {
                                        Text(
                                            text = "Pengumuman tidak ditemukan",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                    }
                                }

                                items(announcements) { ann ->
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
                                                    text = ann.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                val (prioBg, prioFg) = when (ann.prioritas.lowercase()) {
                                                    "urgent" -> semantic.errorBg to semantic.errorText
                                                    "penting" -> semantic.warningBg to semantic.warningText
                                                    else -> semantic.infoBg to semantic.infoText
                                                }
                                                SinergiStatusBadge(
                                                    text = ann.prioritas,
                                                    bgColor = prioBg,
                                                    textColor = prioFg
                                                )
                                            }
                                            Text(
                                                text = ann.content,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${ann.kategori} • ${ann.date}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SinergiSectionHeader(
                                        title = "Agenda Kegiatan",
                                        subtitle = "${events.size} kegiatan"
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
                                        Text("Ekspor Jadwal Kegiatan (PDF)", fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                if (events.isEmpty()) {
                                    item {
                                        Text(
                                            text = "Tidak ada kegiatan yang sesuai kriteria pencarian",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                        )
                                    }
                                }

                                items(events) { event ->
                                    val (evBg, evFg) = when (event.status.lowercase()) {
                                        "berlangsung" -> semantic.warningBg to semantic.warningText
                                        "selesai" -> semantic.successBg to semantic.successText
                                        "dibatalkan" -> semantic.errorBg to semantic.errorText
                                        else -> semantic.infoBg to semantic.infoText
                                    }
                                    SinergiGlossyCard(
                                        accentGradient = SinergiGradients.EmeraldTeal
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
                                                    text = event.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                SinergiStatusBadge(
                                                    text = event.status.ifBlank { "Direncanakan" },
                                                    bgColor = evBg,
                                                    textColor = evFg
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.CalendarToday,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = event.date,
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
                                                    text = event.location,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    SinergiSectionHeader(
                                        title = "Presensi & Perizinan",
                                        subtitle = memberUser.divisionName
                                    )
                                }

                                item {
                                    SinergiGlossyCard(
                                        accentGradient = SinergiGradients.BrandHeader
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            val myStatusText = myAbsensiRecord?.statusKehadiran ?: "Belum Presensi"
                                            val (myStatusBg, myStatusFg) = when (myAbsensiRecord?.statusKehadiran) {
                                                "HADIR" -> semantic.successBg to semantic.successText
                                                "IZIN" -> semantic.warningBg to semantic.warningText
                                                "SAKIT" -> semantic.orangeBg to semantic.orangeText
                                                "ALPHA" -> semantic.errorBg to semantic.errorText
                                                else -> semantic.infoBg to semantic.infoText
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Status Kehadiran Saya",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = myAbsensiRecord?.let {
                                                            "${it.tanggal} • ${it.jamPresensi}"
                                                        } ?: "Belum melakukan presensi rapat",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                SinergiStatusBadge(
                                                    text = myStatusText,
                                                    bgColor = myStatusBg,
                                                    textColor = myStatusFg
                                                )
                                            }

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
                                                        text = "Isi Presensi",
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
                                                    Text("Ajukan Izin", fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SinergiSectionHeader(
                                        title = "Notulensi Rapat Divisi",
                                        subtitle = "Tap kartu atau lampiran PDF untuk melihat isi dokumen"
                                    )
                                }

                                item {
                                    SinergiPillChipRow(
                                        options = availableDivisions,
                                        selectedOption = selectedNotulensiDivFilter,
                                        onSelect = { selectedNotulensiDivFilter = it },
                                        labelMapper = { if (it == "Semua") "Semua Divisi" else it }
                                    )
                                }

                                if (divisionNotulensi.isEmpty()) {
                                    item {
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                        ) {
                                            Text(
                                                text = if (selectedNotulensiDivFilter == "Semua") {
                                                    "Belum ada notulensi rapat."
                                                } else {
                                                    "Belum ada notulensi untuk $selectedNotulensiDivFilter."
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(16.dp)
                                            )
                                        }
                                    }
                                } else {
                                    items(divisionNotulensi) { notulensi ->
                                        SinergiGlossyCard(
                                            accentGradient = SinergiGradients.VioletPink,
                                            onClick = { onNavigateToDetailNotulensi(notulensi.id) }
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
                                                        text = notulensi.divisionName,
                                                        bgColor = semantic.infoBg,
                                                        textColor = semantic.infoText
                                                    )
                                                    Text(
                                                        text = notulensi.tanggal,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = notulensi.judulRapat,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = notulensi.isiNotulensi,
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
                                                            previewLocalFile = LocalFileStorage.resolveOrGenerateNotulensiFile(context, notulensi)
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
                                                            text = notulensi.namaFileLampiran,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            val saved = LocalFileStorage.saveNotulensiPdfLocally(context, notulensi)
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

                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SinergiSectionHeader(
                                        title = "Riwayat Perizinan Saya",
                                        subtitle = "${myPerizinanList.size} pengajuan",
                                        actionText = "Tulis Izin",
                                        onActionClick = { showChatPerizinanDialog = true }
                                    )
                                }

                                if (myPerizinanList.isEmpty()) {
                                    item {
                                        SinergiGlossyCard(
                                            accentGradient = SinergiGradients.AmberRose
                                        ) {
                                            Text(
                                                text = "Belum ada riwayat perizinan atas nama Anda.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(16.dp)
                                            )
                                        }
                                    }
                                } else {
                                    items(myPerizinanList) { p ->
                                    val isApproved = p.status == "Disetujui"
                                    val isRejected = p.status == "Ditolak"
                                    SinergiGlossyCard(
                                        accentGradient = SinergiGradients.AmberRose
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = p.senderName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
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
                                            Text(
                                                text = "${p.tanggal} (${p.jam}) • ${p.agenda}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "\"${p.alasan}\"",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                                }
                            }
                        }

                        2 -> {
                            val isLunas = myIuran?.status == "LUNAS"
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    SinergiSectionHeader(
                                        title = "Iuran Kas Saya",
                                        subtitle = memberUser.divisionName
                                    )
                                }

                                item {
                                    SinergiGlossyHeroCard(
                                        gradientColors = SinergiGradients.EmeraldTeal
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Total Iuran Periode Ini",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.85f)
                                                )
                                                Text(
                                                    text = if (myIuran != null) FormatUtils.formatRupiah(myIuran.jumlahIuran) else "Rp 20.000",
                                                    style = MaterialTheme.typography.headlineSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                            SinergiStatusBadge(
                                                text = if (isLunas) "Lunas" else "Belum Lunas",
                                                bgColor = Color.White.copy(alpha = 0.25f),
                                                textColor = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.3f))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = if (myIuran != null) {
                                                "Periode ${myIuran.bulan} • Tanggal bayar: ${myIuran.tanggalBayar}"
                                            } else {
                                                "Tagihan iuran kas periode berjalan"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SinergiSectionHeader(
                                        title = "Rekap Kas Organisasi",
                                        subtitle = "Jumlah semua divisi & per divisi"
                                    )
                                }

                                item {
                                    SinergiPillChipRow(
                                        options = availableDivisions,
                                        selectedOption = selectedKasDivFilter,
                                        onSelect = { selectedKasDivFilter = it },
                                        labelMapper = { if (it == "Semua") "Semua Divisi" else it }
                                    )
                                }

                                val isSpecificDivision = selectedKasDivFilter != "Semua"
                                val currentDivisionItems = if (isSpecificDivision) {
                                    allIuranList.filter {
                                        it.divisionName.contains(selectedKasDivFilter, ignoreCase = true) ||
                                            selectedKasDivFilter.contains(it.divisionName, ignoreCase = true)
                                    }
                                } else {
                                    allIuranList
                                }
                                val divTotalLunas = currentDivisionItems.filter { it.status == "LUNAS" }.sumOf { it.jumlahIuran }
                                val divTotalTunggakan = currentDivisionItems.filter { it.status != "LUNAS" }.sumOf { it.jumlahIuran }
                                val divLunasCount = currentDivisionItems.count { it.status == "LUNAS" }
                                val divTotalCount = currentDivisionItems.size
                                val divPercent = if (divTotalCount > 0) (divLunasCount.toFloat() / divTotalCount.toFloat()).coerceIn(0f, 1f) else 0f

                                item {
                                    SinergiGlossyCard(
                                        accentGradient = SinergiGradients.EmeraldTeal
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = if (isSpecificDivision) selectedKasDivFilter else "Total Kas Seluruh Divisi",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = FormatUtils.formatRupiah(divTotalLunas),
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            LinearProgressIndicator(
                                                progress = { divPercent },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "$divLunasCount/$divTotalCount anggota lunas",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = semantic.successText,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "Tunggakan: ${FormatUtils.formatRupiah(divTotalTunggakan)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                if (!isSpecificDivision && allIuranList.isNotEmpty()) {
                                    val perDivSummary = availableDivisions.drop(1).mapNotNull { divName ->
                                        val itemsDiv = allIuranList.filter {
                                            it.divisionName.contains(divName, ignoreCase = true) ||
                                                divName.contains(it.divisionName, ignoreCase = true)
                                        }
                                        if (itemsDiv.isEmpty()) null
                                        else Triple(
                                            divName,
                                            itemsDiv.filter { it.status == "LUNAS" }.sumOf { it.jumlahIuran },
                                            "${itemsDiv.count { it.status == "LUNAS" }}/${itemsDiv.size} lunas"
                                        )
                                    }
                                    if (perDivSummary.isNotEmpty()) {
                                        item {
                                            SinergiGlossyCard(
                                                accentGradient = SinergiGradients.BrandHeader
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = "Ringkasan Jumlah Per Divisi",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    perDivSummary.forEach { (divName, totalRupiah, lunasLabel) ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = divName,
                                                                    style = MaterialTheme.typography.bodyMedium,
                                                                    fontWeight = FontWeight.Medium
                                                                )
                                                                Text(
                                                                    text = lunasLabel,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            }
                                                            Text(
                                                                text = FormatUtils.formatRupiah(totalRupiah),
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (currentDivisionItems.isEmpty()) {
                                    item {
                                        SinergiGlossyCard(
                                            accentGradient = SinergiGradients.AmberRose
                                        ) {
                                            Text(
                                                text = "Belum ada catatan iuran untuk divisi ini.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(16.dp)
                                            )
                                        }
                                    }
                                } else {
                                    items(currentDivisionItems) { item ->
                                        val itemLunas = item.status == "LUNAS"
                                        SinergiGlossyCard(
                                            accentGradient = if (itemLunas) SinergiGradients.EmeraldTeal else SinergiGradients.AmberRose
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = item.namaAnggota,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "${item.divisionName} • ${item.bulan} • ${FormatUtils.formatRupiah(item.jumlahIuran)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                SinergiStatusBadge(
                                                    text = if (itemLunas) "Lunas" else "Belum",
                                                    bgColor = if (itemLunas) semantic.successBg else semantic.warningBg,
                                                    textColor = if (itemLunas) semantic.successText else semantic.warningText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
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
                                        Text("Edit Profil Saya (${memberUser.name})", fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    SinergiSectionHeader(
                                        title = "Struktur Divisi Organisasi",
                                        subtitle = "${divisionList.size} divisi aktif"
                                    )
                                }

                                items(divisionList) { div ->
                                    SinergiGlossyCard(
                                        accentGradient = SinergiGradients.VioletPink
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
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
                                    }
                                }

                                item {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    SinergiSectionHeader(
                                        title = "Direktori Anggota & Pengurus",
                                        subtitle = "${userList.size} orang terdaftar"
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

                                                SinergiStatusBadge(
                                                    text = if (isAdmin) "Pengurus" else "Anggota",
                                                    bgColor = if (isAdmin) semantic.infoBg else MaterialTheme.colorScheme.surfaceVariant,
                                                    textColor = if (isAdmin) semantic.infoText else MaterialTheme.colorScheme.onSurfaceVariant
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

    if (showChatPerizinanDialog) {
        var inputAgenda by remember { mutableStateOf("Rapat Pleno BPH & Divisi") }
        var inputTanggal by remember { mutableStateOf("23 Nov 2026") }
        var inputJam by remember { mutableStateOf("16:00 WIB") }
        var inputTipe by remember { mutableStateOf("Izin Kuliah") }
        var inputAlasan by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showChatPerizinanDialog = false },
            title = { Text("Permohonan Izin") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SinergiPillChipRow(
                        options = listOf("Izin Kuliah", "Sakit", "Tugas Kampus", "Keluarga"),
                        selectedOption = inputTipe,
                        onSelect = { inputTipe = it }
                    )

                    OutlinedTextField(
                        value = inputAgenda,
                        onValueChange = { inputAgenda = it },
                        label = { Text("Agenda Rapat") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                        label = { Text("Alasan Tidak Hadir") },
                        supportingText = { Text("${inputAlasan.length}/255 karakter") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (inputAgenda.isNotBlank() && inputTanggal.isNotBlank() && inputJam.isNotBlank() && inputAlasan.isNotBlank()) {
                                dashboardViewModel.addPerizinan(
                                    CreatePerizinanRequest(
                                        senderName = memberUser.name,
                                        senderNim = memberUser.nim,
                                        divisionName = memberUser.divisionName,
                                        tanggal = inputTanggal.trim(),
                                        jam = inputJam.trim(),
                                        agenda = inputAgenda.trim(),
                                        alasan = inputAlasan.trim(),
                                        tipeIzin = inputTipe,
                                        status = "Menunggu",
                                        waktuKirim = "Baru saja"
                                    )
                                ) {
                                    dashboardViewModel.checkinPresensi(
                                        CheckinPresensiRequest(
                                            namaAnggota = memberUser.name,
                                            nim = memberUser.nim,
                                            divisionName = memberUser.divisionName,
                                            tanggal = inputTanggal.trim(),
                                            jamPresensi = inputJam.trim(),
                                            agendaKegiatan = inputAgenda.trim(),
                                            statusKehadiran = if (inputTipe == "Sakit") "SAKIT" else "IZIN"
                                        )
                                    )
                                    inputAlasan = ""
                                    showChatPerizinanDialog = false
                                }
                            } else {
                                Toast.makeText(context, "Agenda, tanggal, jam, dan alasan izin wajib diisi", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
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
        var agendaInput by remember { mutableStateOf("Rapat Pleno BPH & Divisi") }
        var tanggalInput by remember { mutableStateOf("23 Nov 2026") }

        AlertDialog(
            onDismissRequest = { showAbsensiDialog = false },
            title = { Text("Presensi Kehadiran") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = agendaInput,
                        onValueChange = { agendaInput = it },
                        label = { Text("Agenda Kegiatan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SinergiDatePickerField(
                        value = tanggalInput,
                        onDateSelected = { tanggalInput = it },
                        label = "Tanggal",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                dashboardViewModel.checkinPresensi(
                                    CheckinPresensiRequest(
                                        namaAnggota = memberUser.name,
                                        nim = memberUser.nim,
                                        divisionName = memberUser.divisionName,
                                        tanggal = tanggalInput.trim(),
                                        jamPresensi = "16:00 WIB",
                                        agendaKegiatan = agendaInput.trim(),
                                        statusKehadiran = "HADIR"
                                    )
                                ) {
                                    showAbsensiDialog = false
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Hadir")
                        }

                        OutlinedButton(
                            onClick = {
                                dashboardViewModel.checkinPresensi(
                                    CheckinPresensiRequest(
                                        namaAnggota = memberUser.name,
                                        nim = memberUser.nim,
                                        divisionName = memberUser.divisionName,
                                        tanggal = tanggalInput.trim(),
                                        jamPresensi = "16:00 WIB",
                                        agendaKegiatan = agendaInput.trim(),
                                        statusKehadiran = "SAKIT"
                                    )
                                ) {
                                    showAbsensiDialog = false
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Sakit")
                        }
                    }

                    TextButton(
                        onClick = {
                            showAbsensiDialog = false
                            showChatPerizinanDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tidak bisa hadir? Ajukan surat izin")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAbsensiDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showEditProfileDialog) {
        var namaProf by remember { mutableStateOf(memberUser.name) }
        var emailProf by remember { mutableStateOf(memberUser.email) }
        var phoneProf by remember { mutableStateOf(memberUser.noTelepon) }
        var divProf by remember { mutableStateOf(memberUser.divisionName) }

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
