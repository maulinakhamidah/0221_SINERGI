package com.example.orgmanager.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.orgmanager.ui.theme.SinergiGradients
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.orgmanager.modeldata.FormKegiatanUiState
import com.example.orgmanager.modeldata.KegiatanForm
import com.example.orgmanager.viewmodel.EntryKegiatanViewModel
import com.example.orgmanager.viewmodel.PenyediaViewModel

@Composable
fun EntryKegiatanScreen(
    onNavigateBack: () -> Unit,
    onSavedSuccess: () -> Unit,
    viewModel: EntryKegiatanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            SinergiTopBar(
                title = "Tambah Agenda Kegiatan",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        KegiatanFormBody(
            uiState = viewModel.uiState,
            submitLabel = "Simpan Kegiatan",
            onValueChange = viewModel::updateForm,
            onSubmit = { viewModel.saveKegiatan(onSavedSuccess) },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun KegiatanFormBody(
    uiState: FormKegiatanUiState,
    submitLabel: String,
    onValueChange: (KegiatanForm) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val form = uiState.form
    SinergiGradientBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SinergiGlossyCard(
                accentGradient = SinergiGradients.EmeraldTeal,
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Data Agenda Kegiatan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    val errorMsg = uiState.submitError ?: uiState.validationMessage
                    if (!errorMsg.isNullOrBlank()) {
                        ErrorBanner(message = errorMsg)
                    }

                    OutlinedTextField(
                        value = form.title,
                        onValueChange = { onValueChange(form.copy(title = it)) },
                        label = { Text("Nama Kegiatan") },
                        leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    SinergiDatePickerField(
                        value = form.date,
                        onDateSelected = { onValueChange(form.copy(date = it)) },
                        label = "Tanggal Pelaksanaan",
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = form.location,
                        onValueChange = { onValueChange(form.copy(location = it)) },
                        label = { Text("Lokasi Kegiatan") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Status Kegiatan",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    SinergiPillChipRow(
                        options = listOf("Direncanakan", "Berlangsung", "Selesai", "Dibatalkan"),
                        selectedOption = form.status.ifBlank { "Direncanakan" },
                        onSelect = { onValueChange(form.copy(status = it)) }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    SinergiGlossyButton(
                        onClick = onSubmit,
                        enabled = !uiState.isSubmitting,
                        gradientColors = SinergiGradients.EmeraldTeal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = submitLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
