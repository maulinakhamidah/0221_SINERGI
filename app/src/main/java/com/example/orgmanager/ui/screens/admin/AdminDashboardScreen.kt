package com.example.orgmanager.ui.screens.admin

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.orgmanager.data.model.AbsensiDivisi
import com.example.orgmanager.data.model.Announcement
import com.example.orgmanager.data.model.CreateIuranRequest
import com.example.orgmanager.data.model.CreateNotulensiRequest
import com.example.orgmanager.data.model.CreatePerizinanRequest
import com.example.orgmanager.data.model.Event
import com.example.orgmanager.data.model.IuranKas
import com.example.orgmanager.data.model.NotulensiRapat
import com.example.orgmanager.data.model.OrgDataRepository
import com.example.orgmanager.data.model.PerizinanChat
import com.example.orgmanager.ui.viewmodel.DashboardViewModel
import com.example.orgmanager.ui.viewmodel.SinergiViewModelFactory
import java.text.NumberFormat
import java.util.Locale

/**
 * Format nominal Rupiah resmi untuk pencatatan iuran kas
 */
fun formatRupiah(amount: Long): String {
    val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    format.maximumFractionDigits = 0
    return format.format(amount)
}

/**
 * Helper untuk inisial nama elegan sebagai pengganti emoji siluet
 */
fun getInitials(name: String): String {
    val parts = name.trim().split("\\s+".toRegex())
    return when {
        parts.isEmpty() || parts[0].isEmpty() -> "U"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].take(1)}${parts[1].take(1)}".uppercase()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onLogout: () -> Unit,
    dashboardViewModel: DashboardViewModel = viewModel(factory = SinergiViewModelFactory.Factory)
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("Pengumuman", "Kegiatan", "Notulensi", "Iuran Kas", "Anggota")

    val announcementList = dashboardViewModel.announcements
    val eventList = dashboardViewModel.events
    val notulensiList = dashboardViewModel.notulensiList
    val iuranList = dashboardViewModel.iuranList
    val userList = dashboardViewModel.users
    val perizinanList = dashboardViewModel.perizinanList
    val absensiList = dashboardViewModel.absensiList

    var selectedDivFilter by remember { mutableStateOf("Semua") }
    var selectedAbsensiDivFilter by remember { mutableStateOf("Semua") }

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
    var showAddEventDialog by remember { mutableStateOf(false) }
    var showAddNotulensiDialog by remember { mutableStateOf(false) }
    var showAddIuranDialog by remember { mutableStateOf(false) }
    var showChatPerizinanDialog by remember { mutableStateOf(false) }
    var showAbsensiDialog by remember { mutableStateOf(false) }

    val adminUser = OrgDataRepository.currentUser ?: OrgDataRepository.users.first()
    val context = LocalContext.current

    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedFileUri = uri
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
            selectedFileName = finalName
            Toast.makeText(context, "Berkas berhasil dipilih: $finalName", Toast.LENGTH_SHORT).show()
        }
    }

    // Animasi gelombang berjalan untuk gradasi ungu pada kartu dashboard
    val infiniteTransition = rememberInfiniteTransition(label = "purple_wave")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveOffset"
    )

    val purpleWaveBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF4C1D95), // Deep Royal Violet
            Color(0xFF6D28D9), // Electric Violet
            Color(0xFF8B5CF6), // Vivid Purple
            Color(0xFFC084FC), // Wave Crest Bright Lavender
            Color(0xFFA855F7), // Light Orchid
            Color(0xFF5B21B6)  // Deep Violet
        ),
        start = Offset(waveOffset * 800f - 150f, 0f),
        end = Offset(waveOffset * 800f + 700f, 600f)
    )

    val totalKasLunas = iuranList.filter { it.status == "LUNAS" }.sumOf { it.jumlahIuran }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Dashboard Pengurus",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Panel Admin & Operasional Organisasi",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    // Tombol Notifikasi Chat Perizinan di TopAppBar (Selaras Warna Violet/Ungu)
                    Box(modifier = Modifier.padding(end = 4.dp)) {
                        FilledTonalButton(
                            onClick = { showChatPerizinanDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color(0xFF6D28D9).copy(alpha = 0.25f),
                                contentColor = Color(0xFFDDD6FE)
                            ),
                            border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f))
                        ) {
                            Text("Izin (${perizinanList.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    TextButton(
                        onClick = {
                            dashboardViewModel.logout()
                            onLogout()
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(
                            text = "Keluar",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            when (selectedTab) {
                0 -> {
                    FloatingActionButton(
                        onClick = { showAddAnnouncementDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ) {
                        Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                1 -> {
                    FloatingActionButton(
                        onClick = { showAddEventDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ) {
                        Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                2 -> {
                    // FAB Sekretaris: Upload Hasil Rapat
                    ExtendedFloatingActionButton(
                        onClick = { showAddNotulensiDialog = true },
                        containerColor = Color(0xFF0284C7),
                        contentColor = Color.White
                    ) {
                        Text("+ Upload Hasil Rapat", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                3 -> {
                    // FAB Bendahara: Catat Iuran Kas
                    ExtendedFloatingActionButton(
                        onClick = { showAddIuranDialog = true },
                        containerColor = Color(0xFF16A34A),
                        contentColor = Color.White
                    ) {
                        Text("+ Catat Iuran Kas", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // =========================================================================
            // 1. HEADER PROFILE & STATISTIK BANNER ("HALO, MAULINA KHAMIDAH") DI ATAS
            // =========================================================================
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brush = purpleWaveBrush)
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Halo, ${adminUser.name}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "NIM: ${adminUser.nim} • ${adminUser.divisionName}",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "ADMIN BPH",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 4 Indikator Statistik
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatGlassItem(
                                label = "Pengumuman",
                                value = "${announcementList.size}",
                                modifier = Modifier.weight(1f)
                            )
                            StatGlassItem(
                                label = "Kegiatan",
                                value = "${eventList.size}",
                                modifier = Modifier.weight(1f)
                            )
                            StatGlassItem(
                                label = "Notulensi",
                                value = "${notulensiList.size}",
                                modifier = Modifier.weight(1f)
                            )
                            StatGlassItem(
                                label = "Kas Masuk",
                                value = formatRupiah(totalKasLunas),
                                modifier = Modifier.weight(1.3f)
                            )
                        }
                    }
                }
            }

            // =========================================================================
            // 2. FITUR NOTIFIKASI & CHAT PERIZINAN TEPAT DI BAWAH HALO MAULINA
            // Warna diselaraskan dengan tema deep slate/violet harmonis
            // =========================================================================
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 3.dp)
                    .clickable { showChatPerizinanDialog = true },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF6D28D9).copy(alpha = 0.25f))
                            .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("IZIN", fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, color = Color(0xFFDDD6FE))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Pemberitahuan Chat Perizinan", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF78350F).copy(alpha = 0.35f))
                                    .border(0.6.dp, Color(0xFFF59E0B).copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text("${perizinanList.size} Izin Masuk", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFDE68A))
                            }
                        }
                        val latest = perizinanList.firstOrNull()
                        val infoText = if (latest != null) {
                            "${latest.senderName} (${latest.divisionName}) tdk hadir tgl ${latest.tanggal} jam ${latest.jam}"
                        } else {
                            "Ketuk untuk membuka riwayat chat perizinan"
                        }
                        Text(
                            text = infoText,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Buka Chat >",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFA78BFA)
                    )
                }
            }

            // =========================================================================
            // 3. FITUR ABSENSI TIAP DIVISI TEPAT DI BAWAH CHAT PERIZINAN
            // Warna diselaraskan dengan tema deep slate/violet harmonis
            // =========================================================================
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 3.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Presensi & Absensi Tiap Divisi",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Kehadiran rapat hari ini (23 Nov 2026, 16:00 WIB)",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = { showAbsensiDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Kelola Presensi", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFFA78BFA))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Filter Divisi Cepat untuk Absensi
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        availableDivisions.forEach { d ->
                            val isSel = selectedAbsensiDivFilter == d
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedAbsensiDivFilter = d },
                                label = { Text(if (d == "Semua") "Semua" else d, fontSize = 10.sp) },
                                modifier = Modifier.height(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val filteredAbsensi = if (selectedAbsensiDivFilter == "Semua") {
                        absensiList
                    } else {
                        absensiList.filter { it.divisionName.contains(selectedAbsensiDivFilter, ignoreCase = true) }
                    }
                    val countHadir = filteredAbsensi.count { it.statusKehadiran == "HADIR" }
                    val countIzin = filteredAbsensi.count { it.statusKehadiran == "IZIN" }
                    val countSakit = filteredAbsensi.count { it.statusKehadiran == "SAKIT" }
                    val countAlpha = filteredAbsensi.count { it.statusKehadiran == "ALPHA" }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AbsensiPillBadge(
                            label = "Hadir",
                            count = "$countHadir",
                            bgColor = Color(0xFF064E3B).copy(alpha = 0.35f),
                            textColor = Color(0xFF86EFAC),
                            borderColor = Color(0xFF10B981).copy(alpha = 0.4f),
                            modifier = Modifier.weight(1f)
                        )
                        AbsensiPillBadge(
                            label = "Izin",
                            count = "$countIzin",
                            bgColor = Color(0xFF78350F).copy(alpha = 0.35f),
                            textColor = Color(0xFFFDE68A),
                            borderColor = Color(0xFFF59E0B).copy(alpha = 0.4f),
                            modifier = Modifier.weight(1f)
                        )
                        AbsensiPillBadge(
                            label = "Sakit",
                            count = "$countSakit",
                            bgColor = Color(0xFF7C2D12).copy(alpha = 0.35f),
                            textColor = Color(0xFFFED7AA),
                            borderColor = Color(0xFFF97316).copy(alpha = 0.4f),
                            modifier = Modifier.weight(1f)
                        )
                        AbsensiPillBadge(
                            label = "Alpha",
                            count = "$countAlpha",
                            bgColor = Color(0xFF7F1D1D).copy(alpha = 0.35f),
                            textColor = Color(0xFFFECACA),
                            borderColor = Color(0xFFEF4444).copy(alpha = 0.4f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Tabs Selector yang Dapat Digeser (Scrollable Tab Row)
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                divider = {}
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    // TAB 0: PENGUMUMAN
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Kelola Pengumuman Resmi Organisasi",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(announcementList) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = item.content, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(text = "Dipublikasikan: ${item.date}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(
                                        onClick = {
                                            dashboardViewModel.deleteAnnouncement(item.id)
                                        }
                                    ) {
                                        Text("Hapus", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }

                1 -> {
                    // TAB 1: KEGIATAN / EVENT
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Kelola Agenda Kegiatan & Acara",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(eventList) { ev ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = ev.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "Waktu: ${ev.date}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                        Text(text = "Lokasi: ${ev.location}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(
                                        onClick = {
                                            dashboardViewModel.deleteEvent(ev.id)
                                        }
                                    ) {
                                        Text("Hapus", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }

                2 -> {
                    // TAB 2: NOTULENSI RAPAT (FITUR KHUSUS SEKRETARIS TIAP DIVISI)
                    val filteredNotulensi = if (selectedDivFilter == "Semua") {
                        notulensiList
                    } else {
                        notulensiList.filter { it.divisionName.contains(selectedDivFilter, ignoreCase = true) }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Column {
                                Text(
                                    text = "Arsip Hasil Rapat & Notulensi (Sekretaris)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Laporan hasil rapat resmi divisi & pengurus inti:",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                // Filter Divisi
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    availableDivisions.forEach { div ->
                                        FilterChip(
                                            selected = selectedDivFilter == div,
                                            onClick = { selectedDivFilter = div },
                                            label = { Text(div, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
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
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        items(filteredNotulensi) { n ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFFE0F2FE))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = n.divisionName,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0369A1)
                                            )
                                        }

                                        Text(
                                            text = n.tanggal,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = n.judulRapat,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = n.isiNotulensi,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 18.sp
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Baris Lampiran & Pengesahan Sekretaris
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Oleh: ${n.namaSekretaris}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFFEFF6FF))
                                                .border(0.6.dp, Color(0xFF93C5FD), RoundedCornerShape(6.dp))
                                                .clickable {
                                                    if (n.fileUri != null) {
                                                        try {
                                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                                setDataAndType(Uri.parse(n.fileUri), "*/*")
                                                                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
                                                            }
                                                            context.startActivity(intent)
                                                        } catch (e: Exception) {
                                                            Toast.makeText(context, "Membuka berkas: ${n.namaFileLampiran}", Toast.LENGTH_SHORT).show()
                                                        }
                                                    } else {
                                                        Toast.makeText(context, "Membuka lampiran berkas: ${n.namaFileLampiran}", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "Lihat: ${n.namaFileLampiran}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF1D4ED8)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }

                3 -> {
                    // TAB 3: IURAN KAS TIAP DIVISI (BENDAHARA - DIKELOMPOKKAN RAPI PER DIVISI)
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
                    val divTotalTarget = divTotalLunas + divTotalTunggakan
                    val divLunasCount = currentDivisionItems.count { it.status == "LUNAS" }
                    val divTotalCount = currentDivisionItems.size
                    val divPercent = if (divTotalCount > 0) (divLunasCount.toFloat() / divTotalCount.toFloat()).coerceIn(0f, 1f) else 0f

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header & Filter Pilihan Divisi
                        item {
                            Column {
                                Text(
                                    text = "Buku Kas & Rekapitulasi Iuran (Bendahara)",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Buka divisi di bawah untuk melihat rincian & total kas masing-masing:",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                // Filter Divisi Horizontal Scroll
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    availableDivisions.forEach { div ->
                                        val isSelected = selectedDivFilter == div
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { selectedDivFilter = div },
                                            label = {
                                                Text(
                                                    text = if (div == "Semua") "Semua Divisi" else div,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // KARTU REKAPITULASI TOTAL KAS DIVISI
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSpecificDivision) Color(0xFFF0FDF4) else Color(0xFFF8FAFC)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSpecificDivision) Color(0xFF86EFAC) else MaterialTheme.colorScheme.outlineVariant
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isSpecificDivision) selectedDivFilter else "Total Kas Seluruh Organisasi",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSpecificDivision) Color(0xFF166534) else MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = if (isSpecificDivision) "Rekapitulasi Khusus Divisi Ini" else "Akumulasi Pembayaran Dari Seluruh Divisi",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSpecificDivision) Color(0xFFDCFCE7) else Color(0xFFE0E7FF))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = if (isSpecificDivision) "Bendahara Divisi" else "Kas Induk BPH",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSpecificDivision) Color(0xFF15803D) else Color(0xFF4338CA)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Total Kas Masuk (Lunas)
                                    Text(
                                        text = "Total Kas Terkumpul (Lunas):",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatRupiah(divTotalLunas),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF15803D)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Divider(color = Color.Black.copy(alpha = 0.06f))
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Rincian Tunggakan & Target Total Divisi
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(text = "Tunggakan / Belum Bayar", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = formatRupiah(divTotalTunggakan),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (divTotalTunggakan > 0) Color(0xFFB45309) else Color(0xFF166534)
                                            )
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(text = "Target Iuran Divisi", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = formatRupiah(divTotalTarget),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Indikator Persentase Pembayaran Anggota
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Tingkat Pembayaran: $divLunasCount dari $divTotalCount Anggota",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${(divPercent * 100).toInt()}%",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF166534)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = divPercent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = Color(0xFF16A34A),
                                        trackColor = Color(0xFFE2E8F0)
                                    )
                                }
                            }
                        }

                        // KONTEN DATA ANGGOTA:
                        if (isSpecificDivision) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Daftar Anggota ${selectedDivFilter} (${currentDivisionItems.size})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Kas Terkumpul: ${formatRupiah(divTotalLunas)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF15803D)
                                    )
                                }
                            }

                            if (currentDivisionItems.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Belum ada catatan iuran untuk divisi ini.",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            } else {
                                items(currentDivisionItems) { item ->
                                    IuranItemCard(
                                        item = item,
                                        onMarkPaid = {
                                            dashboardViewModel.markIuranLunas(item.id, "23 Nov 2026")
                                        }
                                    )
                                }
                            }
                        } else {
                            item {
                                Text(
                                    text = "Daftar Iuran Kas Dikelompokkan Per Divisi:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            val grouped = iuranList.groupBy { it.divisionName }
                            grouped.forEach { (divName, itemsInDiv) ->
                                val groupLunas = itemsInDiv.filter { it.status == "LUNAS" }.sumOf { it.jumlahIuran }
                                val groupTunggakan = itemsInDiv.filter { it.status != "LUNAS" }.sumOf { it.jumlahIuran }
                                val groupLunasCount = itemsInDiv.count { it.status == "LUNAS" }

                                item {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = divName,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "$groupLunasCount/${itemsInDiv.size} Lunas • Tunggakan: ${formatRupiah(groupTunggakan)}",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "Total Kas Divisi:",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = formatRupiah(groupLunas),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF15803D)
                                                )
                                            }
                                        }
                                    }
                                }

                                items(itemsInDiv) { item ->
                                    IuranItemCard(
                                        item = item,
                                        onMarkPaid = {
                                            dashboardViewModel.markIuranLunas(item.id, "23 Nov 2026")
                                        }
                                    )
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }

                4 -> {
                    // TAB 4: ANGGOTA (Daftar dengan Avatar Inisial)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Daftar Anggota & Pengurus Terdaftar",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(userList) { u ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val avatarBg = if (u.role == "ADMIN") {
                                            Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6)))
                                        } else {
                                            Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8)))
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(brush = avatarBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = getInitials(u.name),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = Color.White
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(text = u.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(text = "NIM: ${u.nim}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(text = u.divisionName, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }

                                    AssistChip(
                                        onClick = {},
                                        label = { Text(u.role, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                    )
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }

    // =========================================================================
    // DIALOG 1: CHAT & SURAT PERIZINAN KEHADIRAN (Tanggal, Jam, dan Alasan)
    // =========================================================================
    if (showChatPerizinanDialog) {
        var inputAgenda by remember { mutableStateOf("Rapat Evaluasi Program Kerja") }
        var inputTanggal by remember { mutableStateOf("23 Nov 2026") }
        var inputJam by remember { mutableStateOf("16:00 WIB") }
        var inputAlasan by remember { mutableStateOf("") }
        var inputTipe by remember { mutableStateOf("Izin Kuliah") }

        AlertDialog(
            onDismissRequest = { showChatPerizinanDialog = false },
            title = {
                Column {
                    Text("Chat & Surat Perizinan Kehadiran", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Daftar anggota yang tidak hadir beserta tanggal & jam rapat", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Daftar Perizinan Terkini:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)

                    if (perizinanList.isEmpty()) {
                        Text("Belum ada perizinan yang masuk.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        perizinanList.forEach { p ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(text = p.senderName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(text = "${p.divisionName} • NIM: ${p.senderNim}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (p.status == "Disetujui") Color(0xFFDCFCE7) else Color(0xFFFEF3C7))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = p.status,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (p.status == "Disetujui") Color(0xFF166534) else Color(0xFF92400E)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Badge Tanggal & Jam Tidak Hadir
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFEFF6FF))
                                            .border(0.6.dp, Color(0xFFBFDBFE), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = "Waktu Tidak Hadir: ${p.tanggal} (${p.jam})",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color(0xFF1D4ED8)
                                            )
                                            Text(
                                                text = "Agenda: ${p.agenda} (${p.tipeIzin})",
                                                fontSize = 10.sp,
                                                color = Color(0xFF1E40AF)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Alasan: \"${p.alasan}\"",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 15.sp
                                    )

                                    if (p.status != "Disetujui") {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Button(
                                            onClick = {
                                                dashboardViewModel.updatePerizinanStatus(p.id, "Disetujui")
                                            },
                                            modifier = Modifier.fillMaxWidth().height(32.dp),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text("Setujui Permohonan Izin", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(4.dp))

                    Text("Kirim / Catat Izin Baru:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)

                    OutlinedTextField(
                        value = inputAgenda,
                        onValueChange = { inputAgenda = it },
                        label = { Text("Agenda Rapat / Kegiatan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = inputTanggal,
                            onValueChange = { inputTanggal = it },
                            label = { Text("Tanggal") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = inputJam,
                            onValueChange = { inputJam = it },
                            label = { Text("Jam") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = inputAlasan,
                        onValueChange = { inputAlasan = it },
                        label = { Text("Alasan Tidak Hadir") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Button(
                        onClick = {
                            if (inputAlasan.isNotBlank()) {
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
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Kirim Pesan Izin", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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

    // =========================================================================
    // DIALOG 2: BUKU PRESENSI & ABSENSI LENGKAP TIAP DIVISI
    // =========================================================================
    if (showAbsensiDialog) {
        AlertDialog(
            onDismissRequest = { showAbsensiDialog = false },
            title = {
                Column {
                    Text("Presensi & Absensi Seluruh Divisi", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Mencakup BPH, Kominfo, PSDM, Humas, Danus, & Minat Bakat", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Pilih Divisi yang Ingin Dikelola:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

                    // Filter Divisi di dalam Dialog
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        availableDivisions.forEach { d ->
                            val isSel = selectedAbsensiDivFilter == d
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedAbsensiDivFilter = d },
                                label = { Text(if (d == "Semua") "Semua Divisi" else d, fontSize = 10.sp) },
                                modifier = Modifier.height(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    val filtered = if (selectedAbsensiDivFilter == "Semua") {
                        absensiList
                    } else {
                        absensiList.filter { it.divisionName.contains(selectedAbsensiDivFilter, ignoreCase = true) }
                    }

                    val groupedAbsensi = filtered.groupBy { it.divisionName }
                    groupedAbsensi.forEach { (divName, membersInDiv) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = "$divName (${membersInDiv.size} Anggota)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        membersInDiv.forEach { abs ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = abs.namaAnggota, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(text = "${abs.divisionName} • NIM: ${abs.nim}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = "Presensi: ${abs.jamPresensi} (Tgl: ${abs.tanggal})", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (abs.statusKehadiran) {
                                                    "HADIR" -> Color(0xFFDCFCE7)
                                                    "IZIN" -> Color(0xFFFEF3C7)
                                                    "SAKIT" -> Color(0xFFFFEDD5)
                                                    else -> Color(0xFFFEE2E2)
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = abs.statusKehadiran,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (abs.statusKehadiran) {
                                                "HADIR" -> Color(0xFF166534)
                                                "IZIN" -> Color(0xFF92400E)
                                                "SAKIT" -> Color(0xFFC2410C)
                                                else -> Color(0xFF991B1B)
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Quick Status Changer
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("HADIR", "IZIN", "SAKIT", "ALPHA").forEach { st ->
                                        AssistChip(
                                            onClick = {
                                                val jam = if (st == "HADIR") "16:15 WIB" else if (st == "ALPHA") "-" else "16:00 WIB"
                                                dashboardViewModel.updatePresensiStatus(abs.id, st, jam)
                                            },
                                            label = { Text(st, fontSize = 9.sp, fontWeight = if (abs.statusKehadiran == st) FontWeight.Bold else FontWeight.Normal) },
                                            modifier = Modifier.height(26.dp)
                                        )
                                    }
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

    // Dialog Tambah Pengumuman
    if (showAddAnnouncementDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newContent by remember { mutableStateOf("") }
        var newDate by remember { mutableStateOf("23 Nov 2026") }

        AlertDialog(
            onDismissRequest = { showAddAnnouncementDialog = false },
            title = { Text("Buat Pengumuman Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Judul Pengumuman") },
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
                    OutlinedTextField(
                        value = newDate,
                        onValueChange = { newDate = it },
                        label = { Text("Tanggal") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotBlank() && newContent.isNotBlank()) {
                            dashboardViewModel.addAnnouncement(
                                title = newTitle.trim(),
                                content = newContent.trim(),
                                date = newDate.trim()
                            )
                            showAddAnnouncementDialog = false
                        }
                    }
                ) {
                    Text("Publikasikan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAnnouncementDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Tambah Kegiatan / Event
    if (showAddEventDialog) {
        var newEventTitle by remember { mutableStateOf("") }
        var newEventDate by remember { mutableStateOf("28 Nov 2026") }
        var newEventLocation by remember { mutableStateOf("Ruang Rapat Utama") }

        AlertDialog(
            onDismissRequest = { showAddEventDialog = false },
            title = { Text("Tambah Agenda Kegiatan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newEventTitle,
                        onValueChange = { newEventTitle = it },
                        label = { Text("Nama Kegiatan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newEventDate,
                        onValueChange = { newEventDate = it },
                        label = { Text("Waktu Pelaksanaan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newEventLocation,
                        onValueChange = { newEventLocation = it },
                        label = { Text("Lokasi Kegiatan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newEventTitle.isNotBlank()) {
                            dashboardViewModel.addEvent(
                                title = newEventTitle.trim(),
                                date = newEventDate.trim(),
                                location = newEventLocation.trim()
                            )
                            showAddEventDialog = false
                        }
                    }
                ) {
                    Text("Simpan Agenda")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEventDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Tambah & Upload Berkas Notulensi Rapat (Sekretaris)
    if (showAddNotulensiDialog) {
        var judulRapatInput by remember { mutableStateOf("") }
        var divisiInput by remember { mutableStateOf(if (selectedDivFilter != "Semua") selectedDivFilter else availableDivisions[1]) }
        var isiNotulensiInput by remember { mutableStateOf("") }
        var tanggalInput by remember { mutableStateOf("23 Nov 2026") }
        var customFileName by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = {
                showAddNotulensiDialog = false
                selectedFileUri = null
                selectedFileName = null
            },
            title = {
                Column {
                    Text("Upload Hasil Rapat & Berkas Dokumen", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Fitur Sekretaris untuk mengunggah berkas PDF / dokumen resmi", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = judulRapatInput,
                        onValueChange = { judulRapatInput = it },
                        label = { Text("Agenda / Topik Rapat") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Divisi Pelaksana:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        availableDivisions.drop(1).forEach { d ->
                            FilterChip(
                                selected = divisiInput == d,
                                onClick = { divisiInput = d },
                                label = { Text(d, fontSize = 10.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = tanggalInput,
                        onValueChange = { tanggalInput = it },
                        label = { Text("Tanggal Pelaksanaan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = isiNotulensiInput,
                        onValueChange = { isiNotulensiInput = it },
                        label = { Text("Ringkasan Hasil Pembahasan & Keputusan") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Text("Berkas Lampiran Dokumen:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    // KOTAK INTERAKTIF UPLOAD BERKAS DOKUMEN DARI HP
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { filePickerLauncher.launch("*/*") },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (selectedFileUri != null) Color(0xFF10B981) else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (selectedFileUri != null) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF064E3B).copy(alpha = 0.35f))
                                        .border(1.dp, Color(0xFF10B981), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("DOK", fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, color = Color(0xFF86EFAC))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = selectedFileName ?: "Dokumen_Terpilih.pdf",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF10B981),
                                    maxLines = 1
                                )
                                Text(
                                    text = "Berkas berhasil dimuat & siap diunggah",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                TextButton(
                                    onClick = { filePickerLauncher.launch("*/*") },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Ganti Berkas Lain", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF6D28D9).copy(alpha = 0.25f))
                                        .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.4f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("FILE", fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, color = Color(0xFFDDD6FE))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Ketuk untuk Memilih Berkas (PDF / Dokumen)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Ambil berkas notulensi hasil rapat dari penyimpanan HP",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = { filePickerLauncher.launch("*/*") },
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("Pilih Berkas dari HP", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = if (customFileName.isNotBlank()) customFileName else (selectedFileName ?: "Notulensi_Rapat_${divisiInput.replace(" ", "_")}.pdf"),
                        onValueChange = { customFileName = it },
                        label = { Text("Keterangan Nama Berkas Lampiran") },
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

                            dashboardViewModel.addNotulensi(
                                CreateNotulensiRequest(
                                    judulRapat = judulRapatInput.trim(),
                                    divisionName = divisiInput,
                                    tanggal = tanggalInput.trim(),
                                    isiNotulensi = isiNotulensiInput.trim(),
                                    namaSekretaris = "Sekretaris $divisiInput",
                                    namaFileLampiran = finalAttachmentName,
                                    fileUri = selectedFileUri?.toString()
                                )
                            )
                            Toast.makeText(context, "Berkas notulensi berhasil diunggah!", Toast.LENGTH_SHORT).show()

                            selectedFileUri = null
                            selectedFileName = null
                            showAddNotulensiDialog = false
                        } else {
                            Toast.makeText(context, "Judul dan isi pembahasan tidak boleh kosong", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Simpan & Unggah")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddNotulensiDialog = false
                        selectedFileUri = null
                        selectedFileName = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Tambah Iuran Kas (Bendahara)
    if (showAddIuranDialog) {
        var namaAnggotaInput by remember { mutableStateOf("") }
        var nimAnggotaInput by remember { mutableStateOf("") }
        var divisiInput by remember { mutableStateOf(if (selectedDivFilter != "Semua") selectedDivFilter else availableDivisions[1]) }
        var nominalInput by remember { mutableStateOf("20000") }
        var bulanInput by remember { mutableStateOf("November 2026") }
        var statusLunas by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddIuranDialog = false },
            title = { Text("Catat Iuran Kas Divisi (Bendahara)") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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
                        label = { Text("NIM Anggota") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Divisi Anggota:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        availableDivisions.drop(1).forEach { d ->
                            FilterChip(
                                selected = divisiInput == d,
                                onClick = { divisiInput = d },
                                label = { Text(d, fontSize = 10.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = nominalInput,
                        onValueChange = { nominalInput = it },
                        label = { Text("Nominal Iuran (Rp)") },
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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                            dashboardViewModel.addIuran(
                                CreateIuranRequest(
                                    namaAnggota = namaAnggotaInput.trim(),
                                    nim = nimAnggotaInput.trim(),
                                    divisionName = divisiInput,
                                    jumlahIuran = nominalInput.toLongOrNull() ?: 20000L,
                                    bulan = bulanInput.trim(),
                                    tanggalBayar = if (statusLunas) "23 Nov 2026" else "-",
                                    status = if (statusLunas) "LUNAS" else "BELUM LUNAS",
                                    dicatatOleh = "Bendahara $divisiInput"
                                )
                            )
                            showAddIuranDialog = false
                        }
                    }
                ) {
                    Text("Simpan Kas")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddIuranDialog = false }) {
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
    borderColor: Color = textColor.copy(alpha = 0.35f),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(0.8.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(vertical = 5.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = count, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = textColor)
            Text(text = label, fontWeight = FontWeight.Medium, fontSize = 9.sp, color = textColor)
        }
    }
}

@Composable
private fun StatGlassItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .border(0.6.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1
        )
    }
}

@Composable
fun IuranItemCard(
    item: IuranKas,
    onMarkPaid: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = getInitials(item.namaAnggota),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF334155)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = item.namaAnggota, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = "${item.divisionName} • NIM: ${item.nim}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatRupiah(item.jumlahIuran),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (item.status == "LUNAS") Color(0xFF15803D) else Color(0xFFB45309)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (item.status == "LUNAS") Color(0xFFDCFCE7) else Color(0xFFFEF3C7))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.status,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.status == "LUNAS") Color(0xFF166534) else Color(0xFF92400E)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bulan: ${item.bulan} (Tgl: ${item.tanggalBayar})",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (item.status != "LUNAS") {
                    TextButton(
                        onClick = onMarkPaid,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Tandai Lunas", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                    }
                } else {
                    Text(
                        text = "Dicatat: ${item.dicatatOleh}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
