@file:OptIn(ExperimentalMaterial3Api::class)

package com.shafin.spendr.ui.screens

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shafin.spendr.R
import com.shafin.spendr.SpendrApp
import com.shafin.spendr.data.DateRanges
import com.shafin.spendr.data.db.TransactionType
import com.shafin.spendr.data.settings.ThemeMode
import com.shafin.spendr.ui.BarChart
import com.shafin.spendr.ui.EmptyState
import com.shafin.spendr.ui.SoftCard
import com.shafin.spendr.ui.TransactionCard
import com.shafin.spendr.ui.rememberTakaFormatter
import com.shafin.spendr.ui.toState
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.math.abs

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val spendr = app as SpendrApp
    private val repo = spendr.repository

    val today = repo.total(TransactionType.EXPENSE, DateRanges.today()).toState(this, 0.0)
    val week = repo.total(TransactionType.EXPENSE, DateRanges.thisWeek()).toState(this, 0.0)
    val month = repo.total(TransactionType.EXPENSE, DateRanges.thisMonth()).toState(this, 0.0)
    val lastMonthSame = repo.total(TransactionType.EXPENSE, DateRanges.lastMonthSamePeriod()).toState(this, 0.0)
    val monthIncome = repo.total(TransactionType.INCOME, DateRanges.thisMonth()).toState(this, 0.0)
    val recent = repo.recent(5).toState(this, emptyList())
    val categories = repo.allCategories().toState(this, emptyList())
    val incomeEnabled = spendr.settings.settings.map { it.incomeEnabled }.toState(this, false)

    val last7 = repo.transactions(DateRanges.last7Days()).map { list ->
        val starts = DateRanges.last7DayStarts()
        val sums = DoubleArray(7)
        list.filter { it.type == TransactionType.EXPENSE }.forEach { t ->
            val i = starts.indexOfLast { s -> s <= t.date }
            if (i >= 0) sums[i] += t.amount
        }
        sums.toList()
    }.toState(this, List(7) { 0.0 })

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { spendr.settings.setTheme(mode) }
    }
}

@Composable
fun HomeScreen(onSeeAll: () -> Unit, onOpenReports: () -> Unit, vm: HomeViewModel = viewModel()) {
    val today by vm.today.collectAsStateWithLifecycle()
    val week by vm.week.collectAsStateWithLifecycle()
    val month by vm.month.collectAsStateWithLifecycle()
    val lastSame by vm.lastMonthSame.collectAsStateWithLifecycle()
    val monthIncome by vm.monthIncome.collectAsStateWithLifecycle()
    val recent by vm.recent.collectAsStateWithLifecycle()
    val cats by vm.categories.collectAsStateWithLifecycle()
    val incomeEnabled by vm.incomeEnabled.collectAsStateWithLifecycle()
    val last7 by vm.last7.collectAsStateWithLifecycle()
    val catMap = remember(cats) { cats.associateBy { it.id } }
    val fmt = rememberTakaFormatter()

    val locale = LocalConfiguration.current.locales[0]
    val isBn = locale.language == "bn"
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val headerDate = remember(locale) { SimpleDateFormat("EEE, d MMM", locale).format(Date()) }
    val itemDateFmt = remember(locale) { DateFormat.getDateInstance(DateFormat.MEDIUM, locale) }
    val dayLabels = remember(locale) {
        val f = SimpleDateFormat("EEE", locale)
        DateRanges.last7DayStarts().map { f.format(Date(it)) }
    }
    val percentFmt = remember(locale) {
        NumberFormat.getPercentInstance(locale).apply { maximumFractionDigits = 0 }
    }
    val compare: Pair<Boolean, Double>? =
        if (lastSame > 0) {
            val diff = (month - lastSame) / lastSame
            Pair(diff <= 0, abs(diff))
        } else null

    val scheme = MaterialTheme.colorScheme
    val brush = Brush.verticalGradient(
        colorStops = arrayOf(
            0f to scheme.primaryContainer,
            0.42f to scheme.background,
            1f to scheme.background
        )
    )

    Box(Modifier.fillMaxSize().background(brush)) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleButton(
                        onClick = {
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags(if (isBn) "en" else "bn")
                            )
                        },
                        description = stringResource(R.string.change_language)
                    ) {
                        Text(
                            if (isBn) "EN" else "বাং",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            headerDate,
                            Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    CircleButton(
                        onClick = { vm.setTheme(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK) },
                        description = stringResource(R.string.change_theme)
                    ) {
                        Icon(
                            if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            item {
                Column(
                    Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        stringResource(R.string.this_month_spend),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(fmt(month), style = MaterialTheme.typography.displayMedium)
                    if (compare != null) {
                        val below = compare.first
                        val color = if (below) Color(0xFF2E9E5B) else MaterialTheme.colorScheme.error
                        Row(
                            Modifier.padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                if (below) Icons.Outlined.TrendingDown else Icons.Outlined.TrendingUp,
                                contentDescription = null,
                                tint = color,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                stringResource(
                                    if (below) R.string.below_last_month else R.string.above_last_month,
                                    percentFmt.format(compare.second)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = color
                            )
                        }
                    }
                }
            }
            item {
                SoftCard {
                    SummaryRow(Icons.Outlined.Today, stringResource(R.string.today), fmt(today), onSeeAll)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SummaryRow(Icons.Outlined.CalendarViewWeek, stringResource(R.string.this_week), fmt(week), onOpenReports)
                    if (incomeEnabled) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SummaryRow(Icons.Outlined.Payments, stringResource(R.string.income), fmt(monthIncome), onSeeAll)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SummaryRow(Icons.Outlined.Savings, stringResource(R.string.balance), fmt(monthIncome - month), onSeeAll)
                    }
                }
            }
            item {
                SoftCard {
                    Text(stringResource(R.string.last_7_days), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(14.dp))
                    BarChart(last7, dayLabels)
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.recent_transactions),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextButton(onClick = onSeeAll) { Text(stringResource(R.string.see_all)) }
                }
            }
            if (recent.isEmpty()) {
                item {
                    SoftCard {
                        EmptyState(
                            stringResource(R.string.empty_title),
                            stringResource(R.string.empty_body),
                            Icons.Outlined.ReceiptLong
                        )
                    }
                }
            } else {
                items(recent, key = { it.id }) { tx ->
                    TransactionCard(
                        tx = tx,
                        category = catMap[tx.categoryId],
                        fmt = fmt,
                        dateText = itemDateFmt.format(Date(tx.date))
                    )
                }
            }
        }
    }
}

@Composable
private fun CircleButton(onClick: () -> Unit, description: String, content: @Composable () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(44.dp).semantics { contentDescription = description },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun SummaryRow(icon: ImageVector, label: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.titleSmall)
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
