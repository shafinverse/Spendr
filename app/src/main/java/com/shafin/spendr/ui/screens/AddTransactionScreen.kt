@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalCoroutinesApi::class)

package com.shafin.spendr.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.shafin.spendr.ui.CategoryBubble
import com.shafin.spendr.ui.PaymentMethods
import com.shafin.spendr.ui.displayName
import com.shafin.spendr.ui.localizeDigits
import com.shafin.spendr.ui.parseAmount
import com.shafin.spendr.ui.parseColor
import com.shafin.spendr.ui.paymentLabelRes
import com.shafin.spendr.ui.toState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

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

    fun save(
        amount: Double,
        categoryId: Long,
        note: String,
        payment: String,
        date: Long,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repo.add(
                TransactionEntity(
                    amount = amount,
                    type = typeFlow.value,
                    categoryId = categoryId,
                    note = note.trim(),
                    paymentMethod = payment,
                    date = date
                )
            )
            onDone()
        }
    }
}

private fun applyKey(cur: String, key: String): String = when (key) {
    "DEL" -> cur.dropLast(1)
    "." -> when {
        cur.contains('.') -> cur
        cur.isEmpty() -> "0."
        else -> "$cur."
    }
    else -> when {
        cur.contains('.') && cur.substringAfter('.').length >= 2 -> cur
        cur.length >= 9 -> cur
        cur == "0" -> key
        else -> cur + key
    }
}

/** Date picker works in UTC midnight; convert to and from local time keeping the time of day. */
private fun pickerToLocal(utcMillis: Long): Long {
    val u = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
    val l = Calendar.getInstance()
    l.set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH))
    return l.timeInMillis
}

private fun localToPicker(localMillis: Long): Long {
    val l = Calendar.getInstance().apply { timeInMillis = localMillis }
    val u = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    u.clear()
    u.set(l.get(Calendar.YEAR), l.get(Calendar.MONTH), l.get(Calendar.DAY_OF_MONTH))
    return u.timeInMillis
}

@Composable
fun AddTransactionScreen(onDone: () -> Unit, vm: AddViewModel = viewModel()) {
    val categories by vm.categories.collectAsStateWithLifecycle()
    val type by vm.type.collectAsStateWithLifecycle()
    val incomeEnabled by vm.incomeEnabled.collectAsStateWithLifecycle()
    val locale = LocalConfiguration.current.locales[0]

    var amountText by rememberSaveable { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf<Long?>(null) }
    var payment by rememberSaveable { mutableStateOf("CASH") }
    var note by rememberSaveable { mutableStateOf("") }
    var dateMillis by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var showPicker by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    val effectiveCat = selectedCat?.takeIf { id -> categories.any { it.id == id } }
        ?: categories.firstOrNull()?.id

    val now = System.currentTimeMillis()
    val isToday = DateRanges.startOfDay(dateMillis) == DateRanges.startOfDay(now)
    val isYesterday = DateRanges.startOfDay(dateMillis) == DateRanges.startOfDay(now - 86_400_000L)
    val dateFmt = remember(locale) { DateFormat.getDateInstance(DateFormat.MEDIUM, locale) }

    if (showPicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = localToPicker(dateMillis))
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = pickerToLocal(it) }
                    showPicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        ) { DatePicker(state = pickerState) }
    }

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
        Column(Modifier.padding(pad).fillMaxSize().imePadding()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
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

                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val onC = MaterialTheme.colorScheme.onPrimaryContainer
                        Text(
                            stringResource(R.string.amount),
                            style = MaterialTheme.typography.labelLarge,
                            color = onC.copy(alpha = 0.8f)
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "৳ ",
                                style = MaterialTheme.typography.headlineMedium,
                                color = onC.copy(alpha = 0.7f)
                            )
                            Text(
                                localizeDigits(amountText.ifEmpty { "0" }, locale.language),
                                style = MaterialTheme.typography.displaySmall,
                                color = if (amountError) MaterialTheme.colorScheme.error else onC,
                                maxLines = 1
                            )
                        }
                        if (amountError) {
                            Text(
                                stringResource(R.string.error_amount),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                Text(stringResource(R.string.category), style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { c ->
                        CategoryTile(c, selected = effectiveCat == c.id) { selectedCat = c.id }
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

                Text(stringResource(R.string.date_label), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isToday,
                        onClick = { dateMillis = System.currentTimeMillis() },
                        label = { Text(stringResource(R.string.today)) }
                    )
                    FilterChip(
                        selected = isYesterday,
                        onClick = { dateMillis = System.currentTimeMillis() - 86_400_000L },
                        label = { Text(stringResource(R.string.yesterday)) }
                    )
                    FilterChip(
                        selected = !isToday && !isYesterday,
                        onClick = { showPicker = true },
                        leadingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
                        label = {
                            Text(
                                if (!isToday && !isYesterday) dateFmt.format(Date(dateMillis))
                                else stringResource(R.string.pick_date)
                            )
                        }
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.note_optional)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.height(4.dp))
            }

            Surface(tonalElevation = 3.dp, shadowElevation = 8.dp) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumberPad { key ->
                        amountText = applyKey(amountText, key)
                        amountError = false
                    }
                    Button(
                        onClick = {
                            val amount = parseAmount(amountText)
                            val cat = effectiveCat
                            if (amount == null || cat == null) {
                                amountError = true
                            } else {
                                vm.save(amount, cat, note, payment, dateMillis, onDone)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text(stringResource(R.string.save), style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(category: CategoryEntity, selected: Boolean, onClick: () -> Unit) {
    val color = parseColor(category.colorHex)
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .width(80.dp)
            .clip(shape)
            .background(if (selected) color.copy(alpha = 0.16f) else Color.Transparent)
            .then(if (selected) Modifier.border(1.5.dp, color, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CategoryBubble(category)
        Spacer(Modifier.height(6.dp))
        Text(
            category.displayName(),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun NumberPad(onKey: (String) -> Unit) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "DEL")
    )
    val lang = LocalConfiguration.current.locales[0].language
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    Surface(
                        onClick = { onKey(key) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (key == "DEL") {
                                Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = null)
                            } else {
                                Text(
                                    localizeDigits(key, lang),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
