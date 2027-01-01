package com.example.ui.b2b.business

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.FormatUtils

private val RepBlue = Color(0xFF1D4ED8)
private val RepGreen = Color(0xFF059669)
private val RepRed = Color(0xFFDC2626)
private val RepAmber = Color(0xFFD97706)

@Composable
fun MyBusinessReportsTab(
    company: BusinessCompany,
    parties: List<BusinessParty>,
    items: List<BusinessItem>,
    txns: List<BusinessTxn>,
    metrics: BusinessSummaryMetrics,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val todayTxns = remember(txns) {
        val now = System.currentTimeMillis()
        txns.filter { MyBusinessCalculator.isSameDay(it.createdAtMillis, now) }
    }
    val lowStockItems = remember(items) {
        items.filter { it.stockQty <= it.lowStockAlert }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("my_business_reports_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Business Reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(
                    onClick = {
                        val txt = MyBusinessCalculator.buildSummaryReportText(company, metrics)
                        MyBusinessCalculator.sharePlainText(context, "${company.name} Report", txt)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RepBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Report", color = Color.White)
                }
            }
        }

        // Profit & Loss Report
        item {
            ReportCard(title = "Profit & Loss Statement") {
                ReportRow("Total Sales (+)", FormatUtils.inr(metrics.totalSales), RepGreen)
                ReportRow("Total Purchases (−)", FormatUtils.inr(metrics.totalPurchases), RepBlue)
                ReportRow("Operating Expenses (−)", FormatUtils.inr(metrics.totalExpenses), RepAmber)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                val isProfit = metrics.netProfit >= 0
                ReportRow(
                    if (isProfit) "Net Profit" else "Net Loss",
                    FormatUtils.inr(kotlin.math.abs(metrics.netProfit)),
                    if (isProfit) RepGreen else RepRed,
                    bold = true
                )
            }
        }

        // GST Summary
        item {
            ReportCard(title = "GST Summary") {
                ReportRow("Output GST (Sales)", FormatUtils.inr(metrics.outputGst), MaterialTheme.colorScheme.onSurface)
                ReportRow("Input GST (Purchases)", FormatUtils.inr(metrics.inputGst), MaterialTheme.colorScheme.onSurface)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                ReportRow("Net GST Payable", FormatUtils.inr(metrics.netGstPayable), RepBlue, bold = true)
            }
        }

        // Receivables & Payables
        item {
            ReportCard(title = "Parties Balance (${parties.size} parties)") {
                ReportRow("You'll Get (Receivable)", FormatUtils.inr(metrics.youWillGet), RepGreen)
                ReportRow("You'll Pay (Payable)", FormatUtils.inr(metrics.youWillPay), RepRed)
                ReportRow("Cash in Hand", FormatUtils.inr(metrics.cashInHand), MaterialTheme.colorScheme.onSurface)
                ReportRow("Bank / UPI Balance", FormatUtils.inr(metrics.bankBalance), MaterialTheme.colorScheme.onSurface)
            }
        }

        // Day Book (Today)
        item {
            ReportCard(title = "Day Book (Today • ${todayTxns.size} entries)") {
                if (todayTxns.isEmpty()) {
                    Text("No entries recorded today.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    todayTxns.sortedByDescending { it.createdAtMillis }.forEach { txn ->
                        ReportRow(
                            "${txn.txnType.label}: ${txn.partyName.ifBlank { txn.category.ifBlank { txn.mode.label } }}",
                            FormatUtils.inr(txn.totalAmount),
                            MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Low Stock Report
        item {
            ReportCard(title = "Low Stock Report (${lowStockItems.size} items)") {
                if (lowStockItems.isEmpty()) {
                    Text("All items are adequately stocked.", fontSize = 12.sp, color = RepGreen)
                } else {
                    lowStockItems.forEach { item ->
                        ReportRow(
                            item.name,
                            "${MyBusinessCalculator.formatQty(item.stockQty)} ${item.unit}",
                            RepAmber
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            HorizontalDivider()
            content()
        }
    }
}

@Composable
private fun ReportRow(label: String, value: String, valueColor: Color, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = if (bold) 13.5.sp else 12.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            fontSize = if (bold) 14.sp else 12.5.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
fun InvoiceEntryDialog(
    isSale: Boolean,
    company: BusinessCompany,
    parties: List<BusinessParty>,
    inventoryItems: List<BusinessItem>,
    existingTxns: List<BusinessTxn>,
    preselectedParty: BusinessParty?,
    onDismiss: () -> Unit,
    onSave: (BusinessTxn) -> Unit
) {
    val type = if (isSale) BusinessTxnType.SALE else BusinessTxnType.PURCHASE
    var isCredit by remember { mutableStateOf(false) }
    var selectedParty by remember { mutableStateOf(preselectedParty) }
    var showPartyMenu by remember { mutableStateOf(false) }
    var customPartyName by remember { mutableStateOf(preselectedParty?.name.orEmpty()) }
    var paymentMode by remember { mutableStateOf(BusinessPaymentMode.CASH) }
    var discountText by remember { mutableStateOf("") }
    var paidText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }

    var lineName by remember { mutableStateOf("") }
    var lineQty by remember { mutableStateOf("1") }
    var lineRate by remember { mutableStateOf("") }
    var lineGst by remember { mutableStateOf(if (company.gstEnabled) "5" else "0") }
    var lineItemId by remember { mutableStateOf<String?>(null) }
    var lineUnit by remember { mutableStateOf("pcs") }
    var showItemPicker by remember { mutableStateOf(false) }

    val lineItems = remember { mutableStateListOf<BusinessLineItem>() }
    val subTotal = lineItems.sumOf { it.subTotal }
    val gstTotal = lineItems.sumOf { it.gstAmount }
    val discount = discountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val grandTotal = (subTotal + gstTotal - discount).coerceAtLeast(0.0)
    val effectivePaid = if (isCredit) {
        (paidText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, grandTotal)
    } else {
        grandTotal
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isSale) "New Sale Invoice" else "New Purchase Bill",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isCredit,
                        onClick = { isCredit = false },
                        label = { Text("Cash / Paid") }
                    )
                    FilterChip(
                        selected = isCredit,
                        onClick = { isCredit = true },
                        label = { Text("Credit Sale") }
                    )
                }

                Box {
                    OutlinedTextField(
                        value = customPartyName,
                        onValueChange = {
                            customPartyName = it
                            selectedParty = parties.firstOrNull { p -> p.name.equals(it.trim(), ignoreCase = true) }
                        },
                        label = { Text(if (isSale) "Customer / Party Name" else "Supplier / Vendor Name") },
                        trailingIcon = {
                            if (parties.isNotEmpty()) {
                                TextButton(onClick = { showPartyMenu = true }) { Text("Pick") }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(expanded = showPartyMenu, onDismissRequest = { showPartyMenu = false }) {
                        parties.forEach { p ->
                            DropdownMenuItem(
                                text = { Text("${p.name} (${p.partyType.label})") },
                                onClick = {
                                    selectedParty = p
                                    customPartyName = p.name
                                    showPartyMenu = false
                                }
                            )
                        }
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Add Item", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (inventoryItems.isNotEmpty()) {
                        Box {
                            TextButton(onClick = { showItemPicker = true }) {
                                Text("From Stock")
                            }
                            DropdownMenu(expanded = showItemPicker, onDismissRequest = { showItemPicker = false }) {
                                inventoryItems.forEach { inv ->
                                    DropdownMenuItem(
                                        text = { Text("${inv.name} (${MyBusinessCalculator.formatQty(inv.stockQty)} ${inv.unit})") },
                                        onClick = {
                                            lineItemId = inv.id
                                            lineName = inv.name
                                            lineUnit = inv.unit
                                            lineRate = (if (isSale) inv.salePrice else inv.purchasePrice).toString()
                                            lineGst = MyBusinessCalculator.formatQty(inv.gstPercent)
                                            showItemPicker = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = lineName,
                    onValueChange = { lineName = it; lineItemId = null },
                    label = { Text("Item Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = lineQty,
                        onValueChange = { lineQty = it },
                        label = { Text("Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lineRate,
                        onValueChange = { lineRate = it },
                        label = { Text("Rate ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    if (company.gstEnabled) {
                        OutlinedTextField(
                            value = lineGst,
                            onValueChange = { lineGst = it },
                            label = { Text("GST%") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        val qtyVal = lineQty.toDoubleOrNull() ?: 0.0
                        val rateVal = lineRate.toDoubleOrNull() ?: 0.0
                        if (lineName.isNotBlank() && qtyVal > 0 && rateVal >= 0) {
                            lineItems.add(
                                BusinessLineItem(
                                    itemId = lineItemId,
                                    name = lineName.trim(),
                                    qty = qtyVal,
                                    unit = lineUnit,
                                    rate = rateVal,
                                    gstPercent = if (company.gstEnabled) (lineGst.toDoubleOrNull() ?: 0.0) else 0.0
                                )
                            )
                            lineItemId = null
                            lineName = ""
                            lineQty = "1"
                            lineRate = ""
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Line Item")
                }

                lineItems.forEachIndexed { idx, li ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(li.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("${MyBusinessCalculator.formatQty(li.qty)} x ${FormatUtils.inr(li.rate)}", fontSize = 10.5.sp)
                        }
                        Text(FormatUtils.inr(li.lineTotal), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { lineItems.removeAt(idx) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", modifier = Modifier.size(16.dp), tint = RepRed)
                        }
                    }
                }

                HorizontalDivider()
                OutlinedTextField(
                    value = discountText,
                    onValueChange = { discountText = it },
                    label = { Text("Discount ₹ (Optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(BusinessPaymentMode.entries) { m ->
                        FilterChip(
                            selected = paymentMode == m,
                            onClick = { paymentMode = m },
                            label = { Text(m.label, fontSize = 11.5.sp) }
                        )
                    }
                }
                if (isCredit) {
                    OutlinedTextField(
                        value = paidText,
                        onValueChange = { paidText = it },
                        label = { Text("Received / Paid Now ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Notes (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RepBlue.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Total: ${FormatUtils.inr(grandTotal)}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = RepBlue)
                        if (isCredit) {
                            Text("Balance Due: ${FormatUtils.inr((grandTotal - effectivePaid).coerceAtLeast(0.0))}", fontSize = 12.sp, color = RepRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                enabled = lineItems.isNotEmpty() || (lineName.isNotBlank() && (lineRate.toDoubleOrNull() ?: 0.0) > 0.0),
                colors = ButtonDefaults.buttonColors(containerColor = if (isSale) RepGreen else RepBlue),
                onClick = {
                    val finalItems = if (lineItems.isNotEmpty()) {
                        lineItems.toList()
                    } else {
                        val qtyVal = (lineQty.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.01)
                        val rateVal = (lineRate.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                        listOf(
                            BusinessLineItem(
                                itemId = lineItemId,
                                name = lineName.trim(),
                                qty = qtyVal,
                                unit = lineUnit,
                                rate = rateVal,
                                gstPercent = if (company.gstEnabled) (lineGst.toDoubleOrNull() ?: 0.0) else 0.0
                            )
                        )
                    }
                    val fSub = finalItems.sumOf { it.subTotal }
                    val fGst = finalItems.sumOf { it.gstAmount }
                    val fTotal = (fSub + fGst - discount).coerceAtLeast(0.0)
                    val fPaid = if (isCredit) (paidText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, fTotal) else fTotal
                    onSave(
                        BusinessTxn(
                            companyId = company.id,
                            type = type.name,
                            invoiceNo = MyBusinessCalculator.nextInvoiceNumber(company, existingTxns, type),
                            partyId = selectedParty?.id,
                            partyName = customPartyName.trim().ifBlank { if (isSale) "Walk-in Customer" else "Supplier" },
                            items = finalItems,
                            discountAmount = discount,
                            gstAmount = fGst,
                            totalAmount = fTotal,
                            paidAmount = fPaid,
                            paymentMode = paymentMode.name,
                            isCredit = isCredit && fPaid < fTotal,
                            notes = notesText.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("biz_save_invoice_btn")
            ) {
                Text("Save", color = Color.White)
            }
        }
    )
}

@Composable
fun AddPartyDialog(
    companyId: String,
    onDismiss: () -> Unit,
    onSave: (BusinessParty) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gstin by remember { mutableStateOf("") }
    var partyType by remember { mutableStateOf(BusinessPartyType.CUSTOMER) }
    var openingAmt by remember { mutableStateOf("") }
    var isToGet by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Party", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = partyType == BusinessPartyType.CUSTOMER,
                        onClick = { partyType = BusinessPartyType.CUSTOMER; isToGet = true },
                        label = { Text("Customer") }
                    )
                    FilterChip(
                        selected = partyType == BusinessPartyType.SUPPLIER,
                        onClick = { partyType = BusinessPartyType.SUPPLIER; isToGet = false },
                        label = { Text("Supplier") }
                    )
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Party Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = gstin, onValueChange = { gstin = it.uppercase() }, label = { Text("GSTIN (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = openingAmt, onValueChange = { openingAmt = it }, label = { Text("Opening Balance ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isToGet, onClick = { isToGet = true }, label = { Text("To Collect") })
                    FilterChip(selected = !isToGet, onClick = { isToGet = false }, label = { Text("To Pay") })
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RepBlue),
                onClick = {
                    val rawAmt = openingAmt.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    onSave(
                        BusinessParty(
                            companyId = companyId,
                            name = name.trim(),
                            phone = phone.trim(),
                            type = partyType.name,
                            gstin = gstin.trim(),
                            openingBalance = if (isToGet) rawAmt else -rawAmt
                        )
                    )
                }
            ) { Text("Save Party", color = Color.White) }
        }
    )
}

@Composable
fun AddItemDialog(
    companyId: String,
    onDismiss: () -> Unit,
    onSave: (BusinessItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("pcs") }
    var salePrice by remember { mutableStateOf("") }
    var purchasePrice by remember { mutableStateOf("") }
    var stockQty by remember { mutableStateOf("") }
    var gstPercent by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Inventory Item", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(BusinessUnits) { u ->
                        FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u, fontSize = 11.5.sp) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = salePrice, onValueChange = { salePrice = it }, label = { Text("Sale ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = purchasePrice, onValueChange = { purchasePrice = it }, label = { Text("Buy ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = stockQty, onValueChange = { stockQty = it }, label = { Text("Stock Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = gstPercent, onValueChange = { gstPercent = it }, label = { Text("GST %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RepBlue),
                onClick = {
                    onSave(
                        BusinessItem(
                            companyId = companyId,
                            name = name.trim(),
                            unit = unit,
                            salePrice = salePrice.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            purchasePrice = purchasePrice.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            stockQty = stockQty.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            gstPercent = gstPercent.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        )
                    )
                }
            ) { Text("Save Item", color = Color.White) }
        }
    )
}

@Composable
fun QuickMoneyEntryDialog(
    title: String,
    accent: Color,
    categories: List<String>? = null,
    onDismiss: () -> Unit,
    onSave: (amount: Double, mode: BusinessPaymentMode, category: String, notes: String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(BusinessPaymentMode.CASH) }
    var category by remember { mutableStateOf(categories?.firstOrNull().orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount ₹ *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!categories.isNullOrEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, fontSize = 11.5.sp) })
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(BusinessPaymentMode.entries) { m ->
                        FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m.label, fontSize = 11.5.sp) })
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                enabled = (amount.toDoubleOrNull() ?: 0.0) > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                onClick = { onSave(amount.toDoubleOrNull() ?: 0.0, mode, category, notes.trim()) }
            ) { Text("Save", color = Color.White) }
        }
    )
}

@Composable
fun InvoiceDetailDialog(
    company: BusinessCompany,
    txn: BusinessTxn,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val receiptText = remember(company, txn) { MyBusinessCalculator.buildInvoiceShareText(company, txn) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (txn.invoiceNo.isNotBlank()) "${txn.txnType.label} #${txn.invoiceNo}" else txn.txnType.label,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = receiptText,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        dismissButton = {
            TextButton(onClick = onDelete) { Text("Delete", color = RepRed) }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = RepBlue),
                onClick = { MyBusinessCalculator.sharePlainText(context, "Receipt ${txn.invoiceNo}", receiptText) }
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Share", color = Color.White)
            }
        }
    )
}

@Composable
fun CompanySettingsDialog(
    companies: List<BusinessCompany>,
    activeCompany: BusinessCompany,
    onSwitchCompany: (String) -> Unit,
    onSaveCompany: (BusinessCompany) -> Unit,
    onAddCompany: (BusinessCompany) -> Unit,
    onDismiss: () -> Unit
) {
    var editName by remember(activeCompany.id) { mutableStateOf(activeCompany.name) }
    var editType by remember(activeCompany.id) { mutableStateOf(activeCompany.businessType) }
    var editGstin by remember(activeCompany.id) { mutableStateOf(activeCompany.gstin) }
    var editPhone by remember(activeCompany.id) { mutableStateOf(activeCompany.phone) }
    var editPrefix by remember(activeCompany.id) { mutableStateOf(activeCompany.invoicePrefix) }
    var editGstOn by remember(activeCompany.id) { mutableStateOf(activeCompany.gstEnabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Company & Settings", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Switch Company", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                companies.forEach { c ->
                    val isCur = c.id == activeCompany.id
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCur) RepBlue.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth().clickable { onSwitchCompany(c.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(c.businessType, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isCur) Icon(Icons.Rounded.Check, contentDescription = "Active", tint = RepBlue)
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        val next = BusinessCompany(
                            name = "New Store ${companies.size + 1}",
                            businessType = "Restaurant / Café"
                        )
                        onAddCompany(next)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Another Business")
                }

                HorizontalDivider()
                OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Business Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(BusinessTypes) { t ->
                        FilterChip(selected = editType == t, onClick = { editType = t }, label = { Text(t, fontSize = 11.sp) })
                    }
                }
                OutlinedTextField(value = editGstin, onValueChange = { editGstin = it.uppercase() }, label = { Text("GSTIN (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = editPhone, onValueChange = { editPhone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = editPrefix, onValueChange = { editPrefix = it.uppercase().take(6) }, label = { Text("Invoice Prefix") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("GST Billing Enabled")
                    Switch(checked = editGstOn, onCheckedChange = { editGstOn = it })
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = RepBlue),
                onClick = {
                    onSaveCompany(
                        activeCompany.copy(
                            name = editName.trim().ifBlank { activeCompany.name },
                            businessType = editType,
                            gstin = editGstin.trim(),
                            phone = editPhone.trim(),
                            invoicePrefix = editPrefix.ifBlank { "INV" },
                            gstEnabled = editGstOn
                        )
                    )
                }
            ) { Text("Save", color = Color.White) }
        }
    )
}

@Composable
fun BackupRestoreDialog(
    exportJson: String,
    onRestore: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var pasteText by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Backup & Restore", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Export your business ledger as a JSON backup or paste a saved backup below to restore.", style = MaterialTheme.typography.bodySmall)
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RepBlue),
                    onClick = { MyBusinessCalculator.sharePlainText(context, "My Business Ledger Backup", exportJson) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share / Export Backup", color = Color.White)
                }
                OutlinedTextField(
                    value = pasteText,
                    onValueChange = { pasteText = it; statusMsg = "" },
                    label = { Text("Paste Backup JSON") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                if (statusMsg.isNotBlank()) {
                    Text(statusMsg, fontSize = 12.sp, color = if (statusMsg.startsWith("Restored")) RepGreen else RepRed)
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        confirmButton = {
            Button(
                enabled = pasteText.isNotBlank(),
                onClick = {
                    statusMsg = if (onRestore(pasteText.trim())) "Restored successfully!" else "Invalid backup JSON."
                }
            ) { Text("Restore") }
        }
    )
}
