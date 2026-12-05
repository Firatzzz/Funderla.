package com.funderla

import android.app.Application
import com.funderla.data.AppDataStore
import com.funderla.data.SettingsDataStore

class FunderlaApp : Application() {
    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(applicationContext)
    }

    val appDataStore: AppDataStore by lazy {
        AppDataStore(applicationContext)
    }
}
