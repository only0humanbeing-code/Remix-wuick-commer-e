package com.example.ui.b2b.business

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OrderRecord
import com.example.model.UserProfile
import kotlinx.coroutines.launch

private val BizHeaderBlue = Color(0xFF1D4ED8)
private val BizHeaderBlueDeep = Color(0xFF1E40AF)
private val BizFabCrimson = Color(0xFFB91C1C)
private val BizAccentGreen = Color(0xFF059669)
private val BizAccentRed = Color(0xFFDC2626)
private val BizAccentAmber = Color(0xFFD97706)

@Composable
fun MyBusinessScreen(
    userProfile: UserProfile,
    orders: List<OrderRecord>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val store = remember(context) { MyBusinessStore(context) }
    var ledgerState by remember { mutableStateOf(store.load(userProfile)) }
    var currentSectionName by rememberSaveable { mutableStateOf(BusinessSection.DASHBOARD.name) }
    val currentSection = remember(currentSectionName) {
        runCatching { BusinessSection.valueOf(currentSectionName) }.getOrDefault(BusinessSection.DASHBOARD)
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    // Dialog states
    var showSaleDialog by remember { mutableStateOf(false) }
    var salePreselectedParty by remember { mutableStateOf<BusinessParty?>(null) }
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var showAddPartyDialog by remember { mutableStateOf(false) }
    var showAddItemDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showCashInDialog by remember { mutableStateOf(false) }
    var showCashOutDialog by remember { mutableStateOf(false) }
    var paymentDialogState by remember { mutableStateOf<Pair<BusinessParty, Boolean>?>(null) }
    var selectedTxnForDetail by remember { mutableStateOf<BusinessTxn?>(null) }
    var showCompanySettingsDialog by remember { mutableStateOf(false) }
    var showBackupRestoreDialog by remember { mutableStateOf(false) }

    fun updateState(next: BusinessLedgerState) {
        ledgerState = next
        store.save(next)
    }

    fun showToast(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val activeCompany = remember(ledgerState) {
        ledgerState.companies.firstOrNull { it.id == ledgerState.activeCompanyId }
            ?: ledgerState.companies.firstOrNull()
            ?: BusinessCompany(id = "comp_default", name = "My Business")
    }
    val companyParties = remember(ledgerState, activeCompany.id) {
        ledgerState.parties.filter { it.companyId == activeCompany.id }
    }
    val companyItems = remember(ledgerState, activeCompany.id) {
        ledgerState.items.filter { it.companyId == activeCompany.id }
    }
    val companyTxns = remember(ledgerState, activeCompany.id) {
        ledgerState.txns.filter { it.companyId == activeCompany.id }
    }
    val metrics = remember(companyParties, companyItems, companyTxns) {
        MyBusinessCalculator.computeSummary(companyParties, companyItems, companyTxns)
    }
    val unsyncedPurchases = remember(orders, companyTxns, activeCompany.id) {
        MyBusinessCalculator.mapMetlOrdersToPurchaseTxns(activeCompany.id, orders, companyTxns)
    }

    fun syncMetlOrders() {
        if (unsyncedPurchases.isEmpty()) {
            showToast("All Metl B2B orders are already imported.")
            return
        }
        updateState(ledgerState.copy(txns = ledgerState.txns + unsyncedPurchases))
        showToast("Imported ${unsyncedPurchases.size} Metl B2B order${if (unsyncedPurchases.size > 1) "s" else ""} into Purchases.")
    }

    fun saveInvoiceWithStockUpdate(txn: BusinessTxn) {
        val sign = if (txn.txnType == BusinessTxnType.SALE) -1.0 else 1.0
        val qtyDeltas = mutableMapOf<String, Double>()
        txn.items.forEach { li ->
            val id = li.itemId
            if (!id.isNullOrBlank()) {
                qtyDeltas[id] = (qtyDeltas[id] ?: 0.0) + (li.qty * sign)
            }
        }
        val updatedItems = if (qtyDeltas.isEmpty()) {
            ledgerState.items
        } else {
            ledgerState.items.map { inv ->
                val delta = qtyDeltas[inv.id]
                if (delta != null) {
                    inv.copy(stockQty = (inv.stockQty + delta).coerceAtLeast(0.0))
                } else {
                    inv
                }
            }
        }
        updateState(
            ledgerState.copy(
                items = updatedItems,
                txns = ledgerState.txns + txn
            )
        )
        showToast("${txn.txnType.label} #${txn.invoiceNo} saved")
    }

    fun settleDue(txn: BusinessTxn) {
        val updatedTxns = ledgerState.txns.map { current ->
            if (current.id == txn.id) {
                current.copy(paidAmount = current.totalAmount, isCredit = false)
            } else {
                current
            }
        }
        updateState(ledgerState.copy(txns = updatedTxns))
        showToast("Marked ${txn.invoiceNo.ifBlank { txn.txnType.label }} as paid")
    }

    fun navigateTo(section: BusinessSection) {
        currentSectionName = section.name
        scope.launch { drawerState.close() }
    }

    BackHandler {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            currentSection != BusinessSection.DASHBOARD -> currentSectionName = BusinessSection.DASHBOARD.name
            else -> onBackClick()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(298.dp)
                    .fillMaxHeight()
                    .testTag("my_business_drawer"),
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                ) {
                    // Royal-blue Vyapar-style Company Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(BizHeaderBlue, BizHeaderBlueDeep)))
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    modifier = Modifier.size(50.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Storefront,
                                            contentDescription = activeCompany.name,
                                            tint = BizHeaderBlue,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeCompany.name.uppercase(),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val contact = activeCompany.email.ifBlank {
                                        activeCompany.phone.ifBlank {
                                            userProfile.email.ifBlank { activeCompany.businessType }
                                        }
                                    }
                                    Text(
                                        text = contact,
                                        color = Color.White.copy(alpha = 0.86f),
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        scope.launch { drawerState.close() }
                                        showCompanySettingsDialog = true
                                    }
                                    .padding(vertical = 4.dp)
                                    .testTag("biz_change_company_btn"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Change Company",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Change Company",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    BizDrawerRow(
                        label = "Parties",
                        icon = Icons.Rounded.Group,
                        selected = currentSection == BusinessSection.PARTIES,
                        onClick = { navigateTo(BusinessSection.PARTIES) }
                    )
                    BizDrawerRow(
                        label = "Items",
                        icon = Icons.Rounded.Inventory2,
                        selected = currentSection == BusinessSection.ITEMS,
                        onClick = { navigateTo(BusinessSection.ITEMS) }
                    )
                    BizDrawerRow(
                        label = "Business Dashboard",
                        icon = Icons.Rounded.Dashboard,
                        selected = currentSection == BusinessSection.DASHBOARD,
                        onClick = { navigateTo(BusinessSection.DASHBOARD) }
                    )
                    BizDrawerRow(
                        label = "Reports",
                        icon = Icons.Rounded.Assessment,
                        selected = currentSection == BusinessSection.REPORTS,
                        onClick = { navigateTo(BusinessSection.REPORTS) }
                    )
                    BizDrawerRow(
                        label = "Sale",
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        selected = currentSection == BusinessSection.SALE,
                        onClick = { navigateTo(BusinessSection.SALE) }
                    )
                    BizDrawerRow(
                        label = "Purchase",
                        icon = Icons.Rounded.ShoppingCart,
                        selected = currentSection == BusinessSection.PURCHASE,
                        onClick = { navigateTo(BusinessSection.PURCHASE) }
                    )
                    BizDrawerRow(
                        label = "Expense",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        selected = currentSection == BusinessSection.EXPENSE,
                        onClick = { navigateTo(BusinessSection.EXPENSE) },
                        trailingIcon = Icons.Rounded.AddCircleOutline,
                        onTrailingClick = {
                            scope.launch { drawerState.close() }
                            showExpenseDialog = true
                        }
                    )
                    BizDrawerRow(
                        label = "Cash & Bank",
                        icon = Icons.Rounded.AccountBalance,
                        selected = currentSection == BusinessSection.CASH_BANK,
                        onClick = { navigateTo(BusinessSection.CASH_BANK) }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    BizDrawerRow(
                        label = if (unsyncedPurchases.isNotEmpty()) {
                            "Sync Metl Orders (${unsyncedPurchases.size})"
                        } else {
                            "Sync Metl Orders"
                        },
                        icon = Icons.Rounded.Sync,
                        selected = false,
                        subtitle = if (activeCompany.phone.isNotBlank()) activeCompany.phone else "Pull wholesale orders into Purchases",
                        onClick = {
                            scope.launch { drawerState.close() }
                            syncMetlOrders()
                        }
                    )
                    BizDrawerRow(
                        label = "Settings",
                        icon = Icons.Rounded.Settings,
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showCompanySettingsDialog = true
                        }
                    )
                    BizDrawerRow(
                        label = "Backup/Restore",
                        icon = Icons.Rounded.History,
                        selected = false,
                        subtitle = "Export or restore JSON ledger",
                        onClick = {
                            scope.launch { drawerState.close() }
                            showBackupRestoreDialog = true
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    BizDrawerRow(
                        label = "Back to Metl B2B",
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onBackClick()
                        }
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    ) {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .testTag("my_business_screen"),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Surface(
                    color = BizHeaderBlue,
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .height(60.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("biz_open_drawer_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open business menu",
                                tint = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentSection.label,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeCompany.name,
                                color = Color.White.copy(alpha = 0.84f),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (unsyncedPurchases.isNotEmpty()) {
                            IconButton(
                                onClick = ::syncMetlOrders,
                                modifier = Modifier.testTag("biz_topbar_sync_btn")
                            ) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = BizFabCrimson, contentColor = Color.White) {
                                            Text("${unsyncedPurchases.size}")
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = "Import Metl B2B orders",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("biz_back_to_b2b_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Metl B2B",
                                tint = Color.White
                            )
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    val activeTint = if (isDark) Color(0xFF93C5FD) else BizHeaderBlue
                    listOf(
                        Triple(BusinessSection.DASHBOARD, "Dashboard", Icons.Rounded.Dashboard),
                        Triple(BusinessSection.PARTIES, "Parties", Icons.Rounded.Group),
                        Triple(BusinessSection.SALE, "Sale", Icons.AutoMirrored.Rounded.ReceiptLong),
                        Triple(BusinessSection.ITEMS, "Items", Icons.Rounded.Inventory2)
                    ).forEach { (section, label, icon) ->
                        val selected = currentSection == section
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentSectionName = section.name },
                            icon = { Icon(imageVector = icon, contentDescription = label) },
                            label = { Text(label, maxLines = 1, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = activeTint,
                                selectedTextColor = activeTint,
                                indicatorColor = BizHeaderBlue.copy(alpha = if (isDark) 0.25f else 0.12f)
                            ),
                            modifier = Modifier.testTag("biz_bottom_tab_${section.name.lowercase()}")
                        )
                    }
                }
            },
            floatingActionButton = {
                val (fabLabel, fabColor, fabAction) = when (currentSection) {
                    BusinessSection.PURCHASE -> Triple("Add Bill", BizHeaderBlue, { showPurchaseDialog = true })
                    BusinessSection.EXPENSE -> Triple("Add Expense", BizAccentAmber, { showExpenseDialog = true })
                    BusinessSection.ITEMS -> Triple("Add Item", BizHeaderBlue, { showAddItemDialog = true })
                    else -> Triple("Add Sale", BizFabCrimson, {
                        salePreselectedParty = null
                        showSaleDialog = true
                    })
                }
                ExtendedFloatingActionButton(
                    onClick = fabAction,
                    containerColor = fabColor,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    icon = { Icon(Icons.Rounded.Add, contentDescription = fabLabel) },
                    text = { Text(fabLabel, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("biz_primary_fab")
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentSection) {
                    BusinessSection.DASHBOARD -> MyBusinessDashboardTab(
                        company = activeCompany,
                        metrics = metrics,
                        txns = companyTxns,
                        unsyncedMetlOrderCount = unsyncedPurchases.size,
                        onAddSale = {
                            salePreselectedParty = null
                            showSaleDialog = true
                        },
                        onAddPurchase = { showPurchaseDialog = true },
                        onAddExpense = { showExpenseDialog = true },
                        onCashIn = { showCashInDialog = true },
                        onCashOut = { showCashOutDialog = true },
                        onAddParty = { showAddPartyDialog = true },
                        onSyncMetlOrders = ::syncMetlOrders,
                        onNavigateSection = { currentSectionName = it.name },
                        onTxnClick = { selectedTxnForDetail = it }
                    )

                    BusinessSection.PARTIES -> MyBusinessPartiesTab(
                        company = activeCompany,
                        parties = companyParties,
                        txns = companyTxns,
                        metrics = metrics,
                        onAddPartyClick = { showAddPartyDialog = true },
                        onRecordPayment = { party, isPaymentIn ->
                            paymentDialogState = party to isPaymentIn
                        },
                        onAddSaleForParty = { party ->
                            salePreselectedParty = party
                            showSaleDialog = true
                        },
                        onTxnClick = { selectedTxnForDetail = it }
                    )

                    BusinessSection.ITEMS -> MyBusinessItemsTab(
                        items = companyItems,
                        metrics = metrics,
                        onAddItemClick = { showAddItemDialog = true },
                        onAdjustStock = { itemId, delta ->
                            val nextItems = ledgerState.items.map { item ->
                                if (item.id == itemId) {
                                    item.copy(stockQty = (item.stockQty + delta).coerceAtLeast(0.0))
                                } else item
                            }
                            updateState(ledgerState.copy(items = nextItems))
                        },
                        onDeleteItem = { itemId ->
                            updateState(ledgerState.copy(items = ledgerState.items.filterNot { it.id == itemId }))
                            showToast("Item deleted")
                        }
                    )

                    BusinessSection.SALE -> MyBusinessSaleOrPurchaseTab(
                        isSale = true,
                        company = activeCompany,
                        txns = companyTxns,
                        totalAmount = metrics.totalSales,
                        totalDue = metrics.creditSalesDue,
                        unsyncedMetlOrderCount = 0,
                        onAddClick = {
                            salePreselectedParty = null
                            showSaleDialog = true
                        },
                        onSyncMetlOrders = {},
                        onTxnClick = { selectedTxnForDetail = it },
                        onSettleDue = ::settleDue
                    )

                    BusinessSection.PURCHASE -> MyBusinessSaleOrPurchaseTab(
                        isSale = false,
                        company = activeCompany,
                        txns = companyTxns,
                        totalAmount = metrics.totalPurchases,
                        totalDue = metrics.purchaseDue,
                        unsyncedMetlOrderCount = unsyncedPurchases.size,
                        onAddClick = { showPurchaseDialog = true },
                        onSyncMetlOrders = ::syncMetlOrders,
                        onTxnClick = { selectedTxnForDetail = it },
                        onSettleDue = ::settleDue
                    )

                    BusinessSection.EXPENSE -> MyBusinessExpenseTab(
                        txns = companyTxns,
                        totalExpenses = metrics.totalExpenses,
                        onAddExpense = { showExpenseDialog = true },
                        onDeleteTxn = { txnId ->
                            updateState(ledgerState.copy(txns = ledgerState.txns.filterNot { it.id == txnId }))
                            showToast("Expense removed")
                        }
                    )

                    BusinessSection.CASH_BANK -> MyBusinessCashBankTab(
                        metrics = metrics,
                        txns = companyTxns,
                        onCashIn = { showCashInDialog = true },
                        onCashOut = { showCashOutDialog = true },
                        onTxnClick = { selectedTxnForDetail = it }
                    )

                    BusinessSection.REPORTS -> MyBusinessReportsTab(
                        company = activeCompany,
                        parties = companyParties,
                        items = companyItems,
                        txns = companyTxns,
                        metrics = metrics
                    )
                }
            }
        }
    }

    // Dialogs
    if (showSaleDialog) {
        InvoiceEntryDialog(
            isSale = true,
            company = activeCompany,
            parties = companyParties,
            inventoryItems = companyItems,
            existingTxns = companyTxns,
            preselectedParty = salePreselectedParty,
            onDismiss = {
                showSaleDialog = false
                salePreselectedParty = null
            },
            onSave = { txn ->
                saveInvoiceWithStockUpdate(txn)
                showSaleDialog = false
                salePreselectedParty = null
            }
        )
    }

    if (showPurchaseDialog) {
        InvoiceEntryDialog(
            isSale = false,
            company = activeCompany,
            parties = companyParties,
            inventoryItems = companyItems,
            existingTxns = companyTxns,
            preselectedParty = null,
            onDismiss = { showPurchaseDialog = false },
            onSave = { txn ->
                saveInvoiceWithStockUpdate(txn)
                showPurchaseDialog = false
            }
        )
    }

    if (showAddPartyDialog) {
        AddPartyDialog(
            companyId = activeCompany.id,
            onDismiss = { showAddPartyDialog = false },
            onSave = { party ->
                updateState(ledgerState.copy(parties = ledgerState.parties + party))
                showAddPartyDialog = false
                showToast("Added ${party.name}")
            }
        )
    }

    if (showAddItemDialog) {
        AddItemDialog(
            companyId = activeCompany.id,
            onDismiss = { showAddItemDialog = false },
            onSave = { item ->
                updateState(ledgerState.copy(items = ledgerState.items + item))
                showAddItemDialog = false
                showToast("Added ${item.name}")
            }
        )
    }

    if (showExpenseDialog) {
        QuickMoneyEntryDialog(
            title = "Add Expense",
            accent = BizAccentAmber,
            categories = BusinessExpenseCategories,
            onDismiss = { showExpenseDialog = false },
            onSave = { amt, mode, category, notes ->
                val txn = BusinessTxn(
                    companyId = activeCompany.id,
                    type = BusinessTxnType.EXPENSE.name,
                    category = category,
                    totalAmount = amt,
                    paidAmount = amt,
                    paymentMode = mode.name,
                    notes = notes
                )
                updateState(ledgerState.copy(txns = ledgerState.txns + txn))
                showExpenseDialog = false
                showToast("Expense saved")
            }
        )
    }

    if (showCashInDialog) {
        QuickMoneyEntryDialog(
            title = "Cash / Bank In",
            accent = BizAccentGreen,
            onDismiss = { showCashInDialog = false },
            onSave = { amt, mode, _, notes ->
                val txn = BusinessTxn(
                    companyId = activeCompany.id,
                    type = BusinessTxnType.CASH_IN.name,
                    partyName = notes.ifBlank { "Cash In (${mode.label})" },
                    totalAmount = amt,
                    paidAmount = amt,
                    paymentMode = mode.name,
                    notes = notes
                )
                updateState(ledgerState.copy(txns = ledgerState.txns + txn))
                showCashInDialog = false
                showToast("Cash In recorded")
            }
        )
    }

    if (showCashOutDialog) {
        QuickMoneyEntryDialog(
            title = "Cash / Bank Out",
            accent = BizAccentRed,
            onDismiss = { showCashOutDialog = false },
            onSave = { amt, mode, _, notes ->
                val txn = BusinessTxn(
                    companyId = activeCompany.id,
                    type = BusinessTxnType.CASH_OUT.name,
                    partyName = notes.ifBlank { "Cash Out (${mode.label})" },
                    totalAmount = amt,
                    paidAmount = amt,
                    paymentMode = mode.name,
                    notes = notes
                )
                updateState(ledgerState.copy(txns = ledgerState.txns + txn))
                showCashOutDialog = false
                showToast("Cash Out recorded")
            }
        )
    }

    paymentDialogState?.let { (party, isPaymentIn) ->
        QuickMoneyEntryDialog(
            title = if (isPaymentIn) "You Got ₹ from ${party.name}" else "You Paid ₹ to ${party.name}",
            accent = if (isPaymentIn) BizAccentGreen else BizAccentRed,
            onDismiss = { paymentDialogState = null },
            onSave = { amt, mode, _, notes ->
                val txn = BusinessTxn(
                    companyId = activeCompany.id,
                    type = if (isPaymentIn) BusinessTxnType.PAYMENT_IN.name else BusinessTxnType.PAYMENT_OUT.name,
                    partyId = party.id,
                    partyName = party.name,
                    totalAmount = amt,
                    paidAmount = amt,
                    paymentMode = mode.name,
                    notes = notes
                )
                updateState(ledgerState.copy(txns = ledgerState.txns + txn))
                paymentDialogState = null
                showToast(if (isPaymentIn) "Payment received" else "Payment paid")
            }
        )
    }

    selectedTxnForDetail?.let { txn ->
        InvoiceDetailDialog(
            company = activeCompany,
            txn = txn,
            onDismiss = { selectedTxnForDetail = null },
            onDelete = {
                updateState(ledgerState.copy(txns = ledgerState.txns.filterNot { it.id == txn.id }))
                selectedTxnForDetail = null
                showToast("Entry deleted")
            }
        )
    }

    if (showCompanySettingsDialog) {
        CompanySettingsDialog(
            companies = ledgerState.companies,
            activeCompany = activeCompany,
            onSwitchCompany = { newId ->
                updateState(ledgerState.copy(activeCompanyId = newId))
                showToast("Switched company")
            },
            onSaveCompany = { updated ->
                val nextCompanies = ledgerState.companies.map { if (it.id == updated.id) updated else it }
                updateState(ledgerState.copy(companies = nextCompanies))
                showCompanySettingsDialog = false
                showToast("Company settings saved")
            },
            onAddCompany = { newCompany ->
                updateState(
                    ledgerState.copy(
                        companies = ledgerState.companies + newCompany,
                        activeCompanyId = newCompany.id
                    )
                )
                showToast("Created ${newCompany.name}")
            },
            onDismiss = { showCompanySettingsDialog = false }
        )
    }

    if (showBackupRestoreDialog) {
        BackupRestoreDialog(
            exportJson = remember(ledgerState) { store.exportJson(ledgerState) },
            onRestore = { json ->
                val restored = store.importJson(json)
                if (restored != null) {
                    ledgerState = restored
                    showToast("Ledger restored")
                    true
                } else {
                    false
                }
            },
            onDismiss = { showBackupRestoreDialog = false }
        )
    }
}

@Composable
private fun BizDrawerRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    subtitle: String? = null,
    trailingIcon: ImageVector? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val activeColor = if (isDark) Color(0xFF93C5FD) else BizHeaderBlue
    val bgColor = if (selected) BizHeaderBlue.copy(alpha = if (isDark) 0.22f else 0.10f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 14.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailingIcon != null && onTrailingClick != null) {
            IconButton(onClick = onTrailingClick) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = "Quick add $label",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
