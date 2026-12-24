@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalCoroutinesApi::class)

package com.shafin.spendr.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shafin.spendr.R
import com.shafin.spendr.SpendrApp
import com.shafin.spendr.data.db.TransactionEntity
import com.shafin.spendr.data.db.TransactionType
import com.shafin.spendr.ui.PaymentMethods
import com.shafin.spendr.ui.displayName
import com.shafin.spendr.ui.paymentLabelRes
import com.shafin.spendr.ui.parseAmount
import com.shafin.spendr.ui.toState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class AddViewModel(app: Application) : AndroidViewModel(app) {
    private val spendr = app as SpendrApp
    private val repo = spendr.repository

    private val typeFlow = MutableStateFlow(TransactionType.EXPENSE)
    val type = typeFlow
    val categories = typeFlow.flatMapLatest { repo.categories(it) }.toState(this, emptyList())
    val incomeEnabled = spendr.settings.settings.map { it.incomeEnabled }.toState(this, false)

    fun setType(t: String) {
        typeFlow.value = t
    }

    fun save(amount: Double, categoryId: Long, note: String, payment: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.add(
                TransactionEntity(
                    amount = amount,
                    type = typeFlow.value,
                    categoryId = categoryId,
                    note = note.trim(),
                    paymentMethod = payment,
                    date = System.currentTimeMillis()
                )
            )
            onDone()
        }
    }
}

@Composable
fun AddTransactionScreen(onDone: () -> Unit, vm: AddViewModel = viewModel()) {
    val categories by vm.categories.collectAsStateWithLifecycle()
    val type by vm.type.collectAsStateWithLifecycle()
    val incomeEnabled by vm.incomeEnabled.collectAsStateWithLifecycle()

    var amountText by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf<Long?>(null) }
    var payment by remember { mutableStateOf("CASH") }
    var note by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }

    LaunchedEffect(Unit) { focus.requestFocus() }

    val effectiveCat = selectedCat?.takeIf { id -> categories.any { it.id == id } }
        ?: categories.firstOrNull()?.id

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (type == TransactionType.EXPENSE) R.string.add_expense else R.string.add_transaction
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (incomeEnabled) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == TransactionType.EXPENSE,
                        onClick = { vm.setType(TransactionType.EXPENSE); selectedCat = null },
                        label = { Text(stringResource(R.string.expense)) }
                    )
                    FilterChip(
                        selected = type == TransactionType.INCOME,
                        onClick = { vm.setType(TransactionType.INCOME); selectedCat = null },
                        label = { Text(stringResource(R.string.income)) }
                    )
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it; amountError = false },
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
                label = { Text(stringResource(R.string.amount)) },
                prefix = { Text("৳ ") },
                textStyle = MaterialTheme.typography.headlineMedium,
                singleLine = true,
                isError = amountError,
                supportingText = if (amountError) {
                    { Text(stringResource(R.string.error_amount)) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Text(stringResource(R.string.category), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { c ->
                    FilterChip(
                        selected = effectiveCat == c.id,
                        onClick = { selectedCat = c.id },
                        label = { Text(c.displayName()) }
                    )
                }
            }

            Text(stringResource(R.string.payment_method), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentMethods.forEach { code ->
                    FilterChip(
                        selected = payment == code,
                        onClick = { payment = code },
                        label = { Text(stringResource(paymentLabelRes(code))) }
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.note_optional)) },
                singleLine = true
            )

            Button(
                onClick = {
                    val amount = parseAmount(amountText)
                    val cat = effectiveCat
                    if (amount == null || cat == null) {
                        amountError = true
                    } else {
                        vm.save(amount, cat, note, payment, onDone)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.save)) }
        }
    }
}
