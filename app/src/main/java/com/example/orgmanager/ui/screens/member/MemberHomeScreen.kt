package com.example.orgmanager.ui.screens.member

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import com.example.orgmanager.data.model.CheckinPresensiRequest
import com.example.orgmanager.data.model.CreatePerizinanRequest
import com.example.orgmanager.data.model.OrgDataRepository
import com.example.orgmanager.ui.viewmodel.DashboardViewModel
import com.example.orgmanager.ui.viewmodel.SinergiViewModelFactory
import com.example.orgmanager.ui.screens.admin.AbsensiPillBadge
import com.example.orgmanager.ui.screens.admin.formatRupiah
import com.example.orgmanager.ui.screens.admin.getInitials

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberHomeScreen(
    onLogout: () -> Unit,
    dashboardViewModel: DashboardViewModel = viewModel(factory = SinergiViewModelFactory.Factory)
) {
    val context = LocalContext.current
    val memberUser = OrgDataRepository.currentUser
        ?: dashboardViewModel.users.firstOrNull { it.role != "ADMIN" }
        ?: OrgDataRepository.users[1]
    val announcements = dashboardViewModel.announcements
    val events = dashboardViewModel.events

    val perizinanList = dashboardViewModel.perizinanList
    val absensiList = dashboardViewModel.absensiList
    var showChatPerizinanDialog by remember { mutableStateOf(false) }
    var showAbsensiDialog by remember { mutableStateOf(false) }
    var selectedAbsensiDivFilter by remember { mutableStateOf(memberUser.divisionName) }

    val availableDivisions = listOf(
        "Semua",
        "Ketua & BPH",
        "Divisi Kominfo",
        "Divisi PSDM",
        "Divisi Hubungan Masyarakat",
        "Divisi Dana Usaha",
        "Divisi Minat & Bakat"
    )

    // Data Notulensi Divisi khusus divisi anggota ini
    val divisionNotulensi = dashboardViewModel.notulensiList.filter {
        it.divisionName.contains(memberUser.divisionName, ignoreCase = true) ||
        memberUser.divisionName.contains(it.divisionName, ignoreCase = true) ||
        it.divisionName.contains("BPH", ignoreCase = true)
    }

    // Status Iuran Kas khusus anggota ini yang dicatat oleh Bendahara
    val myIuran = dashboardViewModel.iuranList.find {
        it.nim == memberUser.nim || it.namaAnggota.equals(memberUser.name, ignoreCase = true)
    }

    var joinedEventIds by remember { mutableStateOf(setOf<String>()) }

    // Animasi gelombang gradasi warna biru-cyan untuk portal anggota
    val infiniteTransition = rememberInfiniteTransition(label = "member_wave")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveOffset"
    )

    val memberWaveBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1E3A8A), // Deep Blue
            Color(0xFF2563EB), // Royal Blue
            Color(0xFF0284C7), // Light Blue
            Color(0xFF38BDF8), // Wave Crest Sky
            Color(0xFF1D4ED8)  // Blue
        ),
        start = Offset(waveOffset * 800f - 150f, 0f),
        end = Offset(waveOffset * 800f + 700f, 600f)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Portal Anggota",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Himpunan & Organisasi Mahasiswa",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    // Tombol Notifikasi Chat Perizinan (Selaras Warna Biru/Sky)
                    Box(modifier = Modifier.padding(end = 4.dp)) {
                        FilledTonalButton(
                            onClick = { showChatPerizinanDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color(0xFF2563EB).copy(alpha = 0.25f),
                                contentColor = Color(0xFFBAE6FD)
                            ),
                            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f))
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
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // =========================================================================
            // 1. KARTU PROFIL ANGGOTA ("HALO, [NAMA]") DI PALING ATAS
            // =========================================================================
            item {
                Spacer(modifier = Modifier.height(2.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(brush = memberWaveBrush)
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Avatar Inisial Bulat Elegan
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.25f))
                                        .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = getInitials(memberUser.name),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Halo, ${memberUser.name}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "NIM: ${memberUser.nim}",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = memberUser.divisionName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFBAE6FD)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .border(0.8.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "ANGGOTA",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // 2. FITUR NOTIFIKASI & CHAT PERIZINAN TEPAT DI BAWAH KARTU PROFIL
            // Warna diselaraskan dengan tema deep slate/blue harmonis
            // =========================================================================
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showChatPerizinanDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0284C7).copy(alpha = 0.25f))
                                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("IZIN", fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, color = Color(0xFFBAE6FD))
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
                                "Ketuk untuk mengajukan surat izin tidak hadir rapat"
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
                            text = "Kirim Izin >",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF38BDF8)
                        )
                    }
                }
            }

            // =========================================================================
            // 3. FITUR ABSENSI TIAP DIVISI TEPAT DI BAWAH CHAT PERIZINAN
            // Warna diselaraskan dengan tema deep slate/blue harmonis
            // =========================================================================
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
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
                            Button(
                                onClick = { showAbsensiDialog = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp),
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                            ) {
                                Text("Isi Absen", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Filter Divisi Cepat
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
            }

            // SECTION: STATUS IURAN KAS SAYA & TOTAL KAS DIVISI (BENDAHARA)
            item {
                val myDivIuranList = dashboardViewModel.iuranList.filter {
                    it.divisionName.contains(memberUser.divisionName, ignoreCase = true) ||
                    memberUser.divisionName.contains(it.divisionName, ignoreCase = true)
                }
                val myDivLunas = myDivIuranList.filter { it.status == "LUNAS" }.sumOf { it.jumlahIuran }
                val myDivTunggakan = myDivIuranList.filter { it.status != "LUNAS" }.sumOf { it.jumlahIuran }
                val myDivCountLunas = myDivIuranList.count { it.status == "LUNAS" }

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
                            Column {
                                Text(
                                    text = "Status Iuran Kas Saya",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Dikelola & diverifikasi oleh Bendahara Divisi",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            val isLunas = myIuran?.status == "LUNAS"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isLunas) Color(0xFFDCFCE7) else Color(0xFFFEF3C7))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isLunas) "LUNAS" else "BELUM LUNAS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLunas) Color(0xFF166534) else Color(0xFF92400E)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Periode: ${myIuran?.bulan ?: "November 2026"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatRupiah(myIuran?.jumlahIuran ?: 20000L),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Box Rekapitulasi Kas Divisi Saya
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF0FDF4),
                            border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total Kas ${memberUser.divisionName}:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color(0xFF166534)
                                    )
                                    Text(
                                        text = formatRupiah(myDivLunas),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF15803D)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Kepatuhan: $myDivCountLunas dari ${myDivIuranList.size} Anggota Lunas",
                                        fontSize = 11.sp,
                                        color = Color(0xFF166534)
                                    )
                                    if (myDivTunggakan > 0) {
                                        Text(
                                            text = "Tunggakan: ${formatRupiah(myDivTunggakan)}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFB45309)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION: HASIL RAPAT DIVISI SAYA (DIUNGGAH SEKRETARIS)
            item {
                Text(
                    text = "Hasil Rapat Divisi (Diunggah Sekretaris)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (divisionNotulensi.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada arsip notulensi rapat untuk divisi kamu.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(divisionNotulensi) { n ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = n.judulRapat,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = n.tanggal,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = n.isiNotulensi,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFEFF6FF))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sekretaris: ${n.namaSekretaris}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF1E40AF)
                                )
                                Text(
                                    text = "Lihat: ${n.namaFileLampiran}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2563EB),
                                    modifier = Modifier.clickable {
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
                                )
                            }
                        }
                    }
                }
            }

            // SECTION: PENGUMUMAN TERBARU
            item {
                Text(
                    text = "Papan Pengumuman Resmi",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(announcements) { ann ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = ann.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = ann.date,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ann.content,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // SECTION: AGENDA KEGIATAN
            item {
                Text(
                    text = "Agenda Kegiatan Mendatang",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(events) { ev ->
                val isJoined = joinedEventIds.contains(ev.id)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = ev.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Waktu: ${ev.date}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Lokasi: ${ev.location}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (isJoined) {
                            FilledTonalButton(
                                onClick = {
                                    joinedEventIds = joinedEventIds - ev.id
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Terdaftar (Klik untuk batal)")
                            }
                        } else {
                            Button(
                                onClick = {
                                    joinedEventIds = joinedEventIds + ev.id
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Konfirmasi Hadir / Daftar")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // =========================================================================
    // DIALOG: CHAT & FORMULIR SURAT PERIZINAN KEHADIRAN (ANGGOTA)
    // =========================================================================
    if (showChatPerizinanDialog) {
        var inputAgenda by remember { mutableStateOf("Rapat Pleno & Koordinasi") }
        var inputTanggal by remember { mutableStateOf("23 Nov 2026") }
        var inputJam by remember { mutableStateOf("16:00 WIB") }
        var inputAlasan by remember { mutableStateOf("") }
        var inputTipe by remember { mutableStateOf("Izin Kuliah") }

        AlertDialog(
            onDismissRequest = { showChatPerizinanDialog = false },
            title = {
                Column {
                    Text("Chat & Surat Perizinan Kehadiran", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Pemberitahuan ketidakhadiran rapat (tanggal & jam)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    Text("Kirim Surat Izin Saya:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)

                    OutlinedTextField(
                        value = inputAgenda,
                        onValueChange = { inputAgenda = it },
                        label = { Text("Agenda Rapat") },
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
                                        senderName = memberUser.name,
                                        senderNim = memberUser.nim,
                                        divisionName = memberUser.divisionName,
                                        tanggal = inputTanggal.trim(),
                                        jam = inputJam.trim(),
                                        agenda = inputAgenda.trim(),
                                        alasan = inputAlasan.trim(),
                                        tipeIzin = inputTipe,
                                        status = "Menunggu",
                                        waktuKirim = "16:25 WIB"
                                    )
                                ) {
                                    inputAlasan = ""
                                }
                                dashboardViewModel.checkinPresensi(
                                    CheckinPresensiRequest(
                                        namaAnggota = memberUser.name,
                                        nim = memberUser.nim,
                                        divisionName = memberUser.divisionName,
                                        tanggal = inputTanggal.trim(),
                                        jamPresensi = inputJam.trim(),
                                        agendaKegiatan = inputAgenda.trim(),
                                        statusKehadiran = "IZIN"
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Kirim Permohonan Izin", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(4.dp))

                    Text("Riwayat Chat Perizinan Anggota:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)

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

                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFEFF6FF))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Tdk Hadir: ${p.tanggal} (${p.jam}) - ${p.agenda}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = Color(0xFF1D4ED8)
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Alasan: \"${p.alasan}\"",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 15.sp
                                )
                            }
                        }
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
    // DIALOG: PRESENSI & ABSENSI KEHADIRAN (ANGGOTA)
    // =========================================================================
    if (showAbsensiDialog) {
        val myAbsen = absensiList.find { it.nim == memberUser.nim }

        AlertDialog(
            onDismissRequest = { showAbsensiDialog = false },
            title = {
                Column {
                    Text("Presensi Kehadiran Anggota", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Konfirmasi kehadiran kamu untuk rapat hari ini", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF0FDF4),
                        border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Status Presensi Kamu Saat Ini:", fontSize = 11.sp, color = Color(0xFF166534))
                            Text(
                                text = myAbsen?.statusKehadiran ?: "BELUM PRESENSI",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = if (myAbsen?.statusKehadiran == "HADIR") Color(0xFF15803D) else Color(0xFFB45309)
                            )
                            Text(
                                text = "Waktu Presensi: ${myAbsen?.jamPresensi ?: "-"} (Tgl: 23 Nov 2026)",
                                fontSize = 11.sp,
                                color = Color(0xFF166534)
                            )
                        }
                    }

                    Text("Pilih Status Kehadiran Kamu:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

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
                                        tanggal = "23 Nov 2026",
                                        jamPresensi = "16:25 WIB",
                                        agendaKegiatan = "Rapat Pleno BPH & Divisi",
                                        statusKehadiran = "HADIR"
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("HADIR", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                dashboardViewModel.checkinPresensi(
                                    CheckinPresensiRequest(
                                        namaAnggota = memberUser.name,
                                        nim = memberUser.nim,
                                        divisionName = memberUser.divisionName,
                                        tanggal = "23 Nov 2026",
                                        jamPresensi = "16:25 WIB",
                                        agendaKegiatan = "Rapat Pleno BPH & Divisi",
                                        statusKehadiran = "SAKIT"
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("SAKIT", fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            showAbsensiDialog = false
                            showChatPerizinanDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ajukan Izin via Chat Perizinan", fontSize = 12.sp)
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
}
