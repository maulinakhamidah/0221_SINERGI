package com.example.orgmanager.view

import java.io.File

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.orgmanager.ui.theme.SinergiGradients
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.orgmanager.modeldata.DetailNotulensiUiState
import com.example.orgmanager.repositori.LocalFileStorage
import com.example.orgmanager.viewmodel.DetailNotulensiViewModel
import com.example.orgmanager.viewmodel.PenyediaViewModel

@Composable
fun DetailNotulensiScreen(
    isAdmin: Boolean,
    onNavigateBack: () -> Unit,
    onDeletedSuccess: () -> Unit,
    viewModel: DetailNotulensiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val semantic = rememberSinergiSemanticColors()
    val uiState = viewModel.uiState
    var showDeleteDialog by remember { mutableStateOf(false) }
    var previewLocalFile by remember { mutableStateOf<File?>(null) }

    previewLocalFile?.let { file ->
        LocalFilePreviewDialog(
            file = file,
            onDismiss = { previewLocalFile = null }
        )
    }

    if (showDeleteDialog && uiState is DetailNotulensiUiState.Success) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Notulensi") },
            text = { Text("Yakin ingin menghapus notulensi \"${uiState.notulensi.judulRapat}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteNotulensi(onDeletedSuccess)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            SinergiTopBar(
                title = "Detail Notulensi",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack,
                actions = {
                    if (isAdmin && uiState is DetailNotulensiUiState.Success) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        SinergiGradientBackground(modifier = Modifier.padding(innerPadding)) {
            when (uiState) {
                is DetailNotulensiUiState.Loading -> {
                    LoadingScreenState(
                        message = "Memuat detail notulensi..."
                    )
                }
                is DetailNotulensiUiState.Error -> {
                    ErrorScreenState(
                        message = uiState.message,
                        onRetry = viewModel::loadDetail
                    )
                }
                is DetailNotulensiUiState.Success -> {
                    val n = uiState.notulensi
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SinergiGlossyCard(
                            accentGradient = SinergiGradients.VioletPink,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Text(
                                    text = n.tanggal,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = n.judulRapat,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sekretaris: ${n.namaSekretaris}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Text(
                                text = n.isiNotulensi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            SinergiGlossyOutlinedButton(
                                onClick = {
                                    previewLocalFile = LocalFileStorage.resolveOrGenerateNotulensiFile(context, n)
                                },
                                borderColors = SinergiGradients.VioletPink,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Buka Lampiran (${n.namaFileLampiran})")
                            }

                            SinergiGlossyButton(
                                onClick = {
                                    val saved = LocalFileStorage.saveNotulensiPdfLocally(context, n)
                                    previewLocalFile = saved
                                    Toast.makeText(context, "PDF disimpan lokal: ${saved.name}", Toast.LENGTH_SHORT).show()
                                },
                                gradientColors = SinergiGradients.VioletPink,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Simpan & Buka PDF Lokal",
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
    }
}
