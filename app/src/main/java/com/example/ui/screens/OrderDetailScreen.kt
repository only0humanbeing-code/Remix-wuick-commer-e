package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.AssignmentReturn
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CartItem
import com.example.model.OrderLineItem
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.ui.components.CancelOrderConfirmDialog
import com.example.ui.components.OrderCategorySequenceHeader
import com.example.ui.components.OrderStatusPill
import com.example.ui.components.OrderTrackingCard
import com.example.ui.components.ProductVisual
import com.example.ui.components.RateOrderBottomSheet
import com.example.ui.components.ReturnExchangeBottomSheet
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickGreenOnContainer
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickRed
import com.example.ui.theme.QuickRedContainer
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import com.example.ui.theme.QuickSurfaceVariant
import com.example.util.DarkStoreCategorySequencer
import com.example.util.FormatUtils

@Composable
fun OrderDetailScreen(
    order: OrderRecord,
    products: List<Product>,
    cartItems: List<CartItem>,
    onBackClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onAddItemAgain: (OrderLineItem) -> Unit,
    onReorderAll: (OrderRecord) -> Unit,
    onRateOrder: (orderId: String, rating: Int, feedback: String) -> Unit,
    onReturnExchange: (orderId: String, itemKeys: Set<String>, reason: String, isExchange: Boolean) -> Unit,
    onCancelOrder: (orderId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val productsById = remember(products) { products.associateBy { it.id } }
    val cartQtyByKey = remember(cartItems) {
        cartItems.associate { "${it.productId}::${it.variantId}" to it.quantity }
    }

    var showRateSheet by remember { mutableStateOf(false) }
    var showReturnSheet by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    val isOngoing = order.status == OrderStatus.PLACED ||
        order.status == OrderStatus.PACKING ||
        order.status == OrderStatus.OUT_FOR_DELIVERY
    val canCancel = order.status == OrderStatus.PLACED || order.status == OrderStatus.PACKING
    val canReturn = order.status == OrderStatus.DELIVERED

    val ongoingOrDeliveredItems = remember(order) {
        order.items.filter { it.itemStatus != "CANCELLED" && it.itemStatus != "RETURNED" }
    }
    val cancelledItems = remember(order) {
        order.items.filter { it.itemStatus == "CANCELLED" || order.status == OrderStatus.CANCELLED }
    }
    val returnedItems = remember(order) {
        order.items.filter { it.itemStatus == "RETURNED" || order.status == OrderStatus.RETURNED }
    }

    val itemTabs = remember(order.status, ongoingOrDeliveredItems.size, cancelledItems.size, returnedItems.size) {
        when (order.status) {
            OrderStatus.PLACED, OrderStatus.PACKING, OrderStatus.OUT_FOR_DELIVERY -> listOf(
                "Ongoing Items (${ongoingOrDeliveredItems.size})" to ongoingOrDeliveredItems,
                "Item Cancelled (${cancelledItems.size})" to cancelledItems
            )
            OrderStatus.CANCELLED -> listOf(
                "Item Cancelled (${cancelledItems.size})" to cancelledItems
            )
            OrderStatus.DELIVERED, OrderStatus.RETURNED -> listOf(
                "Item Delivered (${ongoingOrDeliveredItems.size})" to ongoingOrDeliveredItems,
                "Item Cancelled (${cancelledItems.size})" to cancelledItems,
                "Item Returned (${returnedItems.size})" to returnedItems
            )
        }
    }

    var selectedTabIndex by remember(order.id, order.status) {
        mutableIntStateOf(
            if (order.status == OrderStatus.RETURNED && itemTabs.size >= 3) 2 else 0
        )
    }
    val safeTabIndex = selectedTabIndex.coerceIn(0, (itemTabs.size - 1).coerceAtLeast(0))
    val activeItems = itemTabs.getOrNull(safeTabIndex)?.second.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(QuickSurfaceVariant)
    ) {
        // Top Header Bar
        Surface(
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("order_detail_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to orders",
                        tint = QuickSlate
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Order ID: ${order.id}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuickSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Ordered on ${FormatUtils.formatDateTime(order.createdAtMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OrderStatusPill(
                    status = order.status,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Live Real-Time Order Tracking Card
            item(key = "progress_card") {
                OrderTrackingCard(order = order)
            }

            // 2. Order Summary + Payment Summary (side-by-side on wide screens, clean 2-card grid on compact)
            item(key = "summary_cards") {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth >= 560.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OrderSummaryInfoCard(order = order, modifier = Modifier.weight(1f))
                            PaymentSummaryInfoCard(order = order, modifier = Modifier.weight(1f))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OrderSummaryInfoCard(order = order, modifier = Modifier.fillMaxWidth())
                            PaymentSummaryInfoCard(order = order, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            // 3. Delivery Address & Rating/Return Notes
            item(key = "address_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, QuickOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(QuickGreenContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = QuickGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Delivery Address & Slot",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = QuickSlate
                                )
                                Text(
                                    text = order.deliverySlotLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = QuickGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(
                            text = order.addressSnapshot,
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickSlateSecondary
                        )

                        if (order.returnReason.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = QuickRedContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = order.returnReason,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = QuickRed,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }

                        if (order.rating != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = QuickGreenContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = QuickAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = buildString {
                                            append("Your rating: ${order.rating}/5")
                                            if (order.ratingFeedback.isNotBlank()) {
                                                append(" • ${order.ratingFeedback}")
                                            }
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = QuickGreenOnContainer,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Item Status Tabs (Ongoing / Delivered / Cancelled / Returned)
            item(key = "item_tabs") {
                Surface(
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, QuickOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        itemTabs.forEachIndexed { idx, (title, _) ->
                            val selected = idx == safeTabIndex
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selected) QuickGreenContainer.copy(alpha = 0.65f) else Color.White)
                                    .clickable { selectedTabIndex = idx }
                                    .padding(top = 12.dp)
                                    .testTag("order_detail_tab_$idx")
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (selected) QuickGreenDark else QuickMuted,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.5.dp)
                                        .background(if (selected) QuickGreen else Color.Transparent)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Line Item List with per-item "Add Again +"
            if (activeItems.isEmpty()) {
                item(key = "empty_tab_items") {
                    Surface(
                        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, QuickOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No items in this section",
                                style = MaterialTheme.typography.bodyMedium,
                                color = QuickMuted
                            )
                        }
                    }
                }
            } else {
                val sequencedOrderGroups = DarkStoreCategorySequencer.groupOrderItems(activeItems, productsById)
                sequencedOrderGroups.forEach { group ->
                    item(key = "order_cat_hdr_${group.aisle.canonicalCategory}") {
                        OrderCategorySequenceHeader(group = group)
                    }
                    items(
                        items = group.items,
                        key = { "${it.productId}_${it.variantId}_${it.itemStatus}" }
                    ) { line ->
                        val liveProduct = productsById[line.productId]
                        val inCartQty = cartQtyByKey["${line.productId}::${line.variantId}"] ?: 0
                        OrderDetailLineItemCard(
                            line = line,
                            liveProduct = liveProduct,
                            inCartQty = inCartQty,
                            onOpenProduct = {
                                if (liveProduct != null) onProductClick(liveProduct.id)
                            },
                            onAddAgain = { onAddItemAgain(line) }
                        )
                    }
                }
            }
        }

        // Bottom Sticky Action Bar
        Surface(
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (canCancel) {
                    OutlinedButton(
                        onClick = { showCancelDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, QuickRed),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("order_detail_cancel_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = QuickRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("Cancel Order", color = QuickRed, fontWeight = FontWeight.Bold)
                    }
                } else if (canReturn) {
                    OutlinedButton(
                        onClick = { showReturnSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, QuickOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("order_detail_return_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.AssignmentReturn,
                            contentDescription = null,
                            tint = QuickSlate,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("Return", color = QuickSlate, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showRateSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, QuickGreen),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("order_detail_rate_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (order.rating != null) QuickAmber else QuickGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (order.rating != null) "${order.rating} ★" else "Rate",
                            color = QuickGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = { onReorderAll(order) },
                    colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(if (isOngoing && !canCancel) 1f else 1.25f)
                        .height(48.dp)
                        .testTag("order_detail_reorder_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Reorder All", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showRateSheet) {
        RateOrderBottomSheet(
            order = order,
            onSubmit = { stars, feedback ->
                onRateOrder(order.id, stars, feedback)
                showRateSheet = false
            },
            onDismiss = { showRateSheet = false }
        )
    }

    if (showReturnSheet) {
        ReturnExchangeBottomSheet(
            order = order,
            productsById = productsById,
            onSubmit = { itemKeys, reason, isExchange ->
                onReturnExchange(order.id, itemKeys, reason, isExchange)
                showReturnSheet = false
            },
            onDismiss = { showReturnSheet = false }
        )
    }

    if (showCancelDialog) {
        CancelOrderConfirmDialog(
            order = order,
            onConfirm = {
                onCancelOrder(order.id)
                showCancelDialog = false
            },
            onDismiss = { showCancelDialog = false }
        )
    }
}

@Composable
private fun OrderSummaryInfoCard(
    order: OrderRecord,
    modifier: Modifier = Modifier
) {
    val totalUnits = order.items.sumOf { it.quantity }
    val dateLabel = when {
        order.status == OrderStatus.DELIVERED && order.deliveredAtMillis != null -> "Delivered Date"
        order.status == OrderStatus.RETURNED -> "Returned Order"
        else -> "Expected Delivery"
    }
    val dateValue = when {
        order.status == OrderStatus.DELIVERED && order.deliveredAtMillis != null ->
            FormatUtils.formatShortDate(order.deliveredAtMillis)
        order.expectedDeliveryMillis > 0L ->
            FormatUtils.formatShortDate(order.expectedDeliveryMillis)
        else -> FormatUtils.formatShortDate(order.createdAtMillis)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, QuickOutline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(QuickGreenContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = QuickGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Order Summary",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = QuickSlate
                )
            }
            HorizontalDivider(color = QuickOutline.copy(alpha = 0.6f))
            SummaryKeyValueRow("Total Articles", "${order.items.size} SKU ($totalUnits qty)")
            SummaryKeyValueRow(dateLabel, dateValue)
            SummaryKeyValueRow("Order ID", order.id)
            SummaryKeyValueRow("Order Date", FormatUtils.formatShortDate(order.createdAtMillis))
            SummaryKeyValueRow("Payment Mode", order.paymentMethodLabel)
        }
    }
}

@Composable
private fun PaymentSummaryInfoCard(
    order: OrderRecord,
    modifier: Modifier = Modifier
) {
    val mrpSubtotal = order.items.sumOf { it.mrp * it.quantity }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, QuickOutline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(QuickGreenContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CreditCard,
                        contentDescription = null,
                        tint = QuickGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Payment Summary",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = QuickSlate
                )
            }
            HorizontalDivider(color = QuickOutline.copy(alpha = 0.6f))
            SummaryKeyValueRow("MRP Subtotal", FormatUtils.inrExact(mrpSubtotal))
            if (order.totalSavings > 0.0) {
                SummaryKeyValueRow(
                    label = "Product Savings",
                    value = "-${FormatUtils.inrExact(order.totalSavings)}",
                    valueColor = QuickGreen
                )
            }
            SummaryKeyValueRow(
                label = "Order Amount",
                value = FormatUtils.inrExact(order.itemTotal),
                valueColor = QuickSlate
            )
            SummaryKeyValueRow(
                label = "Delivery & Handling",
                value = if (order.deliveryFee <= 0.0) "FREE" else FormatUtils.inrExact(order.deliveryFee),
                valueColor = if (order.deliveryFee <= 0.0) QuickGreen else QuickSlate
            )
            HorizontalDivider(color = QuickOutline.copy(alpha = 0.6f))
            SummaryKeyValueRow(
                label = "Total Payable",
                value = FormatUtils.inrExact(order.grandTotal),
                valueColor = QuickGreenDark,
                bold = true
            )
            Text(
                text = "Ref: ${order.paymentRef}",
                style = MaterialTheme.typography.labelSmall,
                color = QuickMuted
            )
        }
    }
}

@Composable
private fun SummaryKeyValueRow(
    label: String,
    value: String,
    valueColor: Color = QuickSlate,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = if (bold) QuickSlate else QuickMuted,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = valueColor,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun OrderDetailLineItemCard(
    line: OrderLineItem,
    liveProduct: Product?,
    inCartQty: Int,
    onOpenProduct: () -> Unit,
    onAddAgain: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, QuickOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = liveProduct != null, onClick = onOpenProduct)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = QuickSurfaceVariant,
                border = BorderStroke(1.dp, QuickOutline),
                modifier = Modifier.size(64.dp)
            ) {
                ProductVisual(
                    imageKey = liveProduct?.imageKey ?: line.imageKey,
                    colorHex = liveProduct?.colorHex ?: line.colorHex,
                    imageUrl = liveProduct?.imageUrl.orEmpty(),
                    iconSize = 28.dp,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = line.productName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = QuickSlate,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Qty: ${line.quantity} Count • ${line.variantLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = QuickMuted
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Price: ${FormatUtils.inrExact(line.unitPrice * line.quantity)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuickSlate
                    )
                    if (line.mrp > line.unitPrice) {
                        Text(
                            text = FormatUtils.inrExact(line.mrp * line.quantity),
                            style = MaterialTheme.typography.labelSmall,
                            color = QuickMuted,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
            }

            Surface(
                onClick = onAddAgain,
                shape = RoundedCornerShape(10.dp),
                color = if (inCartQty > 0) QuickGreen else QuickGreenContainer,
                border = BorderStroke(1.dp, QuickGreen),
                modifier = Modifier.testTag("add_again_${line.productId}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = if (inCartQty > 0) "In Cart ($inCartQty)" else "Add Again",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (inCartQty > 0) Color.White else QuickGreenDark
                    )
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add ${line.productName} again",
                        tint = if (inCartQty > 0) Color.White else QuickGreenDark,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
