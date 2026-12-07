package com.example.orgmanager.ui.screens.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.orgmanager.ui.viewmodel.AuthViewModel
import com.example.orgmanager.ui.viewmodel.SinergiViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackClick: () -> Unit,
    authViewModel: AuthViewModel = viewModel(factory = SinergiViewModelFactory.Factory)
) {
    var nameInput by remember { mutableStateOf("") }
    var nimInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("MEMBER") }

    val divisions = listOf(
        "BPH (Pengurus Inti)",
        "Divisi Kominfo",
        "Divisi PSDM",
        "Divisi Hubungan Masyarakat",
        "Divisi Dana Usaha",
        "Divisi Minat & Bakat"
    )
    var selectedDivision by remember { mutableStateOf(divisions[1]) }
    var isDivisionMenuOpen by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Anggota Baru") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text("<", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                        text = "Formulir Pendaftaran",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Lengkapi data diri untuk bergabung dalam organisasi",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Field Nama Lengkap
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            errorMessage = null
                        },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Field NIM
                    OutlinedTextField(
                        value = nimInput,
                        onValueChange = {
                            nimInput = it
                            errorMessage = null
                        },
                        label = { Text("Nomor Induk Mahasiswa (NIM)") },
                        leadingIcon = { Text("ID", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Pilihan Divisi
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedDivision,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilihan Divisi") },
                            trailingIcon = {
                                Text(
                                    text = if (isDivisionMenuOpen) "▲" else "▼",
                                    modifier = Modifier.clickable { isDivisionMenuOpen = !isDivisionMenuOpen },
                                    fontSize = 12.sp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isDivisionMenuOpen = true }
                        )
                        DropdownMenu(
                            expanded = isDivisionMenuOpen,
                            onDismissRequest = { isDivisionMenuOpen = false }
                        ) {
                            divisions.forEach { div ->
                                DropdownMenuItem(
                                    text = { Text(div) },
                                    onClick = {
                                        selectedDivision = div
                                        isDivisionMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Pilihan Role
                    Text(
                        text = "Peran / Hak Akses:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedRole == "MEMBER",
                            onClick = { selectedRole = "MEMBER" },
                            label = { Text("Anggota") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = selectedRole == "ADMIN",
                            onClick = { selectedRole = "ADMIN" },
                            label = { Text("Pengurus") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Kata Sandi
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            errorMessage = null
                        },
                        label = { Text("Kata Sandi (Minimal 6 karakter)") },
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

                    Spacer(modifier = Modifier.height(12.dp))

                    // Konfirmasi Kata Sandi
                    OutlinedTextField(
                        value = confirmPasswordInput,
                        onValueChange = {
                            confirmPasswordInput = it
                            errorMessage = null
                        },
                        label = { Text("Konfirmasi Kata Sandi") },
                        leadingIcon = { Text("KEY", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            TextButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                                Text(
                                    text = if (isConfirmPasswordVisible) "Sembunyi" else "Lihat",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val displayedError = errorMessage ?: authViewModel.errorMessage
                    if (displayedError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = displayedError,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val cleanName = nameInput.trim()
                            val cleanNim = nimInput.trim()
                            val cleanPassword = passwordInput.trim()
                            val cleanConfirm = confirmPasswordInput.trim()

                            if (cleanName.isBlank() || cleanNim.isBlank() || cleanPassword.isBlank()) {
                                errorMessage = "Semua kolom formulir pendaftaran wajib diisi"
                                return@Button
                            }
                            if (cleanPassword.length < 6) {
                                errorMessage = "Kata sandi minimal harus terdiri dari 6 karakter"
                                return@Button
                            }
                            if (cleanPassword != cleanConfirm) {
                                errorMessage = "Kata sandi dan konfirmasi kata sandi tidak cocok"
                                return@Button
                            }

                            errorMessage = null
                            authViewModel.register(
                                name = cleanName,
                                nim = cleanNim,
                                password = cleanPassword,
                                role = selectedRole,
                                divisionName = selectedDivision,
                                onSuccess = onRegisterSuccess
                            )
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
                                text = "Daftar Sekarang",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sudah punya akun? ",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onBackClick) {
                    Text("Masuk Disini", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
