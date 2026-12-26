@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.shafin.spendr.ui.screens

import android.app.Application
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shafin.spendr.R
import com.shafin.spendr.SpendrApp
import com.shafin.spendr.data.settings.AppSettings
import com.shafin.spendr.data.settings.ThemeMode
import com.shafin.spendr.ui.SoftCard
import com.shafin.spendr.ui.theme.AccentOptions
import com.shafin.spendr.ui.toState
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SpendrApp).settings
    val settings = repo.settings.toState(this, AppSettings())

    fun setTheme(m: ThemeMode) { viewModelScope.launch { repo.setTheme(m) } }
    fun setAccent(i: Int) { viewModelScope.launch { repo.setAccent(i) } }
    fun setIncome(on: Boolean) { viewModelScope.launch { repo.setIncomeEnabled(on) } }
}

private fun currentLanguageTag(): String? {
    val l = AppCompatDelegate.getApplicationLocales()
    return if (l.isEmpty) null else l[0]?.language
}

private fun applyLanguage(tag: String?) {
    AppCompatDelegate.setApplicationLocales(
        if (tag == null) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag)
    )
}

@StringRes
private fun themeLabel(m: ThemeMode) = when (m) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

@Composable
fun SettingsScreen(vm: SettingsViewModel = viewModel()) {
    val s by vm.settings.collectAsStateWithLifecycle()
    var lang by remember { mutableStateOf(currentLanguageTag()) }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val ctx = LocalContext.current
    val version = remember {
        runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: ""
    }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_settings)) }) }) { pad ->
        Column(
            Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SoftCard {
                Text(stringResource(R.string.appearance), style = MaterialTheme.typography.titleMedium)
                Spacer12()
                Text(
                    stringResource(R.string.theme),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = s.themeMode == mode,
                            onClick = { vm.setTheme(mode) },
                            label = { Text(stringResource(themeLabel(mode))) }
                        )
                    }
                }
                Spacer12()
                Text(
                    stringResource(R.string.accent_color),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    Modifier.padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AccentOptions.forEachIndexed { i, opt ->
                        val name = stringResource(opt.nameRes)
                        val selected = s.accentIndex == i
                        Box(
                            Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(if (isDark) opt.dark else opt.light)
                                .then(
                                    if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable { vm.setAccent(i) }
                                .semantics { contentDescription = name },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = if (isDark) Color.Black else Color.White
                                )
                            }
                        }
                    }
                }
            }

            SoftCard {
                Text(stringResource(R.string.language), style = MaterialTheme.typography.titleMedium)
                Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = lang == null,
                        onClick = { lang = null; applyLanguage(null) },
                        label = { Text(stringResource(R.string.language_system)) }
                    )
                    FilterChip(
                        selected = lang == "en",
                        onClick = { lang = "en"; applyLanguage("en") },
                        label = { Text("English") }
                    )
                    FilterChip(
                        selected = lang == "bn",
                        onClick = { lang = "bn"; applyLanguage("bn") },
                        label = { Text("বাংলা") }
                    )
                }
            }

            SoftCard {
                Text(stringResource(R.string.features), style = MaterialTheme.typography.titleMedium)
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(stringResource(R.string.income_tracking), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            stringResource(R.string.income_tracking_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = s.incomeEnabled, onCheckedChange = { vm.setIncome(it) })
                }
            }

            SoftCard {
                Text(stringResource(R.string.about), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.about_desc),
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (version.isNotEmpty()) {
                    Text(
                        stringResource(R.string.version_label, version),
                        Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@Composable
private fun Spacer12() {
    androidx.compose.foundation.layout.Spacer(Modifier.size(12.dp))
}
