package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.Product
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickAmberContainer
import com.example.ui.theme.QuickBlue
import com.example.ui.theme.QuickBlueContainer
import com.example.ui.theme.QuickGold
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenOnContainer
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickRed
import com.example.ui.theme.QuickRedContainer
import com.example.ui.theme.QuickSlate
import com.example.util.FormatUtils

enum class OrderSortMode(val label: String) {
    NEWEST("Newest First"),
    OLDEST("Oldest First"),
    AMOUNT_HIGH("Amount: High to Low"),
    AMOUNT_LOW("Amount: Low to High")
}

enum class OrderTimeFilter(val label: String, val days: Int?) {
    ALL("All Time", null),
    LAST_7_DAYS("Last 7 Days", 7),
    LAST_30_DAYS("Last 30 Days", 30)
}

enum class OrderPaymentFilter(val label: String) {
    ALL("All Payments"),
    UPI("UPI"),
    WALLET("Metl quick Wallet"),
    COD("Cash on Delivery")
}

data class OrderFilterOptions(
    val sortMode: OrderSortMode = OrderSortMode.NEWEST,
    val timeFilter: OrderTimeFilter = OrderTimeFilter.ALL,
    val paymentFilter: OrderPaymentFilter = OrderPaymentFilter.ALL
) {
    val activeCount: Int
        get() {
            var count = 0
            if (sortMode != OrderSortMode.NEWEST) count++
            if (timeFilter != OrderTimeFilter.ALL) count++
            if (paymentFilter != OrderPaymentFilter.ALL) count++
            return count
        }
}

data class OrderStatusVisual(
    val bg: Color,
    val fg: Color,
    val icon: ImageVector,
    val label: String
)

fun orderStatusVisual(status: OrderStatus): OrderStatusVisual = when (status) {
    OrderStatus.PLACED -> OrderStatusVisual(
        bg = QuickAmberContainer,
        fg = QuickGold,
        icon = Icons.Rounded.Schedule,
        label = "Placed"
    )
    OrderStatus.PACKING -> OrderStatusVisual(
        bg = QuickAmberContainer,
        fg = Color(0xFFB45309),
        icon = Icons.Rounded.Inventory2,
        label = "Packed"
    )
    OrderStatus.OUT_FOR_DELIVERY -> OrderStatusVisual(
        bg = QuickBlueContainer,
        fg = QuickBlue,
        icon = Icons.Rounded.LocalShipping,
        label = "Out for Delivery"
    )
    OrderStatus.DELIVERED -> OrderStatusVisual(
        bg = QuickGreenContainer,
        fg = QuickGreenOnContainer,
        icon = Icons.Rounded.CheckCircle,
        label = "Delivered"
    )
    OrderStatus.RETURNED -> OrderStatusVisual(
        bg = QuickRedContainer,
        fg = QuickRed,
        icon = Icons.AutoMirrored.Rounded.Undo,
        label = "Returned"
    )
    OrderStatus.CANCELLED -> OrderStatusVisual(
        bg = QuickRedContainer,
        fg = QuickRed,
        icon = Icons.Rounded.Cancel,
        label = "Cancelled"
    )
}

@Composable
fun OrderStatusPill(
    status: OrderStatus,
    modifier: Modifier = Modifier
) {
    val visual = orderStatusVisual(status)
    Surface(
        color = visual.bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = null,
                tint = visual.fg,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = visual.label,
                style = MaterialTheme.typography.labelMedium,
                color = visual.fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OrderFilterSortSheet(
    current: OrderFilterOptions,
    onApply: (OrderFilterOptions) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(current) { mutableStateOf(current) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter & Sort Orders",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close filters")
                }
            }

            Text(
                text = "Sort By",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OrderSortMode.entries.forEach { mode ->
                    FilterChip(
                        selected = draft.sortMode == mode,
                        onClick = { draft = draft.copy(sortMode = mode) },
                        label = { Text(mode.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuickGreenContainer,
                            selectedLabelColor = QuickGreenOnContainer
                        )
                    )
                }
            }

            Text(
                text = "Order Timeframe",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OrderTimeFilter.entries.forEach { tf ->
                    FilterChip(
                        selected = draft.timeFilter == tf,
                        onClick = { draft = draft.copy(timeFilter = tf) },
                        label = { Text(tf.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuickGreenContainer,
                            selectedLabelColor = QuickGreenOnContainer
                        )
                    )
                }
            }

            Text(
                text = "Payment Mode",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OrderPaymentFilter.entries.forEach { pm ->
                    FilterChip(
                        selected = draft.paymentFilter == pm,
                        onClick = { draft = draft.copy(paymentFilter = pm) },
                        label = { Text(pm.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuickGreenContainer,
                            selectedLabelColor = QuickGreenOnContainer
                        )
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onApply(OrderFilterOptions()) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("order_filter_reset_btn")
                ) {
                    Text("Reset", color = QuickSlate, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { onApply(draft) },
                    colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("order_filter_apply_btn")
                ) {
                    Text("Apply Filters", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RateOrderBottomSheet(
    order: OrderRecord,
    onSubmit: (rating: Int, feedback: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var stars by remember(order.id) { mutableIntStateOf(order.rating ?: 5) }
    var feedback by remember(order.id) { mutableStateOf(order.ratingFeedback) }
    val quickTags = listOf(
        "Superfast delivery",
        "Fresh quality",
        "Neat packaging",
        "Great prices",
        "Polite partner"
    )
    var selectedTags by remember(order.id) { mutableStateOf(setOf<String>()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Rate Your Order",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Order #${order.id} • ${order.items.size} item(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickMuted
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close rating")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..5).forEach { value ->
                    IconButton(
                        onClick = { stars = value },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("rate_star_$value")
                    ) {
                        Icon(
                            imageVector = if (value <= stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Rate $value stars",
                            tint = if (value <= stars) QuickAmber else QuickMuted,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            }

            Text(
                text = when (stars) {
                    5 -> "Loved it!"
                    4 -> "Good experience"
                    3 -> "It was okay"
                    2 -> "Could be better"
                    else -> "Needs improvement"
                },
                style = MaterialTheme.typography.titleSmall,
                color = QuickGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickTags.forEach { tag ->
                    val chosen = tag in selectedTags
                    FilterChip(
                        selected = chosen,
                        onClick = {
                            selectedTags = if (chosen) selectedTags - tag else selectedTags + tag
                        },
                        label = { Text(tag) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuickGreenContainer,
                            selectedLabelColor = QuickGreenOnContainer
                        )
                    )
                }
            }

            OutlinedTextField(
                value = feedback,
                onValueChange = { feedback = it },
                label = { Text("Add a note (optional)") },
                placeholder = { Text("Tell us what went great or what we can improve") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val combined = buildList {
                        if (selectedTags.isNotEmpty()) add(selectedTags.joinToString(", "))
                        if (feedback.isNotBlank()) add(feedback.trim())
                    }.joinToString(" — ")
                    onSubmit(stars, combined)
                },
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .height(48.dp)
                    .testTag("submit_order_rating_btn")
            ) {
                Text("Submit Rating ($stars ★)", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReturnExchangeBottomSheet(
    order: OrderRecord,
    productsById: Map<String, Product>,
    onSubmit: (itemKeys: Set<String>, reason: String, isExchange: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isExchange by remember(order.id) { mutableStateOf(false) }
    val eligibleItems = remember(order) {
        order.items.filter { it.itemStatus != "RETURNED" && it.itemStatus != "CANCELLED" }
            .ifEmpty { order.items }
    }
    var selectedKeys by remember(order.id) {
        mutableStateOf(eligibleItems.map { "${it.productId}::${it.variantId}" }.toSet())
    }
    val reasons = listOf(
        "Damaged packaging",
        "Wrong item delivered",
        "Quality not as expected",
        "Near expiry / stale",
        "Missing quantity"
    )
    var selectedReason by remember(order.id) { mutableStateOf(reasons.first()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Return / Exchange",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Order #${order.id} • Hassle-free doorstep pickup",
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickMuted
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close return sheet")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (!isExchange) QuickGreenContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (!isExchange) 1.5.dp else 1.dp,
                        color = if (!isExchange) QuickGreen else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { isExchange = false }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Return & Refund",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (!isExchange) QuickGreenOnContainer else QuickSlate
                        )
                        Text(
                            text = "Instant wallet refund",
                            style = MaterialTheme.typography.labelSmall,
                            color = QuickMuted
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isExchange) QuickGreenContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (isExchange) 1.5.dp else 1.dp,
                        color = if (isExchange) QuickGreen else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { isExchange = true }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Free Exchange",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isExchange) QuickGreenOnContainer else QuickSlate
                        )
                        Text(
                            text = "Fresh replacement pack",
                            style = MaterialTheme.typography.labelSmall,
                            color = QuickMuted
                        )
                    }
                }
            }

            Text(
                text = "Select Items (${selectedKeys.size}/${eligibleItems.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Column(
                modifier = Modifier.heightIn(max = 200.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                eligibleItems.forEach { item ->
                    val key = "${item.productId}::${item.variantId}"
                    val checked = key in selectedKeys
                    val liveProd = productsById[item.productId]
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (checked) QuickGreen else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedKeys = if (checked) selectedKeys - key else selectedKeys + key
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { next ->
                                    selectedKeys = if (next) selectedKeys + key else selectedKeys - key
                                },
                                colors = CheckboxDefaults.colors(checkedColor = QuickGreen)
                            )
                            ProductVisual(
                                imageKey = liveProd?.imageKey ?: item.imageKey,
                                colorHex = liveProd?.colorHex ?: item.colorHex,
                                imageUrl = liveProd?.imageUrl.orEmpty(),
                                iconSize = 20.dp,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.productName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Qty: ${item.quantity} • ${item.variantLabel} • ${FormatUtils.inrExact(item.unitPrice * item.quantity)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QuickMuted
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Reason",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                reasons.forEach { r ->
                    FilterChip(
                        selected = selectedReason == r,
                        onClick = { selectedReason = r },
                        label = { Text(r) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuickGreenContainer,
                            selectedLabelColor = QuickGreenOnContainer
                        )
                    )
                }
            }

            Button(
                onClick = { onSubmit(selectedKeys, selectedReason, isExchange) },
                enabled = selectedKeys.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .height(48.dp)
                    .testTag("confirm_return_exchange_btn")
            ) {
                Text(
                    text = if (isExchange) "Confirm Free Exchange" else "Confirm Return & Instant Refund",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CancelOrderConfirmDialog(
    order: OrderRecord,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Cancel Order #${order.id}?",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "Your items will be released and any amount paid via Metl quick Wallet (${FormatUtils.inrExact(order.grandTotal)}) will be refunded immediately."
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = QuickRed),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("confirm_cancel_order_btn")
            ) {
                Text("Yes, Cancel Order", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Order", color = QuickSlate)
            }
        }
    )
}
