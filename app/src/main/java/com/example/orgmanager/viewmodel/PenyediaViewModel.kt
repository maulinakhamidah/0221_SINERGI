package com.example.orgmanager.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.orgmanager.SinergiApplication

fun CreationExtras.sinergiApplication(): SinergiApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SinergiApplication)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val app = sinergiApplication()
            AuthViewModel(
                repository = app.container.repository,
                sessionManager = app.container.sessionManager
            )
        }
        initializer {
            val app = sinergiApplication()
            DashboardViewModel(
                repository = app.container.repository,
                sessionManager = app.container.sessionManager
            )
        }
        initializer {
            val app = sinergiApplication()
            EntryKegiatanViewModel(
                repository = app.container.repository
            )
        }
        initializer {
            val app = sinergiApplication()
            EditKegiatanViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repository = app.container.repository
            )
        }
        initializer {
            val app = sinergiApplication()
            DetailNotulensiViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repository = app.container.repository
            )
        }
    }
}
