package com.example.orgmanager.view

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.orgmanager.ui.theme.SinergiGradients
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.orgmanager.viewmodel.AuthViewModel
import com.example.orgmanager.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackClick: () -> Unit,
    authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var nameInput by remember { mutableStateOf("") }
    var nimInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("MEMBER") }

    val isEmailInvalid = emailInput.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(emailInput.trim()).matches()
    val isPasswordTooShort = passwordInput.isNotEmpty() && passwordInput.trim().length < 8

    val divisions = remember {
        listOf(
            "Ketua & BPH",
            "Divisi Kominfo",
            "Divisi PSDM",
            "Divisi Hubungan Masyarakat",
            "Divisi Dana Usaha",
            "Divisi Minat & Bakat"
        )
    }
    var selectedDivision by remember { mutableStateOf(divisions[1]) }
    var isDivisionExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val shownError = errorMessage ?: authViewModel.errorMessage

    Scaffold(
        topBar = {
            SinergiTopBar(
                title = "Daftar Akun",
                canNavigateBack = true,
                onNavigateUp = onBackClick
            )
        }
    ) { innerPadding ->
        SinergiGradientBackground(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SinergiGlossyCard(
                    accentGradient = SinergiGradients.BrandHeader,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                    Text(
                        text = "Buat Akun SINERGI",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Daftarkan akun anggota atau pengurus organisasi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!shownError.isNullOrBlank()) {
                        ErrorBanner(message = shownError)
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            errorMessage = null
                            authViewModel.clearError()
                        },
                        label = { Text("Nama Lengkap") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nimInput,
                        onValueChange = {
                            nimInput = it
                            errorMessage = null
                            authViewModel.clearError()
                        },
                        label = { Text("NIM") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = {
                            emailInput = it
                            errorMessage = null
                            authViewModel.clearError()
                        },
                        label = { Text("Email Aktif") },
                        placeholder = { Text("contoh@student.umy.ac.id") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        isError = isEmailInvalid,
                        supportingText = {
                            if (isEmailInvalid) {
                                Text("Format email tidak valid", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = {
                            phoneInput = it
                            errorMessage = null
                            authViewModel.clearError()
                        },
                        label = { Text("No. Telepon / WhatsApp") },
                        placeholder = { Text("08xxxxxxxxxx") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = isDivisionExpanded,
                        onExpandedChange = { isDivisionExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedDivision,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Divisi") },
                            leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDivisionExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = isDivisionExpanded,
                            onDismissRequest = { isDivisionExpanded = false }
                        ) {
                            divisions.forEach { div ->
                                DropdownMenuItem(
                                    text = { Text(div) },
                                    onClick = {
                                        selectedDivision = div
                                        isDivisionExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedRole == "MEMBER",
                            onClick = { selectedRole = "MEMBER" },
                            label = { Text("Anggota") }
                        )
                        FilterChip(
                            selected = selectedRole == "ADMIN",
                            onClick = { selectedRole = "ADMIN" },
                            label = { Text("Pengurus") }
                        )
                    }

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            errorMessage = null
                            authViewModel.clearError()
                        },
                        label = { Text("Password") },
                        isError = isPasswordTooShort,
                        supportingText = {
                            Text(
                                text = if (isPasswordTooShort) {
                                    "Password minimal 8 karakter"
                                } else {
                                    "Minimal 8 karakter"
                                },
                                color = if (isPasswordTooShort) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Default.VisibilityOff
                                    } else {
                                        Icons.Default.Visibility
                                    },
                                    contentDescription = "Tampilkan password"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = confirmPasswordInput,
                        onValueChange = {
                            confirmPasswordInput = it
                            errorMessage = null
                            authViewModel.clearError()
                        },
                        label = { Text("Konfirmasi Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    SinergiGlossyButton(
                        onClick = {
                            val cleanName = nameInput.trim()
                            val cleanNim = nimInput.trim()
                            val cleanEmail = emailInput.trim()
                            val cleanPhone = phoneInput.trim()
                            val cleanPassword = passwordInput.trim()
                            val cleanConfirm = confirmPasswordInput.trim()

                            if (cleanName.isBlank() || cleanNim.isBlank() || cleanEmail.isBlank() || cleanPhone.isBlank() || cleanPassword.isBlank()) {
                                errorMessage = "Semua kolom formulir pendaftaran wajib diisi"
                                return@SinergiGlossyButton
                            }
                            if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                                errorMessage = "Format email tidak valid"
                                return@SinergiGlossyButton
                            }
                            if (cleanPassword.length < 8) {
                                errorMessage = "Password minimal harus terdiri dari 8 karakter"
                                return@SinergiGlossyButton
                            }
                            if (cleanPassword != cleanConfirm) {
                                errorMessage = "Password dan konfirmasi password tidak cocok"
                                return@SinergiGlossyButton
                            }

                            errorMessage = null
                            authViewModel.register(
                                name = cleanName,
                                nim = cleanNim,
                                email = cleanEmail,
                                noTelepon = cleanPhone,
                                password = cleanPassword,
                                role = selectedRole,
                                divisionName = selectedDivision,
                                onSuccess = onRegisterSuccess
                            )
                        },
                        enabled = !authViewModel.isLoading,
                        gradientColors = SinergiGradients.PrimaryButton,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (authViewModel.isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = "Daftar Sekarang",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Sudah punya akun?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onBackClick) {
                    Text("Masuk Sekarang", fontWeight = FontWeight.Bold)
                }
            }
        }
        }
    }
}
