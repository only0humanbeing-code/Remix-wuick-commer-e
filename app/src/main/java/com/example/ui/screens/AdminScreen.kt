package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ShopCategoryTaxonomy
import com.example.model.Brand
import com.example.model.Category
import com.example.model.DeliverySlot
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.model.ProductVariant
import com.example.model.StoreConfig
import com.example.model.SupportDepartment
import com.example.model.SupportStaffMember
import com.example.model.SupportTicket
import com.example.model.SupportTicketStatus
import com.example.ui.components.BrandVisualIcon
import com.example.ui.components.ProductVisual
import com.example.ui.components.resolveSubBrandLogoUrl
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickRed
import com.example.util.DarkStoreCategorySequencer
import com.example.util.FormatUtils
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

private fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
private fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0

private fun formatDecimal(value: Double): String =
    if (value == value.toLong().toDouble()) value.toLong().toString()
    else String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')

private fun sanitizeDecimalInput(input: String): String {
    var seenDot = false
    val sb = StringBuilder()
    for (ch in input) {
        if (ch.isDigit()) sb.append(ch)
        else if (ch == '.' && !seenDot) {
            seenDot = true
            sb.append(ch)
        }
    }
    return sb.toString()
}

@Composable
fun AdminScreen(
    products: List<Product>,
    categories: List<Category>,
    brands: List<Brand>,
    orders: List<OrderRecord>,
    deliverySlots: List<DeliverySlot>,
    storeConfig: StoreConfig,
    onExitAdmin: () -> Unit,
    onSaveProduct: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveCategory: (Category) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveBrand: (Brand) -> Unit,
    onDeleteBrand: (String) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onSaveStoreConfig: (StoreConfig) -> Unit,
    onSaveDeliverySlot: (DeliverySlot) -> Unit,
    onDeleteDeliverySlot: (String) -> Unit,
    modifier: Modifier = Modifier,
    supportTickets: List<SupportTicket> = emptyList(),
    supportStaffRoster: List<SupportStaffMember> = emptyList(),
    onToggleStaffOnline: (String) -> Unit = {},
    onAddStaffMember: (name: String, department: SupportDepartment, roleLabel: String) -> Unit = { _, _, _ -> },
    onAssignSupportStaff: (ticketId: String, staff: SupportStaffMember) -> Unit = { _, _ -> },
    onSendStaffReply: (ticketId: String, staffName: String, text: String) -> Unit = { _, _, _ -> },
    onResolveSupportTicket: (ticketId: String, resolverName: String) -> Unit = { _, _ -> }
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val openSupportCount = remember(supportTickets) {
        supportTickets.count { it.status != SupportTicketStatus.RESOLVED }
    }
    val tabs = listOf(
        "Products (${products.size})",
        "Categories (${categories.size})",
        "Brands (${brands.size})",
        "Orders (${orders.size})",
        "Delivery & Slots",
        "Support ($openSupportCount)"
    )

    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showCreateProduct by remember { mutableStateOf(false) }

    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var showCreateCategory by remember { mutableStateOf(false) }

    var editingBrand by remember { mutableStateOf<Brand?>(null) }
    var showCreateBrand by remember { mutableStateOf(false) }

    var showCreateSlot by remember { mutableStateOf(false) }

    var pendingDeleteProduct by remember { mutableStateOf<Product?>(null) }
    var pendingDeleteCategory by remember { mutableStateOf<Category?>(null) }
    var pendingDeleteBrand by remember { mutableStateOf<Brand?>(null) }
    var pendingDeleteSlot by remember { mutableStateOf<DeliverySlot?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(color = QuickGreenDark, contentColor = Color.White) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Metl quick Admin (/admin)",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Catalog, Margins, Inventory, Orders & Delivery Control",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        OutlinedButton(
                            onClick = onExitAdmin,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.testTag("admin_exit_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Storefront")
                        }
                    }

                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = QuickGreenDark,
                        contentColor = Color.White,
                        edgePadding = 12.dp
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = { Text(title, color = Color.White) }
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            when (selectedTab) {
                0 -> FloatingActionButton(
                    onClick = { showCreateProduct = true },
                    containerColor = QuickGreen,
                    contentColor = Color.White,
                    modifier = Modifier.navigationBarsPadding().testTag("admin_add_product_fab")
                ) { Icon(Icons.Rounded.Add, contentDescription = "Add Product") }
                1 -> FloatingActionButton(
                    onClick = { showCreateCategory = true },
                    containerColor = QuickGreen,
                    contentColor = Color.White,
                    modifier = Modifier.navigationBarsPadding()
                ) { Icon(Icons.Rounded.Add, contentDescription = "Add Category") }
                2 -> FloatingActionButton(
                    onClick = { showCreateBrand = true },
                    containerColor = QuickGreen,
                    contentColor = Color.White,
                    modifier = Modifier.navigationBarsPadding()
                ) { Icon(Icons.Rounded.Add, contentDescription = "Add Brand") }
                4 -> FloatingActionButton(
                    onClick = { showCreateSlot = true },
                    containerColor = QuickGreen,
                    contentColor = Color.White,
                    modifier = Modifier.navigationBarsPadding()
                ) { Icon(Icons.Rounded.Add, contentDescription = "Add Delivery Slot") }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> AdminProductsTab(
                products = products,
                categories = categories,
                brands = brands,
                onEdit = { editingProduct = it },
                onRequestDelete = { pendingDeleteProduct = it },
                modifier = Modifier.padding(innerPadding)
            )
            1 -> AdminCategoriesTab(
                categories = categories,
                products = products,
                onEdit = { editingCategory = it },
                onRequestDelete = { pendingDeleteCategory = it },
                modifier = Modifier.padding(innerPadding)
            )
            2 -> AdminBrandsTab(
                brands = brands,
                products = products,
                onEdit = { editingBrand = it },
                onRequestDelete = { pendingDeleteBrand = it },
                modifier = Modifier.padding(innerPadding)
            )
            3 -> AdminOrdersTab(
                orders = orders,
                products = products,
                onUpdateStatus = onUpdateOrderStatus,
                modifier = Modifier.padding(innerPadding)
            )
            4 -> AdminDeliveryTab(
                storeConfig = storeConfig,
                slots = deliverySlots,
                onSaveStoreConfig = onSaveStoreConfig,
                onToggleSlot = { slot -> onSaveDeliverySlot(slot.copy(isEnabled = !slot.isEnabled)) },
                onRequestDeleteSlot = { pendingDeleteSlot = it },
                modifier = Modifier.padding(innerPadding)
            )
            5 -> AdminSupportChatsTab(
                tickets = supportTickets,
                staffRoster = supportStaffRoster,
                onToggleStaffOnline = onToggleStaffOnline,
                onAddStaffMember = onAddStaffMember,
                onAssignStaff = onAssignSupportStaff,
                onSendStaffReply = onSendStaffReply,
                onResolveTicket = onResolveSupportTicket,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (showCreateProduct || editingProduct != null) {
        AdminProductDialog(
            initial = editingProduct,
            categories = categories,
            brands = brands,
            onDismiss = {
                showCreateProduct = false
                editingProduct = null
            },
            onSave = { prod ->
                onSaveProduct(prod)
                showCreateProduct = false
                editingProduct = null
            }
        )
    }

    if (showCreateCategory || editingCategory != null) {
        AdminCategoryDialog(
            initial = editingCategory,
            onDismiss = {
                showCreateCategory = false
                editingCategory = null
            },
            onSave = { cat ->
                onSaveCategory(cat)
                showCreateCategory = false
                editingCategory = null
            }
        )
    }

    if (showCreateBrand || editingBrand != null) {
        AdminBrandDialog(
            initial = editingBrand,
            onDismiss = {
                showCreateBrand = false
                editingBrand = null
            },
            onSave = { brand ->
                onSaveBrand(brand)
                showCreateBrand = false
                editingBrand = null
            }
        )
    }

    if (showCreateSlot) {
        AdminSlotDialog(
            onDismiss = { showCreateSlot = false },
            onSave = { slot ->
                onSaveDeliverySlot(slot)
                showCreateSlot = false
            }
        )
    }

    pendingDeleteProduct?.let { prod ->
        AdminConfirmDeleteDialog(
            title = "Delete Product?",
            message = "Delete '${prod.name}'? This permanently removes it from the storefront catalog and any active cart.",
            onDismiss = { pendingDeleteProduct = null },
            onConfirm = {
                onDeleteProduct(prod.id)
                pendingDeleteProduct = null
            }
        )
    }

    pendingDeleteCategory?.let { cat ->
        val affectedProducts = products.count { it.categoryId == cat.id }
        val warning = if (affectedProducts > 0) {
            "Warning: Deleting '${cat.name}' will permanently delete $affectedProducts product(s) assigned to this category."
        } else {
            "Delete empty category '${cat.name}'?"
        }
        AdminConfirmDeleteDialog(
            title = "Delete Category?",
            message = warning,
            onDismiss = { pendingDeleteCategory = null },
            onConfirm = {
                onDeleteCategory(cat.id)
                pendingDeleteCategory = null
            }
        )
    }

    pendingDeleteBrand?.let { brand ->
        val affectedProducts = products.count { it.brandId == brand.id }
        val warning = if (affectedProducts > 0) {
            "Warning: Deleting '${brand.name}' will permanently delete $affectedProducts product(s) under this manufacturer."
        } else {
            "Delete brand '${brand.name}'?"
        }
        AdminConfirmDeleteDialog(
            title = "Delete Brand?",
            message = warning,
            onDismiss = { pendingDeleteBrand = null },
            onConfirm = {
                onDeleteBrand(brand.id)
                pendingDeleteBrand = null
            }
        )
    }

    pendingDeleteSlot?.let { slot ->
        AdminConfirmDeleteDialog(
            title = "Delete Delivery Slot?",
            message = "Remove '${slot.label}' (${slot.timeRange}) from customer checkout options?",
            onDismiss = { pendingDeleteSlot = null },
            onConfirm = {
                onDeleteDeliverySlot(slot.id)
                pendingDeleteSlot = null
            }
        )
    }
}

@Composable
private fun AdminConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = QuickRed),
                modifier = Modifier.testTag("admin_confirm_delete_button")
            ) {
                Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AdminProductsTab(
    products: List<Product>,
    categories: List<Category>,
    brands: List<Brand>,
    onEdit: (Product) -> Unit,
    onRequestDelete: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }
    val catMap = categories.associateBy { it.id }
    val brandMap = brands.associateBy { it.id }
    val visible = products.filter {
        search.isBlank() || it.name.contains(search, ignoreCase = true) ||
            it.articleNo.contains(search, ignoreCase = true) ||
            it.hsnCode.contains(search, ignoreCase = true) ||
            it.subBrand.contains(search, ignoreCase = true) ||
            (brandMap[it.brandId]?.name?.contains(search, ignoreCase = true) == true)
    }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search name, Art #, HSN or brand...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("admin_product_search")
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(visible, key = { it.id }) { prod ->
                val v = prod.defaultVariant
                val costDisplay = if (v.purchasePriceIncTax > 0.0) {
                    "Cost ${FormatUtils.inr(v.purchasePriceIncTax)} (Excl ${FormatUtils.inr(v.purchasePriceExclTax)})"
                } else {
                    "No Cost Data"
                }
                val marginStatus = if (v.marginPercent > 0.0) {
                    "Margin ${formatDecimal(v.marginPercent)}% (+${FormatUtils.inr(v.profitPerUnit)}/u)"
                } else {
                    "Margin 0% (Set manually)"
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val prodBrand = brandMap[prod.brandId]
                        ProductVisual(
                            imageKey = prod.imageKey,
                            colorHex = prod.colorHex,
                            iconSize = 24.dp,
                            imageUrl = prod.imageUrl,
                            brandName = prod.subBrand.ifBlank { prodBrand?.name.orEmpty() },
                            brandLogoUrl = resolveSubBrandLogoUrl(prod.subBrand, prodBrand?.logoUrl.orEmpty()),
                            brandColorHex = prodBrand?.colorHex ?: 0xFF0C831FL,
                            modifier = Modifier.size(50.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                buildString {
                                    if (prod.articleNo.isNotBlank()) append("Art #${prod.articleNo} • ")
                                    if (prod.hsnCode.isNotBlank()) append("HSN ${prod.hsnCode} • ")
                                    if (prod.cessPercent > 0.0) {
                                        append("${formatDecimal(prod.gstPercent)}% GST + ${formatDecimal(prod.cessPercent)}% Cess • ")
                                    } else {
                                        append("${formatDecimal(prod.gstPercent)}% GST • ")
                                    }
                                    append(prodBrand?.name ?: "")
                                    val catName = catMap[prod.categoryId]?.name
                                    if (!catName.isNullOrBlank()) append(" • $catName")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = QuickMuted
                            )
                            Text(
                                "$costDisplay • Sell ${FormatUtils.inr(v.sellingPrice)} (MRP ${FormatUtils.inr(v.mrp)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = QuickGreenDark,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "$marginStatus • Stock ${prod.variants.sumOf { it.stock }} ${prod.uom}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (v.marginPercent > 0.0) QuickGreen else Color(0xFFB45309)
                            )
                        }
                        IconButton(
                            onClick = { onEdit(prod) },
                            modifier = Modifier.testTag("admin_edit_${prod.id}")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Product")
                        }
                        IconButton(onClick = { onRequestDelete(prod) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Product", tint = QuickRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoriesTab(
    categories: List<Category>,
    products: List<Product>,
    onEdit: (Category) -> Unit,
    onRequestDelete: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    val countByCat = remember(products) { products.groupingBy { it.categoryId }.eachCount() }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { it.id }) { cat ->
            val prodCount = countByCat[cat.id] ?: 0
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cat.name, style = MaterialTheme.typography.titleSmall)
                        Text("${cat.subtitle} • $prodCount SKU(s)", style = MaterialTheme.typography.bodySmall, color = QuickMuted)
                    }
                    IconButton(onClick = { onEdit(cat) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Category")
                    }
                    IconButton(onClick = { onRequestDelete(cat) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Category", tint = QuickRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBrandsTab(
    brands: List<Brand>,
    products: List<Product>,
    onEdit: (Brand) -> Unit,
    onRequestDelete: (Brand) -> Unit,
    modifier: Modifier = Modifier
) {
    val countByBrand = remember(products) { products.groupingBy { it.brandId }.eachCount() }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(brands, key = { it.id }) { brand ->
            val prodCount = countByBrand[brand.id] ?: 0
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrandVisualIcon(brand = brand, size = 44.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(brand.name, style = MaterialTheme.typography.titleSmall)
                        Text("${brand.tagline} • $prodCount SKU(s)", style = MaterialTheme.typography.bodySmall, color = QuickMuted)
                    }
                    IconButton(onClick = { onEdit(brand) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Brand")
                    }
                    IconButton(onClick = { onRequestDelete(brand) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Brand", tint = QuickRed)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminOrdersTab(
    orders: List<OrderRecord>,
    products: List<Product>,
    onUpdateStatus: (String, OrderStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val productsById = remember(products) { products.associateBy { it.id } }
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(orders, key = { it.id }) { order ->
            val sequencedGroups = remember(order.items, productsById) {
                DarkStoreCategorySequencer.groupOrderItems(order.items, productsById)
            }
            var showPickList by remember(order.id) {
                mutableStateOf(
                    order.status == OrderStatus.PLACED || order.status == OrderStatus.PACKING
                )
            }
            var pickedKeys by remember(order.id) { mutableStateOf(emptySet<String>()) }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${order.id} • ${FormatUtils.inr(order.grandTotal)}", style = MaterialTheme.typography.titleSmall)
                        Text(FormatUtils.formatDateTime(order.createdAtMillis), style = MaterialTheme.typography.bodySmall, color = QuickMuted)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${order.items.size} SKUs (${order.items.sumOf { it.quantity }} qty) • ${sequencedGroups.size} Aisles • ${order.deliverySlotLabel}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(order.addressSnapshot, style = MaterialTheme.typography.bodySmall, color = QuickMuted)

                    Spacer(Modifier.height(10.dp))
                    // Expandable Dark-Store Category Sequence Pick List
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = QuickGreenContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPickList = !showPickList }
                            .testTag("admin_pick_list_toggle_${order.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Dark-Store Pick List (Category Sequence)",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = QuickGreenDark
                                )
                                Text(
                                    text = "Picked ${pickedKeys.size}/${order.items.size} items • ${sequencedGroups.joinToString(" → ") { "${it.aisle.shortLabel} (${it.skuCount})" }}",
                                    fontSize = 11.sp,
                                    color = QuickMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = if (showPickList) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (showPickList) "Hide pick list" else "Show pick list",
                                tint = QuickGreenDark
                            )
                        }
                    }

                    if (showPickList) {
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            sequencedGroups.forEach { group ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 9.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${group.sequenceNumber.toString().padStart(2, '0')} • ${group.aisle.aisleCode} ${group.aisle.canonicalCategory}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${group.skuCount} SKU • ${group.totalUnits} qty",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = QuickGreenDark
                                        )
                                    }
                                }
                                group.items.forEach { line ->
                                    val pickKey = "${line.productId}_${line.variantId}"
                                    val isPicked = pickKey in pickedKeys
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                pickedKeys = if (isPicked) pickedKeys - pickKey else pickedKeys + pickKey
                                            }
                                            .padding(horizontal = 6.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPicked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                            contentDescription = if (isPicked) "Picked" else "Mark picked",
                                            tint = if (isPicked) QuickGreen else QuickMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = line.productName,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                textDecoration = if (isPicked) TextDecoration.LineThrough else TextDecoration.None,
                                                color = if (isPicked) QuickMuted else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${line.variantLabel} • Qty: ${line.quantity}",
                                                fontSize = 11.sp,
                                                color = QuickMuted
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isPicked) QuickGreen else QuickGreenContainer
                                        ) {
                                            Text(
                                                text = "×${line.quantity}",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isPicked) Color.White else QuickGreenDark,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("Update Order Status:", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OrderStatus.entries.forEach { st ->
                            FilterChip(
                                selected = order.status == st,
                                onClick = { onUpdateStatus(order.id, st) },
                                label = { Text(st.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuickGreenContainer,
                                    selectedLabelColor = QuickGreen
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDeliveryTab(
    storeConfig: StoreConfig,
    slots: List<DeliverySlot>,
    onSaveStoreConfig: (StoreConfig) -> Unit,
    onToggleSlot: (DeliverySlot) -> Unit,
    onRequestDeleteSlot: (DeliverySlot) -> Unit,
    modifier: Modifier = Modifier
) {
    var fee by remember(storeConfig) { mutableStateOf(storeConfig.baseDeliveryFee.toInt().toString()) }
    var threshold by remember(storeConfig) { mutableStateOf(storeConfig.freeDeliveryThreshold.toInt().toString()) }
    var eta by remember(storeConfig) { mutableStateOf(storeConfig.etaMinutes.toString()) }
    var promo by remember(storeConfig) { mutableStateOf(storeConfig.promoBannerText) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Delivery Charges & Storefront Banner", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = fee,
                            onValueChange = { fee = it.filter(Char::isDigit) },
                            label = { Text("Delivery Fee (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = threshold,
                            onValueChange = { threshold = it.filter(Char::isDigit) },
                            label = { Text("Free Above (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = eta,
                            onValueChange = { eta = it.filter(Char::isDigit) },
                            label = { Text("ETA (mins)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = promo,
                            onValueChange = { promo = it },
                            label = { Text("Top Promo Text") },
                            modifier = Modifier.weight(2f)
                        )
                    }
                    Button(
                        onClick = {
                            onSaveStoreConfig(
                                StoreConfig(
                                    baseDeliveryFee = fee.toDoubleOrNull() ?: 25.0,
                                    freeDeliveryThreshold = threshold.toDoubleOrNull() ?: 199.0,
                                    etaMinutes = eta.toIntOrNull() ?: 10,
                                    promoBannerText = promo.ifBlank { "Free delivery above ₹199" }
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Delivery Settings", color = Color.White)
                    }
                }
            }
        }

        item {
            Text("Delivery Slots (${slots.size})", style = MaterialTheme.typography.titleMedium)
        }

        items(slots, key = { it.id }) { slot ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(slot.label, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${slot.timeRange} • Fee: ${if (slot.fee == 0.0) "FREE" else FormatUtils.inr(slot.fee)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickMuted
                        )
                    }
                    Switch(checked = slot.isEnabled, onCheckedChange = { onToggleSlot(slot) })
                    IconButton(onClick = { onRequestDeleteSlot(slot) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Slot", tint = QuickRed)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminProductDialog(
    initial: Product?,
    categories: List<Category>,
    brands: List<Brand>,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var articleNo by remember { mutableStateOf(initial?.articleNo ?: "") }
    var hsnCode by remember { mutableStateOf(initial?.hsnCode ?: "") }
    var gstText by remember { mutableStateOf(formatDecimal(initial?.gstPercent ?: 5.0)) }
    var cessText by remember { mutableStateOf(formatDecimal(initial?.cessPercent ?: 0.0)) }
    var uom by remember { mutableStateOf(initial?.uom ?: "EA") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var selectedCatId by remember { mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id.orEmpty()) }
    var selectedBrandId by remember { mutableStateOf(initial?.brandId ?: brands.firstOrNull()?.id.orEmpty()) }
    var subBrand by remember { mutableStateOf(initial?.subBrand ?: "") }

    val defaultShopGroup = remember(initial) {
        ShopCategoryTaxonomy.findByTitle(initial?.shopCategory.orEmpty())
            ?: ShopCategoryTaxonomy.groups.first()
    }
    var selectedShopCategory by remember {
        mutableStateOf(initial?.shopCategory?.takeIf { it.isNotBlank() } ?: defaultShopGroup.title)
    }
    var selectedSubCategory by remember {
        mutableStateOf(
            initial?.subCategory?.takeIf { it.isNotBlank() }
                ?: defaultShopGroup.subcategories.firstOrNull().orEmpty()
        )
    }

    var imageKey by remember { mutableStateOf(initial?.imageKey ?: "snacks") }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl ?: "") }
    var featured by remember { mutableStateOf(initial?.isFeatured ?: false) }

    val variants = remember {
        mutableStateListOf<ProductVariant>().apply {
            if (initial != null && initial.variants.isNotEmpty()) {
                addAll(initial.variants)
            } else {
                add(
                    ProductVariant(
                        id = "v_${UUID.randomUUID().toString().take(6)}",
                        label = "1 Pack",
                        mrp = 100.0,
                        sellingPrice = 80.0,
                        marginPercent = 0.0,
                        stock = 10,
                        purchasePriceExclTax = 76.19,
                        purchasePriceIncTax = 80.0
                    )
                )
            }
        }
    }

    val currentGst = gstText.toDoubleOrNull() ?: 0.0
    val currentCess = cessText.toDoubleOrNull() ?: 0.0
    val totalTaxPercent = currentGst + currentCess
    var lastTaxPercent by remember { mutableStateOf(totalTaxPercent) }
    var taxRevision by remember { mutableIntStateOf(0) }

    // Live-recalculate Cost Inc Tax & Selling Price across all variants whenever GST % or Cess % changes
    LaunchedEffect(totalTaxPercent) {
        if (totalTaxPercent != lastTaxPercent) {
            lastTaxPercent = totalTaxPercent
            for (i in variants.indices) {
                val v = variants[i]
                if (v.purchasePriceExclTax > 0.0) {
                    val newInc = round2(v.purchasePriceExclTax * (1.0 + totalTaxPercent / 100.0))
                    val newSell = round2(newInc * (1.0 + v.marginPercent / 100.0))
                    variants[i] = v.copy(
                        purchasePriceIncTax = newInc,
                        sellingPrice = newSell
                    )
                }
            }
            taxRevision++
        }
    }

    val hasInvalidPricing = variants.any { v ->
        v.sellingPrice <= 0.0 || (v.mrp > 0.0 && v.sellingPrice > v.mrp + 0.001)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Product" else "Edit Product & Margin") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (initial != null && initial.lastInvoiceNo.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = QuickGreenContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Purchase Bill: ${initial.lastInvoiceNo} (${initial.lastInvoiceDate})",
                            style = MaterialTheme.typography.labelSmall,
                            color = QuickGreenDark,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = articleNo,
                        onValueChange = { articleNo = it.filter(Char::isDigit) },
                        label = { Text("Article No.") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = hsnCode,
                        onValueChange = { hsnCode = it.filter(Char::isDigit) },
                        label = { Text("HSN Code") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = gstText,
                        onValueChange = { gstText = sanitizeDecimalInput(it) },
                        label = { Text("GST %") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f).testTag("admin_gst_input")
                    )
                    OutlinedTextField(
                        value = cessText,
                        onValueChange = { cessText = sanitizeDecimalInput(it) },
                        label = { Text("Cess %") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f).testTag("admin_cess_input")
                    )
                    OutlinedTextField(
                        value = uom,
                        onValueChange = { uom = it.uppercase() },
                        label = { Text("UOM") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }
                OutlinedTextField(
                    value = subBrand,
                    onValueChange = { subBrand = it },
                    label = { Text("Consumer Sub-Brand (e.g. Aashirvaad, Kissan)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_subbrand_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = imageKey,
                    onValueChange = { imageKey = it },
                    label = { Text("Image Key (e.g. snacks, masala, dal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Product Image URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Catalog Category:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { c ->
                        FilterChip(
                            selected = selectedCatId == c.id,
                            onClick = { selectedCatId = c.id },
                            label = { Text(c.name) }
                        )
                    }
                }

                Text("Storefront Department (Shop by Category):", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShopCategoryTaxonomy.groups.forEach { grp ->
                        FilterChip(
                            selected = selectedShopCategory == grp.title,
                            onClick = {
                                selectedShopCategory = grp.title
                                if (selectedSubCategory !in grp.subcategories) {
                                    selectedSubCategory = grp.subcategories.firstOrNull().orEmpty()
                                }
                            },
                            label = { Text(grp.title) }
                        )
                    }
                }

                val activeShopGroup = ShopCategoryTaxonomy.findByTitle(selectedShopCategory)
                if (activeShopGroup != null && activeShopGroup.subcategories.isNotEmpty()) {
                    Text("Department Sub-Category:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        activeShopGroup.subcategories.forEach { sub ->
                            FilterChip(
                                selected = selectedSubCategory == sub,
                                onClick = { selectedSubCategory = sub },
                                label = { Text(sub) }
                            )
                        }
                    }
                }

                Text("Parent Manufacturer / Brand:", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    brands.forEach { b ->
                        FilterChip(
                            selected = selectedBrandId == b.id,
                            onClick = { selectedBrandId = b.id },
                            label = { Text(b.name) }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Featured on Home")
                    Switch(checked = featured, onCheckedChange = { featured = it })
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pricing, Margin & Variants (${variants.size})", style = MaterialTheme.typography.titleSmall)
                    TextButton(onClick = {
                        val defaultInc = 80.0
                        val defaultExcl = round2(defaultInc / (1.0 + totalTaxPercent / 100.0))
                        variants.add(
                            ProductVariant(
                                id = "v_${UUID.randomUUID().toString().take(6)}",
                                label = "1 Unit",
                                mrp = 100.0,
                                sellingPrice = defaultInc,
                                marginPercent = 0.0,
                                stock = 10,
                                purchasePriceExclTax = defaultExcl,
                                purchasePriceIncTax = defaultInc
                            )
                        )
                    }) {
                        Text("+ Variant")
                    }
                }

                variants.forEachIndexed { idx, vItem ->
                    var label by remember(vItem.id) { mutableStateOf(vItem.label) }
                    var costExcl by remember(vItem.id) { mutableStateOf(formatDecimal(vItem.purchasePriceExclTax)) }
                    var costInc by remember(vItem.id) { mutableStateOf(formatDecimal(vItem.purchasePriceIncTax)) }
                    var mrp by remember(vItem.id) { mutableStateOf(formatDecimal(vItem.mrp)) }
                    var margin by remember(vItem.id) { mutableStateOf(formatDecimal(vItem.marginPercent)) }
                    var sell by remember(vItem.id) { mutableStateOf(formatDecimal(vItem.sellingPrice)) }
                    var stock by remember(vItem.id) { mutableStateOf(vItem.stock.toString()) }

                    LaunchedEffect(taxRevision) {
                        if (taxRevision > 0) {
                            val updated = variants.getOrNull(idx) ?: return@LaunchedEffect
                            costInc = formatDecimal(updated.purchasePriceIncTax)
                            sell = formatDecimal(updated.sellingPrice)
                        }
                    }

                    fun syncVariant(
                        newExcl: Double? = costExcl.toDoubleOrNull(),
                        newInc: Double? = costInc.toDoubleOrNull(),
                        newMrp: Double? = mrp.toDoubleOrNull(),
                        newSell: Double? = sell.toDoubleOrNull(),
                        newMargin: Double? = margin.toDoubleOrNull(),
                        newStock: Int? = stock.toIntOrNull()
                    ) {
                        val current = variants[idx]
                        variants[idx] = current.copy(
                            label = label,
                            purchasePriceExclTax = newExcl ?: current.purchasePriceExclTax,
                            purchasePriceIncTax = newInc ?: current.purchasePriceIncTax,
                            mrp = newMrp ?: current.mrp,
                            sellingPrice = newSell ?: current.sellingPrice,
                            marginPercent = newMargin ?: current.marginPercent,
                            stock = newStock ?: current.stock
                        )
                    }

                    val liveVariant = variants[idx]
                    val exceedsMrp = liveVariant.mrp > 0.0 && liveVariant.sellingPrice > liveVariant.mrp + 0.001
                    val invalidPrice = liveVariant.sellingPrice <= 0.0

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = if (exceedsMrp || invalidPrice) BorderStroke(1.dp, QuickRed) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("Variant #${idx + 1}", style = MaterialTheme.typography.labelMedium)
                                if (variants.size > 1) {
                                    TextButton(onClick = { variants.removeAt(idx) }) {
                                        Text("Remove", color = QuickRed)
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = label,
                                onValueChange = { label = it; syncVariant() },
                                label = { Text("Pack Size (e.g. 400 g)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = costExcl,
                                    onValueChange = { raw ->
                                        val clean = sanitizeDecimalInput(raw)
                                        costExcl = clean
                                        val exclVal = clean.toDoubleOrNull()
                                        if (exclVal != null) {
                                            val incVal = round2(exclVal * (1.0 + totalTaxPercent / 100.0))
                                            costInc = formatDecimal(incVal)
                                            val mVal = margin.toDoubleOrNull() ?: 0.0
                                            val spVal = round2(incVal * (1.0 + mVal / 100.0))
                                            sell = formatDecimal(spVal)
                                            syncVariant(newExcl = exclVal, newInc = incVal, newSell = spVal)
                                        }
                                    },
                                    label = { Text("Cost Excl Tax ₹") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = costInc,
                                    onValueChange = { raw ->
                                        val clean = sanitizeDecimalInput(raw)
                                        costInc = clean
                                        val incVal = clean.toDoubleOrNull()
                                        if (incVal != null) {
                                            val exclVal = round2(incVal / (1.0 + totalTaxPercent / 100.0))
                                            costExcl = formatDecimal(exclVal)
                                            val mVal = margin.toDoubleOrNull() ?: 0.0
                                            val spVal = round2(incVal * (1.0 + mVal / 100.0))
                                            sell = formatDecimal(spVal)
                                            syncVariant(newExcl = exclVal, newInc = incVal, newSell = spVal)
                                        }
                                    },
                                    label = { Text("Cost Inc Tax ₹") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = mrp,
                                    onValueChange = { raw ->
                                        val clean = sanitizeDecimalInput(raw)
                                        mrp = clean
                                        syncVariant(newMrp = clean.toDoubleOrNull())
                                    },
                                    label = { Text("Live MRP ₹") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = stock,
                                    onValueChange = { raw ->
                                        val clean = raw.filter(Char::isDigit)
                                        stock = clean
                                        syncVariant(newStock = clean.toIntOrNull())
                                    },
                                    label = { Text("Stock") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = margin,
                                    onValueChange = { raw ->
                                        val clean = sanitizeDecimalInput(raw)
                                        margin = clean
                                        val mVal = clean.toDoubleOrNull()
                                        val incVal = costInc.toDoubleOrNull() ?: liveVariant.purchasePriceIncTax
                                        if (mVal != null && incVal > 0.0) {
                                            val spVal = round2(incVal * (1.0 + mVal / 100.0))
                                            sell = formatDecimal(spVal)
                                            syncVariant(newMargin = mVal, newSell = spVal)
                                        } else {
                                            syncVariant(newMargin = mVal)
                                        }
                                    },
                                    label = { Text("Margin %") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f).testTag("admin_margin_input_$idx")
                                )
                                OutlinedTextField(
                                    value = sell,
                                    onValueChange = { raw ->
                                        val clean = sanitizeDecimalInput(raw)
                                        sell = clean
                                        val spVal = clean.toDoubleOrNull()
                                        val incVal = costInc.toDoubleOrNull() ?: liveVariant.purchasePriceIncTax
                                        if (spVal != null && incVal > 0.0) {
                                            val mVal = round1(((spVal - incVal) / incVal) * 100.0)
                                            margin = formatDecimal(mVal)
                                            syncVariant(newSell = spVal, newMargin = mVal)
                                        } else {
                                            syncVariant(newSell = spVal)
                                        }
                                    },
                                    label = { Text("Selling Price ₹") },
                                    isError = exceedsMrp || invalidPrice,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f).testTag("admin_selling_input_$idx")
                                )
                            }
                            Text(
                                text = "Profit: ${FormatUtils.inr(liveVariant.profitPerUnit)}/unit • MRP Disc: ${liveVariant.discountPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = QuickGreenDark,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (exceedsMrp) {
                                Text(
                                    text = "Selling price (${FormatUtils.inr(liveVariant.sellingPrice)}) cannot exceed Live MRP (${FormatUtils.inr(liveVariant.mrp)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QuickRed,
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (invalidPrice) {
                                Text(
                                    text = "Selling price must be greater than ₹0",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QuickRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !hasInvalidPricing,
                onClick = {
                    val saved = Product(
                        id = initial?.id ?: "custom_${UUID.randomUUID().toString().take(6)}",
                        name = name.ifBlank { "New Grocery Item" },
                        description = description.ifBlank { "Wholesale bill item stocked for quick delivery." },
                        categoryId = selectedCatId,
                        brandId = selectedBrandId,
                        subBrand = subBrand.trim(),
                        shopCategory = selectedShopCategory,
                        subCategory = selectedSubCategory,
                        isVeg = initial?.isVeg ?: true,
                        imageKey = imageKey.ifBlank { "snacks" },
                        imageUrl = imageUrl.trim(),
                        colorHex = initial?.colorHex ?: 0xFFE8F7EA,
                        rating = initial?.rating ?: 4.6,
                        reviewCount = initial?.reviewCount ?: 25,
                        isFeatured = featured,
                        variants = variants.toList(),
                        reviews = initial?.reviews ?: emptyList(),
                        articleNo = articleNo.trim(),
                        hsnCode = hsnCode.trim(),
                        gstPercent = currentGst,
                        cessPercent = currentCess,
                        lastInvoiceNo = initial?.lastInvoiceNo ?: "",
                        lastInvoiceDate = initial?.lastInvoiceDate ?: "",
                        uom = uom.ifBlank { "EA" }
                    )
                    onSave(saved)
                },
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                modifier = Modifier.testTag("admin_save_product_button")
            ) { Text("Save Product", color = Color.White) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AdminCategoryDialog(
    initial: Category?,
    onDismiss: () -> Unit,
    onSave: (Category) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var subtitle by remember { mutableStateOf(initial?.subtitle ?: "") }
    var iconKey by remember { mutableStateOf(initial?.iconKey ?: "veg") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Category" else "Edit Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name") }, singleLine = true)
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, singleLine = true)
                OutlinedTextField(value = iconKey, onValueChange = { iconKey = it }, label = { Text("Icon Key (veg, fruits, dairy...)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Category(
                            id = initial?.id ?: "cat_${UUID.randomUUID().toString().take(6)}",
                            name = name.ifBlank { "New Category" },
                            subtitle = subtitle.ifBlank { "Daily essentials" },
                            iconKey = iconKey.ifBlank { "veg" },
                            colorHex = initial?.colorHex ?: 0xFFE8F7EA,
                            sortOrder = initial?.sortOrder ?: 99
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen)
            ) { Text("Save", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AdminBrandDialog(
    initial: Brand?,
    onDismiss: () -> Unit,
    onSave: (Brand) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var tagline by remember { mutableStateOf(initial?.tagline ?: "") }
    var badge by remember { mutableStateOf(initial?.badgeText ?: "Featured") }
    var logoUrl by remember { mutableStateOf(initial?.logoUrl ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Brand" else "Edit Brand") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Brand Name") }, singleLine = true)
                OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, singleLine = true)
                OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Badge Text") }, singleLine = true)
                OutlinedTextField(value = logoUrl, onValueChange = { logoUrl = it }, label = { Text("Brand Logo URL (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        Brand(
                            id = initial?.id ?: "custom_brand_${UUID.randomUUID().toString().take(6)}",
                            name = name.ifBlank { "New Brand" },
                            tagline = tagline.ifBlank { "Quality Promise" },
                            badgeText = badge.ifBlank { "Trusted" },
                            colorHex = initial?.colorHex ?: 0xFF15803D,
                            logoUrl = logoUrl.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen)
            ) { Text("Save", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AdminSlotDialog(
    onDismiss: () -> Unit,
    onSave: (DeliverySlot) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var range by remember { mutableStateOf("") }
    var fee by remember { mutableStateOf("0") }
    var express by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Delivery Slot") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Slot Title (e.g. Late Night)") }, singleLine = true)
                OutlinedTextField(value = range, onValueChange = { range = it }, label = { Text("Time Range (e.g. 9:00 PM – 11:00 PM)") }, singleLine = true)
                OutlinedTextField(
                    value = fee,
                    onValueChange = { fee = it.filter(Char::isDigit) },
                    label = { Text("Slot Fee (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Express Slot")
                    Switch(checked = express, onCheckedChange = { express = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        DeliverySlot(
                            id = "slot_${UUID.randomUUID().toString().take(6)}",
                            label = label.ifBlank { "Custom Slot" },
                            timeRange = range.ifBlank { "4:00 PM – 6:00 PM" },
                            fee = fee.toDoubleOrNull() ?: 0.0,
                            isExpress = express,
                            isEnabled = true
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen)
            ) { Text("Add Slot", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
