@file:OptIn(ExperimentalMaterial3Api::class)

package com.shafin.spendr.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shafin.spendr.R
import com.shafin.spendr.SpendrApp
import com.shafin.spendr.data.DateRanges
import com.shafin.spendr.data.db.TransactionType
import com.shafin.spendr.ui.TransactionRow
import com.shafin.spendr.ui.rememberTakaFormatter
import com.shafin.spendr.ui.toState
import kotlinx.coroutines.flow.map

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val spendr = app as SpendrApp
    private val repo = spendr.repository

    val today = repo.total(TransactionType.EXPENSE, DateRanges.today()).toState(this, 0.0)
    val week = repo.total(TransactionType.EXPENSE, DateRanges.thisWeek()).toState(this, 0.0)
    val month = repo.total(TransactionType.EXPENSE, DateRanges.thisMonth()).toState(this, 0.0)
    val monthIncome = repo.total(TransactionType.INCOME, DateRanges.thisMonth()).toState(this, 0.0)
    val todayList = repo.transactions(DateRanges.today()).toState(this, emptyList())
    val categories = repo.allCategories().toState(this, emptyList())
    val incomeEnabled = spendr.settings.settings.map { it.incomeEnabled }.toState(this, false)
}

@Composable
fun HomeScreen(onAdd: () -> Unit, vm: HomeViewModel = viewModel()) {
    val today by vm.today.collectAsStateWithLifecycle()
    val week by vm.week.collectAsStateWithLifecycle()
    val month by vm.month.collectAsStateWithLifecycle()
    val monthIncome by vm.monthIncome.collectAsStateWithLifecycle()
    val list by vm.todayList.collectAsStateWithLifecycle()
    val cats by vm.categories.collectAsStateWithLifecycle()
    val incomeEnabled by vm.incomeEnabled.collectAsStateWithLifecycle()
    val catMap = remember(cats) { cats.associateBy { it.id } }
    val fmt = rememberTakaFormatter()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_expense))
            }
        }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(stringResource(R.string.today), style = MaterialTheme.typography.labelLarge)
                        Text(fmt(today), style = MaterialTheme.typography.displaySmall)
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(stringResource(R.string.this_week), fmt(week), Modifier.weight(1f))
                    StatCard(stringResource(R.string.this_month), fmt(month), Modifier.weight(1f))
                }
            }
            if (incomeEnabled) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(stringResource(R.string.income), fmt(monthIncome), Modifier.weight(1f))
                        StatCard(stringResource(R.string.balance), fmt(monthIncome - month), Modifier.weight(1f))
                    }
                }
            }
            item { Text(stringResource(R.string.todays_list), style = MaterialTheme.typography.titleMedium) }
            if (list.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.no_transactions),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(list, key = { it.id }) { tx -> TransactionRow(tx, catMap[tx.categoryId], fmt) }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}
