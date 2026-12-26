@file:OptIn(ExperimentalMaterial3Api::class)

package com.shafin.spendr.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shafin.spendr.R
import com.shafin.spendr.SpendrApp
import com.shafin.spendr.data.DateRanges
import com.shafin.spendr.data.db.CategoryEntity
import com.shafin.spendr.data.db.TransactionEntity
import com.shafin.spendr.data.db.TransactionType
import com.shafin.spendr.ui.EmptyState
import com.shafin.spendr.ui.TransactionCard
import com.shafin.spendr.ui.rememberTakaFormatter
import com.shafin.spendr.ui.toState
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class HistoryViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SpendrApp).repository
    val all = repo.transactions(DateRanges.allTime()).toState(this, emptyList())
    val categories = repo.allCategories().toState(this, emptyList())

    fun delete(t: TransactionEntity) {
        viewModelScope.launch { repo.delete(t) }
    }

    fun restore(t: TransactionEntity) {
        viewModelScope.launch { repo.restore(t) }
    }
}

@Composable
fun HistoryScreen(vm: HistoryViewModel = viewModel()) {
    val all by vm.all.collectAsStateWithLifecycle()
    val cats by vm.categories.collectAsStateWithLifecycle()
    val catMap = remember(cats) { cats.associateBy { it.id } }
    val fmt = rememberTakaFormatter()
    val locale = LocalConfiguration.current.locales[0]
    val dateFmt = remember(locale) { DateFormat.getDateInstance(DateFormat.MEDIUM, locale) }

    var query by rememberSaveable { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deletedMsg = stringResource(R.string.deleted)
    val undoLabel = stringResource(R.string.undo)

    val filtered = remember(all, catMap, query) {
        val q = query.trim().lowercase(locale)
        if (q.isEmpty()) all else all.filter { t ->
            val c = catMap[t.categoryId]
            t.note.lowercase(locale).contains(q) ||
                c?.name?.lowercase(locale)?.contains(q) == true ||
                c?.nameBn?.contains(q) == true
        }
    }
    val groups = remember(filtered) { filtered.groupBy { DateRanges.startOfDay(it.date) }.toList() }
    val todayStart = DateRanges.startOfDay(System.currentTimeMillis())
    val yesterdayStart = DateRanges.startOfDay(System.currentTimeMillis() - 86_400_000L)

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_history)) }) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear))
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp)
                )
            }
            if (groups.isEmpty()) {
                item {
                    EmptyState(
                        stringResource(R.string.empty_title),
                        stringResource(R.string.no_transactions),
                        Icons.Outlined.History
                    )
                }
            } else {
                groups.forEach { (day, txs) ->
                    item(key = day) {
                        val label = when (day) {
                            todayStart -> stringResource(R.string.today)
                            yesterdayStart -> stringResource(R.string.yesterday)
                            else -> dateFmt.format(Date(day))
                        }
                        val dayTotal = txs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                                Text(
                                    label,
                                    Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (dayTotal > 0) {
                                    Text(fmt(dayTotal), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                txs.forEach { tx ->
                                    key(tx.id) {
                                        SwipeRow(tx, catMap[tx.categoryId], fmt) {
                                            vm.delete(tx)
                                            scope.launch {
                                                snackbar.currentSnackbarData?.dismiss()
                                                val r = snackbar.showSnackbar(
                                                    message = deletedMsg,
                                                    actionLabel = undoLabel
                                                )
                                                if (r == SnackbarResult.ActionPerformed) vm.restore(tx)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeRow(
    tx: TransactionEntity,
    category: CategoryEntity?,
    fmt: (Double) -> String,
    onDelete: () -> Unit
) {
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { v ->
            if (v == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        }
    )
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))) {
        SwipeToDismissBox(
            state = state,
            enableDismissFromStartToEnd = false,
            backgroundContent = {
                Box(
                    Modifier.fillMaxSize()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(end = 24.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        ) {
            TransactionCard(tx, category, fmt)
        }
    }
}
