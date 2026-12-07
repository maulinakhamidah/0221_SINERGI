package com.example.orgmanager.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.orgmanager.ui.viewmodel.AuthViewModel
import com.example.orgmanager.ui.viewmodel.SinergiViewModelFactory

/**
 * Logo Kreatif & Modern Aplikasi SINERGI
 * Menggabungkan siluet monogram "S" futuristik dengan 3 simpul jaringan (Nodes)
 * yang melambangkan sinergi dan kolaborasi antar Anggota, Divisi, dan Pengurus.
 */
@Composable
fun SinergiCreativeLogo(
    modifier: Modifier = Modifier,
    size: Dp = 82.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(22.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF3B82F6), // Electric Blue
                        Color(0xFF1E40AF), // Deep Indigo
                        Color(0xFF0F172A)  // Dark Slate
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(250f, 250f)
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF93C5FD).copy(alpha = 0.8f),
                        Color(0xFF3B82F6).copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(22.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        // Inner subtle ambient glow
        Box(
            modifier = Modifier
                .size(size * 0.75f)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f))
        )

        // Custom Canvas Drawing: Monogram "S" + Synergy Nodes
        Canvas(modifier = Modifier.size(size * 0.58f)) {
            val w = this.size.width
            val h = this.size.height

            // Path Monogram 'S' bergaya ribbon modern
            val sPath = Path().apply {
                moveTo(w * 0.80f, h * 0.24f)
                cubicTo(
                    w * 0.80f, h * 0.06f,
                    w * 0.20f, h * 0.06f,
                    w * 0.20f, h * 0.36f
                )
                cubicTo(
                    w * 0.20f, h * 0.54f,
                    w * 0.80f, h * 0.46f,
                    w * 0.80f, h * 0.64f
                )
                cubicTo(
                    w * 0.80f, h * 0.94f,
                    w * 0.20f, h * 0.94f,
                    w * 0.20f, h * 0.76f
                )
            }

            // Glow Path Layer di belakang
            drawPath(
                path = sPath,
                color = Color(0xFF38BDF8).copy(alpha = 0.4f),
                style = Stroke(
                    width = 8.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Main Gradient Path Layer
            drawPath(
                path = sPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF67E8F9), // Bright Cyan
                        Color(0xFF60A5FA), // Sky Blue
                        Color.White        // Crisp White
                    )
                ),
                style = Stroke(
                    width = 4.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // 3 Simpul Sinergi (Synergy Nodes) yang mewakili 3 pilar: Anggota, Divisi, Pengurus
            val node1 = Offset(w * 0.80f, h * 0.24f) // Ujung Atas
            val nodeCenter = Offset(w * 0.50f, h * 0.50f) // Titik Temu Pusat
            val node3 = Offset(w * 0.20f, h * 0.76f) // Ujung Bawah

            listOf(node1, nodeCenter, node3).forEach { pt ->
                // Outer halo
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = 0.35f),
                    radius = 5.5.dp.toPx(),
                    center = pt
                )
                // Solid node core
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    authViewModel: AuthViewModel = viewModel(factory = SinergiViewModelFactory.Factory)
) {
    // Kredensial default: Admin (Maulina Khamidah)
    var nimInput by remember { mutableStateOf("20240140221") }
    var passwordInput by remember { mutableStateOf("admin123") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("ADMIN") }
    var localError by remember { mutableStateOf<String?>(null) }
    val errorMessage = localError ?: authViewModel.errorMessage
    var showServerDialog by remember { mutableStateOf(false) }

    if (showServerDialog) {
        var urlInput by remember { mutableStateOf(authViewModel.currentServerUrl()) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text("Alamat Server Backend") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Emulator: http://10.0.2.2:3000/api/\nHP USB (adb reverse): http://127.0.0.1:3000/api/",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("Base URL API") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    authViewModel.updateServerUrl(urlInput)
                    showServerDialog = false
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) { Text("Batal") }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header Logo Kreatif & Modern SINERGI
            SinergiCreativeLogo()

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "SINERGI",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Sistem Informasi & Manajemen Organisasi",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Main Card Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Masuk ke Akun",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Pilihan Role (Admin vs Anggota - Tanpa Emoji)
                    Text(
                        text = "Masuk Sebagai:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedRole == "ADMIN",
                            onClick = {
                                selectedRole = "ADMIN"
                                nimInput = "20240140221"
                                passwordInput = "admin123"
                                localError = null
                                authViewModel.clearError()
                            },
                            label = { Text("Admin") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = selectedRole == "MEMBER",
                            onClick = {
                                selectedRole = "MEMBER"
                                nimInput = "20240140101"
                                passwordInput = "member123"
                                localError = null
                                authViewModel.clearError()
                            },
                            label = { Text("Anggota") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Field NIM
                    OutlinedTextField(
                        value = nimInput,
                        onValueChange = {
                            nimInput = it
                            localError = null
                            authViewModel.clearError()
                        },
                        label = { Text("Nomor Induk Mahasiswa (NIM)") },
                        leadingIcon = { Text("ID", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Field Password dengan Visibility Toggle (Lihat / Sembunyi)
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            localError = null
                            authViewModel.clearError()
                        },
                        label = { Text("Kata Sandi") },
                        leadingIcon = { Text("KEY", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            TextButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Text(
                                    text = if (isPasswordVisible) "Sembunyi" else "Lihat",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage ?: "",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Tombol Login dengan Backend REST API + JWT
                    Button(
                        onClick = {
                            val cleanNim = nimInput.trim()
                            val cleanPassword = passwordInput.trim()

                            if (cleanNim.isBlank() || cleanPassword.isBlank()) {
                                localError = "NIM dan kata sandi wajib diisi"
                                return@Button
                            }
                            localError = null
                            authViewModel.login(cleanNim, cleanPassword, onLoginSuccess)
                        },
                        enabled = !authViewModel.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (authViewModel.isLoading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Masuk Sekarang",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    TextButton(
                        onClick = { showServerDialog = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Pengaturan Server (${authViewModel.currentServerUrl()})",
                            fontSize = 11.sp
                        )
                    }

                    // Petunjuk Akun Demo Terdaftar
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Petunjuk Akun Uji Coba:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Admin: NIM 20240140221 | Sandi: admin123 (Maulina)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "• Anggota: NIM 20240140101 | Sandi: member123 (Arsyad)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Navigasi ke Halaman Register
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Belum terdaftar? ",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onNavigateToRegister) {
                    Text(
                        text = "Daftar Anggota Baru",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
