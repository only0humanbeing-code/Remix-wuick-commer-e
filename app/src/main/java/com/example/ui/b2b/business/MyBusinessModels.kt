package com.example.ui.b2b.business

import android.content.Context
import android.content.Intent
import com.example.model.OrderRecord
import com.example.model.UserProfile
import com.example.util.FormatUtils
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class BusinessSection(val label: String) {
    DASHBOARD("Business Dashboard"),
    PARTIES("Parties"),
    ITEMS("Items"),
    SALE("Sale"),
    PURCHASE("Purchase"),
    EXPENSE("Expense"),
    CASH_BANK("Cash & Bank"),
    REPORTS("Reports")
}

enum class BusinessPartyType(val label: String) {
    CUSTOMER("Customer"),
    SUPPLIER("Supplier")
}

enum class BusinessPaymentMode(val label: String) {
    CASH("Cash"),
    UPI("UPI"),
    BANK("Bank"),
    CARD("Card")
}

enum class BusinessTxnType(val label: String) {
    SALE("Sale"),
    PURCHASE("Purchase"),
    EXPENSE("Expense"),
    CASH_IN("Cash In"),
    CASH_OUT("Cash Out"),
    PAYMENT_IN("Payment In"),
    PAYMENT_OUT("Payment Out")
}

@JsonClass(generateAdapter = true)
data class BusinessCompany(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "My Business",
    val businessType: String = "Kirana / Retail Store",
    val phone: String = "",
    val email: String = "",
    val gstin: String = "",
    val address: String = "",
    val invoicePrefix: String = "INV",
    val gstEnabled: Boolean = true
)

@JsonClass(generateAdapter = true)
data class BusinessParty(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val name: String,
    val phone: String = "",
    val type: String = BusinessPartyType.CUSTOMER.name,
    val gstin: String = "",
    val address: String = "",
    val openingBalance: Double = 0.0 // +ve = You'll Get, -ve = You'll Pay
) {
    val partyType: BusinessPartyType
        get() = runCatching { BusinessPartyType.valueOf(type) }.getOrDefault(BusinessPartyType.CUSTOMER)
}

@JsonClass(generateAdapter = true)
data class BusinessItem(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val name: String,
    val unit: String = "pcs",
    val salePrice: Double = 0.0,
    val purchasePrice: Double = 0.0,
    val stockQty: Double = 0.0,
    val lowStockAlert: Double = 5.0,
    val gstPercent: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class BusinessLineItem(
    val itemId: String? = null,
    val name: String,
    val qty: Double,
    val unit: String = "pcs",
    val rate: Double,
    val gstPercent: Double = 0.0
) {
    val subTotal: Double get() = qty * rate
    val gstAmount: Double get() = subTotal * (gstPercent / 100.0)
    val lineTotal: Double get() = subTotal + gstAmount
}

@JsonClass(generateAdapter = true)
data class BusinessTxn(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val type: String,
    val invoiceNo: String = "",
    val partyId: String? = null,
    val partyName: String = "",
    val items: List<BusinessLineItem> = emptyList(),
    val category: String = "",
    val discountAmount: Double = 0.0,
    val gstAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val paymentMode: String = BusinessPaymentMode.CASH.name,
    val isCredit: Boolean = false,
    val notes: String = "",
    val sourceOrderId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val txnType: BusinessTxnType
        get() = runCatching { BusinessTxnType.valueOf(type) }.getOrDefault(BusinessTxnType.SALE)

    val mode: BusinessPaymentMode
        get() = runCatching { BusinessPaymentMode.valueOf(paymentMode) }.getOrDefault(BusinessPaymentMode.CASH)

    val dueAmount: Double
        get() = when (txnType) {
            BusinessTxnType.SALE, BusinessTxnType.PURCHASE -> (totalAmount - paidAmount).coerceAtLeast(0.0)
            else -> 0.0
        }
}

@JsonClass(generateAdapter = true)
data class BusinessLedgerState(
    val companies: List<BusinessCompany> = emptyList(),
    val activeCompanyId: String = "",
    val parties: List<BusinessParty> = emptyList(),
    val items: List<BusinessItem> = emptyList(),
    val txns: List<BusinessTxn> = emptyList()
)

data class BusinessSummaryMetrics(
    val youWillGet: Double = 0.0,
    val youWillPay: Double = 0.0,
    val totalSales: Double = 0.0,
    val creditSalesDue: Double = 0.0,
    val totalPurchases: Double = 0.0,
    val purchaseDue: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val cashInHand: Double = 0.0,
    val bankBalance: Double = 0.0,
    val stockValue: Double = 0.0,
    val lowStockCount: Int = 0,
    val outputGst: Double = 0.0,
    val inputGst: Double = 0.0,
    val partyBalances: Map<String, Double> = emptyMap()
) {
    val totalLiquid: Double get() = cashInHand + bankBalance
    val netProfit: Double get() = totalSales - totalPurchases - totalExpenses
    val netGstPayable: Double get() = (outputGst - inputGst).coerceAtLeast(0.0)
}

object MyBusinessCalculator {
    fun computeSummary(
        parties: List<BusinessParty>,
        items: List<BusinessItem>,
        txns: List<BusinessTxn>
    ): BusinessSummaryMetrics {
        val partyBalances = mutableMapOf<String, Double>()
        parties.forEach { party ->
            partyBalances[party.id] = party.openingBalance
        }

        var totalSales = 0.0
        var creditSalesDue = 0.0
        var totalPurchases = 0.0
        var purchaseDue = 0.0
        var totalExpenses = 0.0
        var cashInHand = 0.0
        var bankBalance = 0.0
        var outputGst = 0.0
        var inputGst = 0.0

        txns.forEach { txn ->
            val isCash = txn.mode == BusinessPaymentMode.CASH
            fun adjustLiquid(delta: Double) {
                if (isCash) cashInHand += delta else bankBalance += delta
            }

            when (txn.txnType) {
                BusinessTxnType.SALE -> {
                    totalSales += txn.totalAmount
                    outputGst += txn.gstAmount
                    val due = txn.dueAmount
                    creditSalesDue += due
                    if (txn.partyId != null && due > 0.0) {
                        partyBalances[txn.partyId] = (partyBalances[txn.partyId] ?: 0.0) + due
                    }
                    if (txn.paidAmount > 0.0) {
                        adjustLiquid(txn.paidAmount)
                    }
                }
                BusinessTxnType.PURCHASE -> {
                    totalPurchases += txn.totalAmount
                    inputGst += txn.gstAmount
                    val due = txn.dueAmount
                    purchaseDue += due
                    if (txn.partyId != null && due > 0.0) {
                        partyBalances[txn.partyId] = (partyBalances[txn.partyId] ?: 0.0) - due
                    }
                    if (txn.paidAmount > 0.0) {
                        adjustLiquid(-txn.paidAmount)
                    }
                }
                BusinessTxnType.EXPENSE -> {
                    totalExpenses += txn.totalAmount
                    adjustLiquid(-txn.totalAmount)
                }
                BusinessTxnType.CASH_IN -> {
                    adjustLiquid(txn.totalAmount)
                }
                BusinessTxnType.CASH_OUT -> {
                    adjustLiquid(-txn.totalAmount)
                }
                BusinessTxnType.PAYMENT_IN -> {
                    if (txn.partyId != null) {
                        partyBalances[txn.partyId] = (partyBalances[txn.partyId] ?: 0.0) - txn.totalAmount
                    }
                    adjustLiquid(txn.totalAmount)
                }
                BusinessTxnType.PAYMENT_OUT -> {
                    if (txn.partyId != null) {
                        partyBalances[txn.partyId] = (partyBalances[txn.partyId] ?: 0.0) + txn.totalAmount
                    }
                    adjustLiquid(-txn.totalAmount)
                }
            }
        }

        val youWillGet = partyBalances.values.filter { it > 0.01 }.sum()
        val youWillPay = partyBalances.values.filter { it < -0.01 }.sumOf { -it }
        val stockValue = items.sumOf { (it.stockQty.coerceAtLeast(0.0)) * it.purchasePrice.coerceAtLeast(0.0) }
        val lowStockCount = items.count { it.stockQty <= it.lowStockAlert }

        return BusinessSummaryMetrics(
            youWillGet = youWillGet,
            youWillPay = youWillPay,
            totalSales = totalSales,
            creditSalesDue = creditSalesDue,
            totalPurchases = totalPurchases,
            purchaseDue = purchaseDue,
            totalExpenses = totalExpenses,
            cashInHand = cashInHand,
            bankBalance = bankBalance,
            stockValue = stockValue,
            lowStockCount = lowStockCount,
            outputGst = outputGst,
            inputGst = inputGst,
            partyBalances = partyBalances
        )
    }

    fun formatDate(millis: Long): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
    }

    fun isSameDay(a: Long, b: Long): Boolean {
        val calA = Calendar.getInstance().apply { timeInMillis = a }
        val calB = Calendar.getInstance().apply { timeInMillis = b }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
            calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }

    fun nextInvoiceNumber(company: BusinessCompany, txns: List<BusinessTxn>, type: BusinessTxnType): String {
        val prefix = if (type == BusinessTxnType.SALE) {
            company.invoicePrefix.ifBlank { "INV" }
        } else {
            "PUR"
        }
        val count = txns.count { it.companyId == company.id && it.txnType == type } + 1
        return "$prefix-${count.toString().padStart(3, '0')}"
    }

    fun buildInvoiceShareText(company: BusinessCompany, txn: BusinessTxn): String {
        val sb = StringBuilder()
        sb.appendLine(company.name.uppercase(Locale.getDefault()))
        if (company.gstin.isNotBlank()) sb.appendLine("GSTIN: ${company.gstin}")
        if (company.phone.isNotBlank()) sb.appendLine("Ph: ${company.phone}")
        sb.appendLine("----------------------------")
        val docTitle = if (txn.txnType == BusinessTxnType.SALE) "TAX INVOICE" else "PURCHASE BILL"
        sb.appendLine("$docTitle: ${txn.invoiceNo.ifBlank { txn.id.take(6).uppercase() }}")
        sb.appendLine("Date: ${formatDate(txn.createdAtMillis)}")
        if (txn.partyName.isNotBlank()) sb.appendLine("Party: ${txn.partyName}")
        sb.appendLine("----------------------------")
        txn.items.forEach { line ->
            sb.appendLine("${line.name}")
            sb.appendLine("  ${formatQty(line.qty)} ${line.unit} x ${FormatUtils.inr(line.rate)} = ${FormatUtils.inr(line.lineTotal)}")
        }
        if (txn.discountAmount > 0.0) {
            sb.appendLine("Discount: -${FormatUtils.inr(txn.discountAmount)}")
        }
        if (txn.gstAmount > 0.0) {
            sb.appendLine("GST: ${FormatUtils.inr(txn.gstAmount)}")
        }
        sb.appendLine("----------------------------")
        sb.appendLine("TOTAL: ${FormatUtils.inr(txn.totalAmount)}")
        sb.appendLine("Paid (${txn.mode.label}): ${FormatUtils.inr(txn.paidAmount)}")
        if (txn.dueAmount > 0.01) {
            sb.appendLine("BALANCE DUE: ${FormatUtils.inr(txn.dueAmount)}")
        } else {
            sb.appendLine("Status: PAID")
        }
        sb.appendLine("----------------------------")
        sb.appendLine("Thank you for your business!")
        return sb.toString()
    }

    fun buildPartyReminderText(company: BusinessCompany, party: BusinessParty, balance: Double): String {
        val action = if (balance > 0) "pending receivable" else "pending payable"
        val amt = FormatUtils.inr(kotlin.math.abs(balance))
        return "Hello ${party.name},\nThis is a friendly reminder from ${company.name} regarding your $action balance of $amt.\nThank you!"
    }

    fun buildSummaryReportText(company: BusinessCompany, metrics: BusinessSummaryMetrics): String {
        return buildString {
            appendLine("${company.name} — Business Summary Report")
            appendLine("Generated: ${formatDate(System.currentTimeMillis())}")
            appendLine("----------------------------")
            appendLine("Total Sales: ${FormatUtils.inr(metrics.totalSales)}")
            appendLine("Total Purchases: ${FormatUtils.inr(metrics.totalPurchases)}")
            appendLine("Total Expenses: ${FormatUtils.inr(metrics.totalExpenses)}")
            appendLine("Net Profit/Loss: ${FormatUtils.inr(metrics.netProfit)}")
            appendLine("----------------------------")
            appendLine("You'll Get (Receivable): ${FormatUtils.inr(metrics.youWillGet)}")
            appendLine("You'll Pay (Payable): ${FormatUtils.inr(metrics.youWillPay)}")
            appendLine("Cash in Hand: ${FormatUtils.inr(metrics.cashInHand)}")
            appendLine("Bank / UPI Balance: ${FormatUtils.inr(metrics.bankBalance)}")
            appendLine("Stock Value: ${FormatUtils.inr(metrics.stockValue)} (${metrics.lowStockCount} low stock)")
            appendLine("Net GST Payable: ${FormatUtils.inr(metrics.netGstPayable)}")
        }
    }

    fun formatQty(qty: Double): String {
        return if (qty % 1.0 == 0.0) qty.toInt().toString() else String.format(Locale.getDefault(), "%.2f", qty)
    }

    fun sharePlainText(context: Context, subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(intent, subject)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(chooser) }
    }

    fun mapMetlOrdersToPurchaseTxns(
        companyId: String,
        orders: List<OrderRecord>,
        existingTxns: List<BusinessTxn>
    ): List<BusinessTxn> {
        val importedIds = existingTxns.mapNotNull { it.sourceOrderId }.toSet()
        return orders
            .filter { it.id !in importedIds }
            .map { order ->
                BusinessTxn(
                    companyId = companyId,
                    type = BusinessTxnType.PURCHASE.name,
                    invoiceNo = "METL-${order.id.takeLast(5).uppercase()}",
                    partyName = "Metl quick Wholesale",
                    items = order.items.map { li ->
                        BusinessLineItem(
                            itemId = null,
                            name = "${li.productName} (${li.variantLabel})",
                            qty = li.quantity.toDouble(),
                            unit = "pcs",
                            rate = li.unitPrice,
                            gstPercent = 0.0
                        )
                    },
                    totalAmount = order.grandTotal,
                    paidAmount = if (order.paymentMethodLabel.contains("COD", ignoreCase = true)) 0.0 else order.grandTotal,
                    paymentMode = when {
                        order.paymentMethodLabel.contains("UPI", ignoreCase = true) -> BusinessPaymentMode.UPI.name
                        order.paymentMethodLabel.contains("Card", ignoreCase = true) -> BusinessPaymentMode.CARD.name
                        order.paymentMethodLabel.contains("COD", ignoreCase = true) -> BusinessPaymentMode.CASH.name
                        else -> BusinessPaymentMode.BANK.name
                    },
                    isCredit = order.paymentMethodLabel.contains("COD", ignoreCase = true),
                    notes = "Imported from Metl B2B Order #${order.id}",
                    sourceOrderId = order.id,
                    createdAtMillis = order.createdAtMillis
                )
            }
    }
}

class MyBusinessStore(context: Context) {
    private val prefs = context.getSharedPreferences("metl_b2b_my_business_ledger_v1", Context.MODE_PRIVATE)
    private val legacyPrefs = context.getSharedPreferences("metl_b2b_business_profile", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val adapter = moshi.adapter(BusinessLedgerState::class.java)

    fun load(userProfile: UserProfile): BusinessLedgerState {
        val raw = prefs.getString(KEY_STATE, null)
        if (!raw.isNullOrBlank()) {
            val parsed = runCatching { adapter.fromJson(raw) }.getOrNull()
            if (parsed != null && parsed.companies.isNotEmpty()) {
                val validActiveId = if (parsed.companies.any { it.id == parsed.activeCompanyId }) {
                    parsed.activeCompanyId
                } else {
                    parsed.companies.first().id
                }
                return parsed.copy(activeCompanyId = validActiveId)
            }
        }
        val legacyName = legacyPrefs.getString("business_name", "").orEmpty().trim()
        val legacyGstin = legacyPrefs.getString("gstin", "").orEmpty().trim()
        val initialCompany = BusinessCompany(
            id = "comp_default",
            name = legacyName.ifBlank { "${userProfile.name.ifBlank { "My" }}'s Business" },
            businessType = "Kirana / Retail Store",
            phone = userProfile.phone.ifBlank { "" },
            email = userProfile.email.ifBlank { "" },
            gstin = legacyGstin
        )
        return BusinessLedgerState(
            companies = listOf(initialCompany),
            activeCompanyId = initialCompany.id
        ).also(::save)
    }

    fun save(state: BusinessLedgerState) {
        val json = runCatching { adapter.toJson(state) }.getOrNull() ?: return
        prefs.edit().putString(KEY_STATE, json).apply()
        val active = state.companies.firstOrNull { it.id == state.activeCompanyId }
        if (active != null) {
            legacyPrefs.edit()
                .putString("business_name", active.name)
                .putString("gstin", active.gstin)
                .apply()
        }
    }

    fun exportJson(state: BusinessLedgerState): String {
        return runCatching { adapter.toJson(state) }.getOrDefault("{}")
    }

    fun importJson(raw: String): BusinessLedgerState? {
        return runCatching {
            val parsed = adapter.fromJson(raw) ?: return@runCatching null
            if (parsed.companies.isEmpty()) return@runCatching null
            parsed.also(::save)
        }.getOrNull()
    }

    companion object {
        private const val KEY_STATE = "ledger_state_json"
    }
}

val BusinessExpenseCategories = listOf(
    "Rent",
    "Staff Salary",
    "Electricity & Gas",
    "Raw Material",
    "Transport",
    "Packaging",
    "Maintenance",
    "Misc"
)

val BusinessTypes = listOf(
    "Kirana / Retail Store",
    "Restaurant / Café",
    "Hotel / Lodge",
    "Wholesale Distributor",
    "Bakery / Sweet Shop",
    "Other Business"
)

val BusinessUnits = listOf("pcs", "kg", "g", "ltr", "ml", "box", "pack", "dozen", "plate")
