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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.FormatUtils

private val BizBlue = Color(0xFF1D4ED8)
private val BizBlueDeep = Color(0xFF1E3A8A)
private val BizGreen = Color(0xFF059669)
private val BizRed = Color(0xFFDC2626)
private val BizAmber = Color(0xFFD97706)

@Composable
fun MyBusinessDashboardTab(
    company: BusinessCompany,
    metrics: BusinessSummaryMetrics,
    txns: List<BusinessTxn>,
    unsyncedMetlOrderCount: Int,
    onAddSale: () -> Unit,
    onAddPurchase: () -> Unit,
    onAddExpense: () -> Unit,
    onCashIn: () -> Unit,
    onCashOut: () -> Unit,
    onAddParty: () -> Unit,
    onSyncMetlOrders: () -> Unit,
    onNavigateSection: (BusinessSection) -> Unit,
    onTxnClick: (BusinessTxn) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var filterKey by rememberSaveable { mutableStateOf("ALL") }

    val filteredTxns = remember(txns, filterKey) {
        val sorted = txns.sortedByDescending { it.createdAtMillis }
        when (filterKey) {
            "SALE" -> sorted.filter { it.txnType == BusinessTxnType.SALE }
            "CREDIT" -> sorted.filter { it.dueAmount > 0.01 }
            "PURCHASE" -> sorted.filter { it.txnType == BusinessTxnType.PURCHASE }
            "EXPENSE" -> sorted.filter { it.txnType == BusinessTxnType.EXPENSE }
            "CASH" -> sorted.filter {
                it.txnType == BusinessTxnType.CASH_IN ||
                    it.txnType == BusinessTxnType.CASH_OUT ||
                    it.txnType == BusinessTxnType.PAYMENT_IN ||
                    it.txnType == BusinessTxnType.PAYMENT_OUT
            }
            else -> sorted
        }.take(25)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("my_business_dashboard_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Vyapar-style Financial Overview Card
        item(key = "hero_balance") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 2.dp,
                color = BizBlueDeep
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(BizBlue, BizBlueDeep)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = company.businessType,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = "Cash & Bank Balance",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                                Text(
                                    text = FormatUtils.inr(metrics.totalLiquid),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                            Surface(
                                onClick = { onNavigateSection(BusinessSection.REPORTS) },
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = "Reports",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeroMiniStat(
                                label = "You'll Get",
                                amount = metrics.youWillGet,
                                dotColor = Color(0xFF34D399),
                                onClick = { onNavigateSection(BusinessSection.PARTIES) },
                                modifier = Modifier.weight(1f)
                            )
                            HeroMiniStat(
                                label = "You'll Pay",
                                amount = metrics.youWillPay,
                                dotColor = Color(0xFFFCA5A5),
                                onClick = { onNavigateSection(BusinessSection.PARTIES) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Sync real Metl B2B orders into Purchases (1-tap!)
        if (unsyncedMetlOrderCount > 0) {
            item(key = "sync_metl_orders") {
                Surface(
                    onClick = onSyncMetlOrders,
                    shape = RoundedCornerShape(14.dp),
                    color = BizBlue.copy(alpha = if (isDark) 0.22f else 0.10f),
                    border = BorderStroke(1.dp, BizBlue.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().testTag("my_business_sync_orders")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = "Sync Metl orders",
                            tint = if (isDark) Color(0xFF93C5FD) else BizBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Import $unsyncedMetlOrderCount Metl B2B Order${if (unsyncedMetlOrderCount > 1) "s" else ""}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Add your wholesale purchases to accounting automatically",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Sync",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) Color(0xFF93C5FD) else BizBlue
                        )
                    }
                }
            }
        }

        // 4-Box Profit & Summary KPI Grid
        item(key = "kpi_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardKpiCard(
                        title = "Total Sales",
                        value = FormatUtils.inr(metrics.totalSales),
                        sub = if (metrics.creditSalesDue > 0) "${FormatUtils.inr(metrics.creditSalesDue)} due" else "All settled",
                        accent = BizGreen,
                        onClick = { onNavigateSection(BusinessSection.SALE) },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardKpiCard(
                        title = "Purchases",
                        value = FormatUtils.inr(metrics.totalPurchases),
                        sub = if (metrics.purchaseDue > 0) "${FormatUtils.inr(metrics.purchaseDue)} payable" else "All paid",
                        accent = BizBlue,
                        onClick = { onNavigateSection(BusinessSection.PURCHASE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardKpiCard(
                        title = "Expenses",
                        value = FormatUtils.inr(metrics.totalExpenses),
                        sub = "Operating cost",
                        accent = BizAmber,
                        onClick = { onNavigateSection(BusinessSection.EXPENSE) },
                        modifier = Modifier.weight(1f)
                    )
                    val profitPositive = metrics.netProfit >= 0
                    DashboardKpiCard(
                        title = if (profitPositive) "Net Profit" else "Net Loss",
                        value = FormatUtils.inr(kotlin.math.abs(metrics.netProfit)),
                        sub = "Stock: ${FormatUtils.inr(metrics.stockValue)}",
                        accent = if (profitPositive) BizGreen else BizRed,
                        onClick = { onNavigateSection(BusinessSection.REPORTS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Actions Strip (Sales, Purchase, Expense, Cash In/Out, Party)
        item(key = "quick_actions") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick Entries",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        QuickEntryPill(
                            label = "Add Sale",
                            icon = Icons.Rounded.ReceiptLong,
                            tint = BizGreen,
                            onClick = onAddSale,
                            tag = "biz_quick_sale"
                        )
                    }
                    item {
                        QuickEntryPill(
                            label = "Purchase",
                            icon = Icons.Rounded.ShoppingCart,
                            tint = BizBlue,
                            onClick = onAddPurchase,
                            tag = "biz_quick_purchase"
                        )
                    }
                    item {
                        QuickEntryPill(
                            label = "Expense",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            tint = BizAmber,
                            onClick = onAddExpense,
                            tag = "biz_quick_expense"
                        )
                    }
                    item {
                        QuickEntryPill(
                            label = "Cash In",
                            icon = Icons.Rounded.ArrowDownward,
                            tint = BizGreen,
                            onClick = onCashIn,
                            tag = "biz_quick_cash_in"
                        )
                    }
                    item {
                        QuickEntryPill(
                            label = "Cash Out",
                            icon = Icons.Rounded.ArrowUpward,
                            tint = BizRed,
                            onClick = onCashOut,
                            tag = "biz_quick_cash_out"
                        )
                    }
                    item {
                        QuickEntryPill(
                            label = "New Party",
                            icon = Icons.Rounded.GroupAdd,
                            tint = BizBlueDeep,
                            onClick = onAddParty,
                            tag = "biz_quick_party"
                        )
                    }
                }
            }
        }

        // Recent Transactions Header + Filter Chips
        item(key = "recent_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "ALL" to "All",
                        "SALE" to "Sales",
                        "CREDIT" to "Credit Due",
                        "PURCHASE" to "Purchases",
                        "EXPENSE" to "Expenses",
                        "CASH" to "Cash In/Out"
                    ).forEach { (key, label) ->
                        item(key = "dash_filter_$key") {
                            val selected = filterKey == key
                            FilterChip(
                                selected = selected,
                                onClick = { filterKey = key },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BizBlue.copy(alpha = 0.14f),
                                    selectedLabelColor = if (isDark) Color(0xFF93C5FD) else BizBlue
                                )
                            )
                        }
                    }
                }
            }
        }

        if (filteredTxns.isEmpty()) {
            item(key = "recent_empty") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "No transactions yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap + Add Sale, Purchase, Expense, or Cash In/Out to start managing your daily business ledger.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredTxns, key = { it.id }) { txn ->
                BusinessTxnRowCard(
                    txn = txn,
                    onClick = { onTxnClick(txn) }
                )
            }
        }
    }
}

@Composable
private fun HeroMiniStat(
    label: String,
    amount: Double,
    dotColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.13f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(dotColor, CircleShape)
                )
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = FormatUtils.inr(amount),
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DashboardKpiCard(
    title: String,
    value: String,
    sub: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark && accent == BizBlueDeep) Color(0xFF93C5FD) else accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = sub,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickEntryPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    tag: String
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val fg = if (isDark && tint == BizBlueDeep) Color(0xFF93C5FD) else tint
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
        modifier = Modifier.testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(fg.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
fun BusinessTxnRowCard(
    txn: BusinessTxn,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (accent, icon, sign) = when (txn.txnType) {
        BusinessTxnType.SALE -> Triple(BizGreen, Icons.Rounded.TrendingUp, "+")
        BusinessTxnType.PAYMENT_IN -> Triple(BizGreen, Icons.Rounded.ArrowDownward, "+")
        BusinessTxnType.CASH_IN -> Triple(BizGreen, Icons.Rounded.ArrowDownward, "+")
        BusinessTxnType.PURCHASE -> Triple(BizBlue, Icons.Rounded.ShoppingCart, "−")
        BusinessTxnType.EXPENSE -> Triple(BizAmber, Icons.Rounded.TrendingDown, "−")
        BusinessTxnType.CASH_OUT -> Triple(BizRed, Icons.Rounded.ArrowUpward, "−")
        BusinessTxnType.PAYMENT_OUT -> Triple(BizRed, Icons.Rounded.ArrowUpward, "−")
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(accent.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = txn.txnType.label,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = txn.partyName.ifBlank { txn.category.ifBlank { txn.txnType.label } },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = buildString {
                    append(txn.txnType.label)
                    if (txn.invoiceNo.isNotBlank()) append(" • #${txn.invoiceNo}")
                    append(" • ${MyBusinessCalculator.formatDate(txn.createdAtMillis)}")
                }
                Text(
                    text = meta,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$sign${FormatUtils.inr(txn.totalAmount)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
                if (txn.dueAmount > 0.01) {
                    Text(
                        text = "Due ${FormatUtils.inr(txn.dueAmount)}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BizRed
                    )
                } else {
                    Text(
                        text = txn.mode.label,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
