@file:OptIn(ExperimentalMaterial3Api::class)

package com.shafin.spendr.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.shafin.spendr.data.db.TransactionEntity
import com.shafin.spendr.ui.TransactionRow
import com.shafin.spendr.ui.rememberTakaFormatter
import com.shafin.spendr.ui.toState
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class HistoryViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as SpendrApp).repository
    val month = repo.transactions(DateRanges.thisMonth()).toState(this, emptyList())
    val categories = repo.allCategories().toState(this, emptyList())

    fun delete(t: TransactionEntity) {
        viewModelScope.launch { repo.delete(t) }
    }
}

@Composable
fun HistoryScreen(vm: HistoryViewModel = viewModel()) {
    val list by vm.month.collectAsStateWithLifecycle()
    val cats by vm.categories.collectAsStateWithLifecycle()
    val catMap = remember(cats) { cats.associateBy { it.id } }
    val fmt = rememberTakaFormatter()
    val locale = LocalConfiguration.current.locales[0]
    val dateFmt = remember(locale) { DateFormat.getDateInstance(DateFormat.MEDIUM, locale) }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_history)) }) }) { pad ->
        if (list.isEmpty()) {
            Column(Modifier.padding(pad).padding(16.dp)) {
                Text(
                    stringResource(R.string.no_transactions),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
                items(list, key = { it.id }) { tx ->
                    TransactionRow(
                        tx = tx,
                        category = catMap[tx.categoryId],
                        fmt = fmt,
                        dateText = dateFmt.format(Date(tx.date)),
                        trailing = {
                            IconButton(onClick = { vm.delete(tx) }) {
                                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.delete))
                            }
                        }
                    )
                }
            }
        }
    }
}
