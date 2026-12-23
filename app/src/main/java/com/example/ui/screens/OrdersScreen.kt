package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AssignmentReturn
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.ui.components.OrderFilterOptions
import com.example.ui.components.OrderFilterSortSheet
import com.example.ui.components.OrderHistoryComponent
import com.example.ui.components.OrderPaymentFilter
import com.example.ui.components.OrderSortMode
import com.example.ui.components.OrderStatusPill
import com.example.ui.components.OrderTrackingMiniProgressBar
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
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import com.example.ui.theme.QuickSurfaceVariant
import com.example.util.FormatUtils

private enum class OrderBucketTab(val title: String) {
    ONGOING("Ongoing"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
    HISTORY("History")
}

private fun OrderRecord.bucket(): OrderBucketTab = when (status) {
    OrderStatus.PLACED, OrderStatus.PACKING, OrderStatus.OUT_FOR_DELIVERY -> OrderBucketTab.ONGOING
    OrderStatus.DELIVERED, OrderStatus.RETURNED -> OrderBucketTab.DELIVERED
    OrderStatus.CANCELLED -> OrderBucketTab.CANCELLED
}

@Composable
fun OrdersScreen(
    orders: List<OrderRecord>,
    products: List<Product>,
    onOrderClick: (OrderRecord) -> Unit,
    onOrderAgain: (OrderRecord) -> Unit,
    onRateOrder: (orderId: String, rating: Int, feedback: String) -> Unit,
    onReturnExchange: (orderId: String, itemKeys: Set<String>, reason: String, isExchange: Boolean) -> Unit,
    onBrowseGroceries: () -> Unit,
    modifier: Modifier = Modifier,
    openHistorySignal: Int = 0
) {
    val productsById = remember(products) { products.associateBy { it.id } }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedTabName by rememberSaveable { mutableStateOf(OrderBucketTab.ONGOING.name) }
    val selectedTab = remember(selectedTabName) {
        runCatching { OrderBucketTab.valueOf(selectedTabName) }.getOrDefault(OrderBucketTab.ONGOING)
    }
    LaunchedEffect(openHistorySignal) {
        if (openHistorySignal > 0) {
            selectedTabName = OrderBucketTab.HISTORY.name
        }
    }
    var filterOptions by remember { mutableStateOf(OrderFilterOptions()) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var ratingTargetOrder by remember { mutableStateOf<OrderRecord?>(null) }
    var returnTargetOrder by remember { mutableStateOf<OrderRecord?>(null) }

    val ongoingCount = remember(orders) { orders.count { it.bucket() == OrderBucketTab.ONGOING } }
    val deliveredCount = remember(orders) { orders.count { it.bucket() == OrderBucketTab.DELIVERED } }
    val cancelledCount = remember(orders) { orders.count { it.bucket() == OrderBucketTab.CANCELLED } }

    val filteredOrders = remember(orders, searchQuery, selectedTab, filterOptions) {
        val q = searchQuery.trim().lowercase()
        val now = System.currentTimeMillis()
        val cutoffMillis = filterOptions.timeFilter.days?.let { now - it * 86_400_000L }

        val matched = orders.filter { order ->
            val matchesBucket = q.isNotEmpty() || order.bucket() == selectedTab
            val matchesQuery = q.isEmpty() ||
                order.id.lowercase().contains(q) ||
                order.paymentMethodLabel.lowercase().contains(q) ||
                order.items.any { it.productName.lowercase().contains(q) || it.variantLabel.lowercase().contains(q) }

            val matchesTime = cutoffMillis == null || order.createdAtMillis >= cutoffMillis

            val matchesPayment = when (filterOptions.paymentFilter) {
                OrderPaymentFilter.ALL -> true
                OrderPaymentFilter.UPI -> order.paymentMethodLabel.contains("UPI", ignoreCase = true)
                OrderPaymentFilter.WALLET -> order.paymentMethodLabel.contains("Wallet", ignoreCase = true)
                OrderPaymentFilter.COD -> order.paymentMethodLabel.contains("Cash", ignoreCase = true) ||
                    order.paymentMethodLabel.contains("COD", ignoreCase = true)
            }

            matchesBucket && matchesQuery && matchesTime && matchesPayment
        }

        when (filterOptions.sortMode) {
            OrderSortMode.NEWEST -> matched.sortedByDescending { it.createdAtMillis }
            OrderSortMode.OLDEST -> matched.sortedBy { it.createdAtMillis }
            OrderSortMode.AMOUNT_HIGH -> matched.sortedByDescending { it.grandTotal }
            OrderSortMode.AMOUNT_LOW -> matched.sortedBy { it.grandTotal }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(QuickSurfaceVariant)
    ) {
        // 1. Clean Top Header Bar
        Surface(
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Order Summary",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = QuickSlate
                        )
                        val totalSavings = remember(orders) {
                            orders.filter { it.status != OrderStatus.CANCELLED }.sumOf { it.totalSavings }
                        }
                        Text(
                            text = if (totalSavings > 0) {
                                "${orders.size} order(s) • Total saved ${FormatUtils.inr(totalSavings)}"
                            } else {
                                "${orders.size} order(s) placed"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickMuted
                        )
                    }
                }

                // 2. Search Bar + Filter Button (for local order buckets)
                if (selectedTab != OrderBucketTab.HISTORY) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, QuickOutline),
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search orders",
                                    tint = QuickGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search for items or orders placed",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = QuickMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = QuickSlate),
                                        cursorBrush = SolidColor(QuickGreen),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("orders_search_input")
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear search",
                                            tint = QuickMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Filter & Sort Button
                        Surface(
                            onClick = { showFilterSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            color = if (filterOptions.activeCount > 0) QuickGreenContainer else Color.White,
                            border = BorderStroke(
                                1.dp,
                                if (filterOptions.activeCount > 0) QuickGreen else QuickOutline
                            ),
                            modifier = Modifier
                                .size(46.dp)
                                .testTag("orders_filter_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Filter and sort orders",
                                    tint = if (filterOptions.activeCount > 0) QuickGreenDark else QuickSlate,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (filterOptions.activeCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(QuickGreen)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Four Segmented Status Tabs (Ongoing | Delivered | Cancelled | History)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabItems = listOf(
                        OrderBucketTab.ONGOING to ongoingCount,
                        OrderBucketTab.DELIVERED to deliveredCount,
                        OrderBucketTab.CANCELLED to cancelledCount,
                        OrderBucketTab.HISTORY to 0
                    )
                    tabItems.forEach { (tab, count) ->
                        val isSelected = selectedTab == tab
                        Surface(
                            onClick = { selectedTabName = tab.name },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) QuickGreen else QuickSurfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) QuickGreen else QuickOutline
                            ),
                            shadowElevation = if (isSelected) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("orders_tab_${tab.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = if (count > 0) "${tab.title} ($count)" else tab.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else QuickSlateSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Backend-backed Order History Tab OR Local Order Buckets
        if (selectedTab == OrderBucketTab.HISTORY) {
            OrderHistoryComponent(
                localOrders = orders,
                onOpenOrderDetail = { orderId ->
                    orders.firstOrNull { it.id == orderId }?.let(onOrderClick)
                },
                onReorderLocalOrder = onOrderAgain,
                onBrowseGroceries = onBrowseGroceries,
                modifier = Modifier.weight(1f)
            )
        } else if (orders.isEmpty()) {
            EmptyOrdersView(
                title = "No orders yet",
                subtitle = "Your live deliveries, past baskets, returns, and one-tap reorders will appear here.",
                buttonLabel = "Start Shopping",
                onAction = onBrowseGroceries
            )
        } else if (filteredOrders.isEmpty()) {
            EmptyOrdersView(
                title = if (searchQuery.isNotBlank() || filterOptions.activeCount > 0) {
                    "No matching orders"
                } else {
                    "No ${selectedTab.title.lowercase()} orders"
                },
                subtitle = if (searchQuery.isNotBlank() || filterOptions.activeCount > 0) {
                    "Try clearing your search or adjusting your order filters."
                } else {
                    "Orders in ${selectedTab.title.lowercase()} status will show up right here."
                },
                buttonLabel = if (searchQuery.isNotBlank() || filterOptions.activeCount > 0) {
                    "Clear Filters"
                } else {
                    "Browse Groceries"
                },
                onAction = {
                    if (searchQuery.isNotBlank() || filterOptions.activeCount > 0) {
                        searchQuery = ""
                        filterOptions = OrderFilterOptions()
                    } else {
                        onBrowseGroceries()
                    }
                }
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredOrders, key = { it.id }) { order ->
                    HybridOrderSummaryCard(
                        order = order,
                        productsById = productsById,
                        onOpenDetails = { onOrderClick(order) },
                        onReorder = { onOrderAgain(order) },
                        onReturnExchange = { returnTargetOrder = order },
                        onRateOrder = { ratingTargetOrder = order }
                    )
                }
            }
        }
    }

    if (showFilterSheet) {
        OrderFilterSortSheet(
            current = filterOptions,
            onApply = { updated ->
                filterOptions = updated
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false }
        )
    }

    ratingTargetOrder?.let { target ->
        RateOrderBottomSheet(
            order = target,
            onSubmit = { stars, feedback ->
                onRateOrder(target.id, stars, feedback)
                ratingTargetOrder = null
            },
            onDismiss = { ratingTargetOrder = null }
        )
    }

    returnTargetOrder?.let { target ->
        ReturnExchangeBottomSheet(
            order = target,
            productsById = productsById,
            onSubmit = { itemKeys, reason, isExchange ->
                onReturnExchange(target.id, itemKeys, reason, isExchange)
                returnTargetOrder = null
            },
            onDismiss = { returnTargetOrder = null }
        )
    }
}

@Composable
private fun HybridOrderSummaryCard(
    order: OrderRecord,
    productsById: Map<String, Product>,
    onOpenDetails: () -> Unit,
    onReorder: () -> Unit,
    onReturnExchange: () -> Unit,
    onRateOrder: () -> Unit
) {
    val isOngoing = order.bucket() == OrderBucketTab.ONGOING
    val isDelivered = order.status == OrderStatus.DELIVERED
    val isReturned = order.status == OrderStatus.RETURNED
    val isCancelled = order.status == OrderStatus.CANCELLED
    val totalUnits = remember(order.items) { order.items.sumOf { it.quantity } }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, QuickOutline),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails)
            .testTag("order_card_${order.id}")
    ) {
        Column(modifier = Modifier.padding(top = 14.dp, start = 14.dp, end = 14.dp, bottom = 10.dp)) {
            // Top Row: Status Pill + Order #ID + Open Details Arrow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OrderStatusPill(status = order.status)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Order #${order.id}",
                        style = MaterialTheme.typography.labelLarge,
                        color = QuickSlateSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        shape = CircleShape,
                        color = QuickSurfaceVariant,
                        border = BorderStroke(1.dp, QuickOutline),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "View order details",
                                tint = QuickSlate,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Prominent Amount + Savings Pill + Item Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = FormatUtils.inrExact(order.grandTotal),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuickSlate
                    )
                    if (order.totalSavings > 0.0 && !isCancelled) {
                        Surface(
                            color = QuickGreenContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Saved ${FormatUtils.inr(order.totalSavings)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = QuickGreenOnContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${order.items.size} item(s) • $totalUnits qty",
                    style = MaterialTheme.typography.labelMedium,
                    color = QuickMuted
                )
            }

            // Real-time delivery progress bar from Placed to Delivered for ongoing orders
            if (isOngoing) {
                Spacer(Modifier.height(10.dp))
                OrderTrackingMiniProgressBar(status = order.status)
            }

            Spacer(Modifier.height(10.dp))

            // BigBasket-style Visual Product Thumbnail Shelf
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = QuickSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(order.items, key = { "${order.id}_${it.productId}_${it.variantId}" }) { line ->
                        val liveProd = productsById[line.productId]
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(2.dp)
                        ) {
                            ProductVisual(
                                imageKey = liveProd?.imageKey ?: line.imageKey,
                                colorHex = liveProd?.colorHex ?: line.colorHex,
                                imageUrl = liveProd?.imageUrl.orEmpty(),
                                iconSize = 24.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (line.quantity > 1) {
                                Surface(
                                    color = QuickSlate.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(topStart = 6.dp, bottomEnd = 8.dp),
                                    modifier = Modifier.align(Alignment.BottomEnd)
                                ) {
                                    Text(
                                        text = "×${line.quantity}",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Two-Column Date & Delivery Metadata Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = QuickMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Order date",
                            style = MaterialTheme.typography.labelSmall,
                            color = QuickMuted
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = FormatUtils.formatShortDate(order.createdAtMillis),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = QuickSlate
                    )
                }

                if (!isCancelled) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalShipping,
                                contentDescription = null,
                                tint = QuickMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = when {
                                    isDelivered -> "Delivered on"
                                    isReturned -> "Returned"
                                    else -> "Expected delivery"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = QuickMuted
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        val targetMillis = when {
                            isDelivered -> order.deliveredAtMillis ?: order.createdAtMillis
                            isReturned -> order.deliveredAtMillis
                            else -> order.expectedDeliveryMillis.takeIf { it > 0L } ?: order.createdAtMillis
                        }
                        Text(
                            text = targetMillis?.let { FormatUtils.formatShortDate(it) } ?: "--",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = QuickSlate
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "${order.deliverySlotLabel} • ${order.paymentMethodLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = QuickMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // BigBasket-style Outlined Return / Exchange Button on Delivered Orders
            if (isDelivered) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onReturnExchange,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, QuickOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("return_exchange_${order.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.AssignmentReturn,
                        contentDescription = null,
                        tint = QuickSlate,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Return / Exchange",
                        style = MaterialTheme.typography.labelLarge,
                        color = QuickSlate,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider(
                color = QuickOutline,
                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
            )

            // Bottom Action Bar (App 1 clean split footer)
            when {
                isOngoing -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clickable(onClick = onOpenDetails)
                                .testTag("track_order_${order.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Track Order",
                                style = MaterialTheme.typography.labelLarge,
                                color = QuickGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        VerticalDivider(modifier = Modifier.height(22.dp), color = QuickOutline)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clickable(onClick = onReorder)
                                .testTag("order_again_${order.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = null,
                                    tint = QuickSlate,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Reorder",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = QuickSlate,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                isDelivered -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clickable(onClick = onReorder)
                                .testTag("order_again_${order.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = null,
                                    tint = QuickGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Reorder",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = QuickGreen,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        VerticalDivider(modifier = Modifier.height(22.dp), color = QuickOutline)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clickable(onClick = onRateOrder)
                                .testTag("rate_order_${order.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (order.rating != null) QuickAmber else QuickGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (order.rating != null) "Rated ${order.rating} ★" else "Rate order",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = QuickGreen,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                else -> {
                    // Cancelled or Returned: full-width Reorder action
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clickable(onClick = onReorder)
                            .testTag("order_again_${order.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                tint = QuickGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Reorder",
                                style = MaterialTheme.typography.labelLarge,
                                color = QuickGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyOrdersView(
    title: String,
    subtitle: String,
    buttonLabel: String,
    onAction: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = QuickGreenContainer,
                modifier = Modifier.size(76.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = QuickGreen,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = QuickSlate,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = QuickMuted,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(46.dp)
            ) {
                Text(buttonLabel, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
