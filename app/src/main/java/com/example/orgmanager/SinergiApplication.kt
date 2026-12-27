package com.example.orgmanager

import android.app.Application
import com.example.orgmanager.modeldata.OrgDataRepository
import com.example.orgmanager.repositori.ContainerApp
import com.example.orgmanager.repositori.ContainerDataApp

class SinergiApplication : Application() {
    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = ContainerDataApp(this)
        container.sessionManager.getSavedUser()?.let { saved ->
            OrgDataRepository.currentUser = saved
        }
    }
}
