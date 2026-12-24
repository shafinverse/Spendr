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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
import com.shafin.spendr.ui.CategoryBubble
import com.shafin.spendr.ui.displayName
import com.shafin.spendr.ui.parseColor
import com.shafin.spendr.ui.rememberTakaFormatter
import com.shafin.spendr.ui.toState
import java.text.NumberFormat

class ReportsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SpendrApp).repository
    val totals = repo.categoryTotals(TransactionType.EXPENSE, DateRanges.thisMonth()).toState(this, emptyList())
    val categories = repo.allCategories().toState(this, emptyList())
}

@Composable
fun ReportsScreen(vm: ReportsViewModel = viewModel()) {
    val totals by vm.totals.collectAsStateWithLifecycle()
    val cats by vm.categories.collectAsStateWithLifecycle()
    val catMap = remember(cats) { cats.associateBy { it.id } }
    val fmt = rememberTakaFormatter()
    val grand = totals.sumOf { it.total }
    val percent = remember { NumberFormat.getPercentInstance() }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_reports)) }) }) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(stringResource(R.string.spending_by_category), style = MaterialTheme.typography.titleMedium)
            }
            if (totals.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.no_spending),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(totals, key = { it.categoryId }) { t ->
                    val cat = catMap[t.categoryId]
                    val frac = if (grand > 0) (t.total / grand).toFloat() else 0f
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CategoryBubble(cat, size = 32.dp)
                            Text(cat?.displayName() ?: "", Modifier.weight(1f))
                            Text(fmt(t.total), style = MaterialTheme.typography.titleSmall)
                            Text(
                                percent.format(frac.toDouble()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier.fillMaxWidth(),
                            color = cat?.let { parseColor(it.colorHex) } ?: MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
