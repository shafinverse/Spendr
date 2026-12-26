@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class)

package com.shafin.spendr.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shafin.spendr.R
import com.shafin.spendr.SpendrApp
import com.shafin.spendr.data.DateRanges
import com.shafin.spendr.data.db.TransactionType
import com.shafin.spendr.ui.CategoryBubble
import com.shafin.spendr.ui.DonutChart
import com.shafin.spendr.ui.EmptyState
import com.shafin.spendr.ui.SoftCard
import com.shafin.spendr.ui.StatCard
import com.shafin.spendr.ui.displayName
import com.shafin.spendr.ui.parseColor
import com.shafin.spendr.ui.rememberTakaFormatter
import com.shafin.spendr.ui.toState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import java.text.NumberFormat

enum class Period { WEEK, MONTH }

class ReportsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SpendrApp).repository
    val period = MutableStateFlow(Period.MONTH)
    val totals = period.flatMapLatest { p ->
        repo.categoryTotals(
            TransactionType.EXPENSE,
            if (p == Period.WEEK) DateRanges.thisWeek() else DateRanges.thisMonth()
        )
    }.toState(this, emptyList())
    val categories = repo.allCategories().toState(this, emptyList())

    fun setPeriod(p: Period) {
        period.value = p
    }
}

@Composable
fun ReportsScreen(vm: ReportsViewModel = viewModel()) {
    val totals by vm.totals.collectAsStateWithLifecycle()
    val cats by vm.categories.collectAsStateWithLifecycle()
    val period by vm.period.collectAsStateWithLifecycle()
    val catMap = remember(cats) { cats.associateBy { it.id } }
    val fmt = rememberTakaFormatter()
    val locale = LocalConfiguration.current.locales[0]
    val percent = remember(locale) { NumberFormat.getPercentInstance(locale) }

    val grand = totals.sumOf { it.total }
    val days = if (period == Period.WEEK) DateRanges.daysElapsedInWeek() else DateRanges.daysElapsedInMonth()
    val outline = MaterialTheme.colorScheme.outline

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_reports)) }) }) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = period == Period.WEEK,
                        onClick = { vm.setPeriod(Period.WEEK) },
                        label = { Text(stringResource(R.string.this_week)) }
                    )
                    FilterChip(
                        selected = period == Period.MONTH,
                        onClick = { vm.setPeriod(Period.MONTH) },
                        label = { Text(stringResource(R.string.this_month)) }
                    )
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(stringResource(R.string.total), fmt(grand), Icons.Outlined.Receipt, Modifier.weight(1f))
                    StatCard(
                        stringResource(R.string.daily_average),
                        fmt(if (days > 0) grand / days else 0.0),
                        Icons.Outlined.TrendingUp,
                        Modifier.weight(1f)
                    )
                }
            }
            item {
                SoftCard {
                    Text(stringResource(R.string.spending_by_category), style = MaterialTheme.typography.titleMedium)
                    if (totals.isEmpty()) {
                        EmptyState(
                            stringResource(R.string.no_spending),
                            stringResource(R.string.empty_body),
                            Icons.Outlined.PieChart
                        )
                    } else {
                        Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                            DonutChart(
                                slices = totals.map { t ->
                                    val color = catMap[t.categoryId]?.let { parseColor(it.colorHex) } ?: outline
                                    Pair((t.total / grand).toFloat(), color)
                                },
                                modifier = Modifier.size(220.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        stringResource(R.string.total),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(fmt(grand), style = MaterialTheme.typography.titleLarge)
                                }
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            totals.forEach { t ->
                                val cat = catMap[t.categoryId]
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CategoryBubble(cat, size = 36.dp)
                                    Column(Modifier.weight(1f)) {
                                        Text(cat?.displayName() ?: "", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            percent.format((t.total / grand)),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(fmt(t.total), style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
