package com.shafin.spendr

import android.app.Application
import com.shafin.spendr.data.SpendrRepository
import com.shafin.spendr.data.db.SpendrDatabase
import com.shafin.spendr.data.settings.SettingsRepository

class SpendrApp : Application() {
    val database by lazy { SpendrDatabase.get(this) }
    val repository by lazy { SpendrRepository(database) }
    val settings by lazy { SettingsRepository(this) }
}
