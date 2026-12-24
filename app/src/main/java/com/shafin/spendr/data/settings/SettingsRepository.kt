package com.shafin.spendr.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentIndex: Int = 0,
    val incomeEnabled: Boolean = false
)

class SettingsRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme")
    private val accentKey = intPreferencesKey("accent")
    private val incomeKey = booleanPreferencesKey("income_enabled")

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            themeMode = runCatching { ThemeMode.valueOf(p[themeKey] ?: "SYSTEM") }
                .getOrDefault(ThemeMode.SYSTEM),
            accentIndex = p[accentKey] ?: 0,
            incomeEnabled = p[incomeKey] ?: false
        )
    }

    suspend fun setTheme(mode: ThemeMode) = context.dataStore.edit { it[themeKey] = mode.name }
    suspend fun setAccent(index: Int) = context.dataStore.edit { it[accentKey] = index }
    suspend fun setIncomeEnabled(on: Boolean) = context.dataStore.edit { it[incomeKey] = on }
}
