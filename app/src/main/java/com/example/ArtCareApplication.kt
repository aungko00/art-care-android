package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.DoseRepository
import com.example.data.SettingsRepository

class ArtCareApplication : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var doseRepository: DoseRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        doseRepository = DoseRepository(database.doseDao())
        settingsRepository = SettingsRepository(this)
    }
}
