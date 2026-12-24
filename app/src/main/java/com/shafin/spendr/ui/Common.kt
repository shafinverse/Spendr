package com.shafin.spendr.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shafin.spendr.R
import com.shafin.spendr.data.db.CategoryEntity
import com.shafin.spendr.data.db.TransactionEntity
import com.shafin.spendr.data.db.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import java.text.NumberFormat

fun <T> Flow<T>.toState(vm: ViewModel, initial: T) =
    stateIn(vm.viewModelScope, SharingStarted.WhileSubscribed(5000), initial)

@Composable
fun rememberTakaFormatter(): (Double) -> String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) {
        val nf = NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }
        fun(v: Double): String = "৳ " + nf.format(v)
    }
}

@Composable
fun CategoryEntity.displayName(): String {
    val bn = LocalConfiguration.current.locales[0].language == "bn"
    return if (bn) nameBn else name
}

fun parseColor(hex: String): Color = Color(android.graphics.Color.parseColor(hex))

fun categoryIcon(key: String): ImageVector = when (key) {
    "food" -> Icons.Outlined.Restaurant
    "transport" -> Icons.Outlined.DirectionsBus
    "groceries" -> Icons.Outlined.ShoppingCart
    "bills" -> Icons.Outlined.ReceiptLong
    "education" -> Icons.Outlined.School
    "medical" -> Icons.Outlined.LocalHospital
    "entertainment" -> Icons.Outlined.Movie
    "salary" -> Icons.Outlined.Payments
    "business" -> Icons.Outlined.Storefront
    "gift" -> Icons.Outlined.CardGiftcard
    else -> Icons.Outlined.MoreHoriz
}

fun paymentLabelRes(code: String): Int = when (code) {
    "BKASH" -> R.string.pay_bkash
    "NAGAD" -> R.string.pay_nagad
    "CARD" -> R.string.pay_card
    else -> R.string.pay_cash
}

val PaymentMethods = listOf("CASH", "BKASH", "NAGAD", "CARD")

/** Accepts English or Bangla digits. */
fun parseAmount(text: String): Double? {
    val normalized = buildString {
        text.forEach { ch -> append(if (ch in '০'..'৯') '0' + (ch - '০') else ch) }
    }
    return normalized.replace(",", "").trim().toDoubleOrNull()?.takeIf { it > 0 }
}

@Composable
fun CategoryBubble(category: CategoryEntity?, size: Dp = 40.dp) {
    val color = category?.let { parseColor(it.colorHex) } ?: MaterialTheme.colorScheme.outline
    Box(
        Modifier.size(size).clip(CircleShape).background(color.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(categoryIcon(category?.iconName ?: "other"), contentDescription = null, tint = color)
    }
}

@Composable
fun TransactionRow(
    tx: TransactionEntity,
    category: CategoryEntity?,
    fmt: (Double) -> String,
    dateText: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val isExpense = tx.type == TransactionType.EXPENSE
    val amountColor = if (isExpense) MaterialTheme.colorScheme.error else Color(0xFF2E9E5B)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryBubble(category)
        Column(Modifier.weight(1f)) {
            Text(category?.displayName() ?: "", style = MaterialTheme.typography.bodyLarge)
            val sub = listOfNotNull(
                dateText,
                stringResource(paymentLabelRes(tx.paymentMethod)),
                tx.note.takeIf { it.isNotBlank() }
            ).joinToString(" · ")
            Text(
                sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            (if (isExpense) "- " else "+ ") + fmt(tx.amount),
            color = amountColor,
            style = MaterialTheme.typography.titleSmall
        )
        trailing?.invoke()
    }
}
