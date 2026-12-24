package com.shafin.spendr

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shafin.spendr.data.settings.AppSettings
import com.shafin.spendr.ui.SpendrRoot
import com.shafin.spendr.ui.theme.SpendrTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as SpendrApp
        setContent {
            val settings by app.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            SpendrTheme(settings.themeMode, settings.accentIndex) {
                SpendrRoot()
            }
        }
    }
}
