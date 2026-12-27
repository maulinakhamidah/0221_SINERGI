package com.example.orgmanager.view

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.orgmanager.viewmodel.EditKegiatanViewModel
import com.example.orgmanager.viewmodel.PenyediaViewModel

@Composable
fun EditKegiatanScreen(
    onNavigateBack: () -> Unit,
    onSavedSuccess: () -> Unit,
    viewModel: EditKegiatanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiState
    Scaffold(
        topBar = {
            SinergiTopBar(
                title = "Edit Agenda Kegiatan",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        when {
            uiState.isInitialLoading -> {
                LoadingScreenState(
                    message = "Memuat detail kegiatan...",
                    modifier = Modifier.padding(innerPadding)
                )
            }
            !uiState.loadError.isNullOrBlank() -> {
                ErrorScreenState(
                    message = uiState.loadError,
                    onRetry = viewModel::loadKegiatan,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            else -> {
                KegiatanFormBody(
                    uiState = uiState,
                    submitLabel = "Perbarui Kegiatan",
                    onValueChange = viewModel::updateForm,
                    onSubmit = { viewModel.updateKegiatan(onSavedSuccess) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
