package com.example.ui.b2b.business

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.FormatUtils

private val LedgerBlue = Color(0xFF1D4ED8)
private val LedgerGreen = Color(0xFF059669)
private val LedgerRed = Color(0xFFDC2626)
private val LedgerAmber = Color(0xFFD97706)

@Composable
fun MyBusinessSaleOrPurchaseTab(
    isSale: Boolean,
    company: BusinessCompany,
    txns: List<BusinessTxn>,
    totalAmount: Double,
    totalDue: Double,
    unsyncedMetlOrderCount: Int,
    onAddClick: () -> Unit,
    onSyncMetlOrders: () -> Unit,
    onTxnClick: (BusinessTxn) -> Unit,
    onSettleDue: (BusinessTxn) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var filterKey by rememberSaveable(isSale) { mutableStateOf("ALL") }
    val targetType = if (isSale) BusinessTxnType.SALE else BusinessTxnType.PURCHASE
    val accent = if (isSale) LedgerGreen else LedgerBlue
    val title = if (isSale) "Total Sales" else "Total Purchases"
    val dueLabel = if (isSale) "Credit Due" else "Payable Due"

    val list = remember(txns, targetType, filterKey) {
        txns.filter { it.txnType == targetType }
            .filter {
                when (filterKey) {
                    "DUE" -> it.dueAmount > 0.01
                    "PAID" -> it.dueAmount <= 0.01
                    else -> true
                }
            }
            .sortedByDescending { it.createdAtMillis }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag(if (isSale) "my_business_sale_list" else "my_business_purchase_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(title, fontSize = 11.5.sp, color = accent, fontWeight = FontWeight.SemiBold)
                        Text(FormatUtils.inr(totalAmount), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = accent)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LedgerRed.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, LedgerRed.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(dueLabel, fontSize = 11.5.sp, color = LedgerRed, fontWeight = FontWeight.SemiBold)
                        Text(FormatUtils.inr(totalDue), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = LedgerRed)
                    }
                }
            }
        }

        if (!isSale && unsyncedMetlOrderCount > 0) {
            item {
                Surface(
                    onClick = onSyncMetlOrders,
                    shape = RoundedCornerShape(14.dp),
                    color = LedgerBlue.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, LedgerBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, tint = LedgerBlue)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Import $unsyncedMetlOrderCount Metl B2B Order${if (unsyncedMetlOrderCount > 1) "s" else ""}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Tap to pull your wholesale orders into Purchases",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("Sync", fontWeight = FontWeight.ExtraBold, color = LedgerBlue)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    listOf("ALL" to "All", "DUE" to dueLabel, "PAID" to "Paid").forEach { (key, label) ->
                        item(key = "sp_f_$key") {
                            FilterChip(
                                selected = filterKey == key,
                                onClick = { filterKey = key },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isSale) "Sale" else "Bill", color = Color.White)
                }
            }
        }

        if (list.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            if (isSale) "No sales invoices yet" else "No purchase bills yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (isSale) "Create cash or credit GST invoices and share them directly with customers."
                            else "Record supplier bills or import your Metl B2B wholesale orders in one tap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(list, key = { it.id }) { txn ->
                Surface(
                    onClick = { onTxnClick(txn) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = txn.partyName.ifBlank { if (isSale) "Cash Sale" else "Supplier Bill" },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "#${txn.invoiceNo.ifBlank { txn.id.take(5).uppercase() }} • ${MyBusinessCalculator.formatDate(txn.createdAtMillis)}",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = FormatUtils.inr(txn.totalAmount),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accent
                                )
                                Text(
                                    text = if (txn.dueAmount > 0.01) "Due ${FormatUtils.inr(txn.dueAmount)}" else "Paid • ${txn.mode.label}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (txn.dueAmount > 0.01) LedgerRed else LedgerGreen
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    val receipt = MyBusinessCalculator.buildInvoiceShareText(company, txn)
                                    MyBusinessCalculator.sharePlainText(
                                        context,
                                        if (isSale) "Invoice ${txn.invoiceNo}" else "Purchase Bill ${txn.invoiceNo}",
                                        receipt
                                    )
                                }
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share invoice", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Share")
                            }
                            if (txn.dueAmount > 0.01) {
                                TextButton(onClick = { onSettleDue(txn) }) {
                                    Text(
                                        text = if (isSale) "Mark Paid" else "Pay Due",
                                        color = LedgerGreen,
                                        fontWeight = FontWeight.Bold
                                    )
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
fun MyBusinessExpenseTab(
    txns: List<BusinessTxn>,
    totalExpenses: Double,
    onAddExpense: () -> Unit,
    onDeleteTxn: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val expenseTxns = remember(txns) {
        txns.filter { it.txnType == BusinessTxnType.EXPENSE }.sortedByDescending { it.createdAtMillis }
    }
    val byCategory = remember(expenseTxns) {
        expenseTxns.groupBy { it.category.ifBlank { "Misc" } }
            .mapValues { (_, list) -> list.sumOf { it.totalAmount } }
            .entries
            .sortedByDescending { it.value }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("my_business_expense_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LedgerAmber.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, LedgerAmber.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Expenses", fontSize = 12.sp, color = LedgerAmber, fontWeight = FontWeight.SemiBold)
                        Text(FormatUtils.inr(totalExpenses), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = LedgerAmber)
                    }
                    Button(
                        onClick = onAddExpense,
                        colors = ButtonDefaults.buttonColors(containerColor = LedgerAmber),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Expense", color = Color.White)
                    }
                }
            }
        }

        if (byCategory.isNotEmpty() && totalExpenses > 0.0) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("By Category", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        byCategory.forEach { (cat, amt) ->
                            val frac = (amt / totalExpenses).toFloat().coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(cat, fontSize = 12.sp)
                                    Text(FormatUtils.inr(amt), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(
                                    progress = { frac },
                                    color = LedgerAmber,
                                    trackColor = LedgerAmber.copy(alpha = 0.14f),
                                    modifier = Modifier.fillMaxWidth().height(6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (expenseTxns.isEmpty()) {
            item {
                Text(
                    "No expenses logged yet. Track rent, staff salary, gas, electricity, transport, and raw material spend here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else {
            items(expenseTxns, key = { it.id }) { txn ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(txn.category.ifBlank { "Expense" }, fontWeight = FontWeight.Bold)
                            Text(
                                buildString {
                                    append(MyBusinessCalculator.formatDate(txn.createdAtMillis))
                                    append(" • ${txn.mode.label}")
                                    if (txn.notes.isNotBlank()) append(" • ${txn.notes}")
                                },
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text("−${FormatUtils.inr(txn.totalAmount)}", fontWeight = FontWeight.ExtraBold, color = LedgerAmber)
                        IconButton(onClick = { onDeleteTxn(txn.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete expense", tint = LedgerRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyBusinessCashBankTab(
    metrics: BusinessSummaryMetrics,
    txns: List<BusinessTxn>,
    onCashIn: () -> Unit,
    onCashOut: () -> Unit,
    onTxnClick: (BusinessTxn) -> Unit,
    modifier: Modifier = Modifier
) {
    val cashTxns = remember(txns) {
        txns.filter {
            it.paidAmount > 0.0 ||
                it.txnType in setOf(
                    BusinessTxnType.CASH_IN,
                    BusinessTxnType.CASH_OUT,
                    BusinessTxnType.PAYMENT_IN,
                    BusinessTxnType.PAYMENT_OUT,
                    BusinessTxnType.EXPENSE
                )
        }.sortedByDescending { it.createdAtMillis }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("my_business_cash_bank_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LedgerBlue.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, LedgerBlue.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = LedgerBlue)
                        Text("Total Liquid Balance", fontWeight = FontWeight.Bold, color = LedgerBlue)
                    }
                    Text(FormatUtils.inr(metrics.totalLiquid), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text("Cash in Hand", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(FormatUtils.inr(metrics.cashInHand), fontWeight = FontWeight.Bold)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text("Bank / UPI / Card", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(FormatUtils.inr(metrics.bankBalance), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCashIn,
                    colors = ButtonDefaults.buttonColors(containerColor = LedgerGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("biz_cash_in_btn")
                ) {
                    Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cash In", color = Color.White, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onCashOut,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, LedgerRed),
                    modifier = Modifier.weight(1f).testTag("biz_cash_out_btn")
                ) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = LedgerRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cash Out", color = LedgerRed, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (cashTxns.isEmpty()) {
            item {
                Text(
                    "No cash or bank movements yet. Tap Cash In or Cash Out to record daily deposits and withdrawals.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else {
            items(cashTxns, key = { it.id }) { txn ->
                BusinessTxnRowCard(txn = txn, onClick = { onTxnClick(txn) })
            }
        }
    }
}
