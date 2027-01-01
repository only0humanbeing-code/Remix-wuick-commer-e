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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.FormatUtils

private val ItemBlue = Color(0xFF1D4ED8)
private val ItemGreen = Color(0xFF059669)
private val ItemAmber = Color(0xFFD97706)
private val ItemRed = Color(0xFFDC2626)

@Composable
fun MyBusinessItemsTab(
    items: List<BusinessItem>,
    metrics: BusinessSummaryMetrics,
    onAddItemClick: () -> Unit,
    onAdjustStock: (itemId: String, delta: Double) -> Unit,
    onDeleteItem: (itemId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var lowStockOnly by rememberSaveable { mutableStateOf(false) }

    val filteredItems = remember(items, searchQuery, lowStockOnly) {
        val q = searchQuery.trim()
        items.filter { item ->
            val matchQ = q.isEmpty() || item.name.contains(q, ignoreCase = true)
            val matchLow = !lowStockOnly || item.stockQty <= item.lowStockAlert
            matchQ && matchLow
        }.sortedBy { it.name.lowercase() }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("my_business_items_list"),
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
                    color = ItemBlue.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, ItemBlue.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Stock Value", fontSize = 11.5.sp, color = ItemBlue, fontWeight = FontWeight.SemiBold)
                        Text(
                            FormatUtils.inr(metrics.stockValue),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ItemBlue
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (metrics.lowStockCount > 0) ItemAmber.copy(alpha = 0.14f) else ItemGreen.copy(alpha = 0.12f),
                    border = BorderStroke(
                        1.dp,
                        if (metrics.lowStockCount > 0) ItemAmber.copy(alpha = 0.35f) else ItemGreen.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Low Stock Items",
                            fontSize = 11.5.sp,
                            color = if (metrics.lowStockCount > 0) ItemAmber else ItemGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${metrics.lowStockCount} / ${items.size}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (metrics.lowStockCount > 0) ItemAmber else ItemGreen
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search items...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onAddItemClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ItemBlue),
                    modifier = Modifier.testTag("biz_add_item_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Item", tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Item", color = Color.White)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !lowStockOnly,
                    onClick = { lowStockOnly = false },
                    label = { Text("All Items (${items.size})", fontSize = 12.sp) }
                )
                FilterChip(
                    selected = lowStockOnly,
                    onClick = { lowStockOnly = true },
                    label = { Text("Low Stock (${metrics.lowStockCount})", fontSize = 12.sp) }
                )
            }
        }

        if (filteredItems.isEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(34.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("No inventory items yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Add menu items, groceries, or retail SKUs with sale/purchase rates and live stock counts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                val isLow = item.stockQty <= item.lowStockAlert
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Sale ${FormatUtils.inr(item.salePrice)} • Buy ${FormatUtils.inr(item.purchasePrice)}" +
                                        if (item.gstPercent > 0) " • GST ${MyBusinessCalculator.formatQty(item.gstPercent)}%" else "",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteItem(item.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete ${item.name}",
                                    tint = ItemRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(Modifier.padding(top = 4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = (if (isLow) ItemAmber else ItemGreen).copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isLow) {
                                        "Low: ${MyBusinessCalculator.formatQty(item.stockQty)} ${item.unit}"
                                    } else {
                                        "In Stock: ${MyBusinessCalculator.formatQty(item.stockQty)} ${item.unit}"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLow) ItemAmber else ItemGreen
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onAdjustStock(item.id, -1.0) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease stock for ${item.name}",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = MyBusinessCalculator.formatQty(item.stockQty),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onAdjustStock(item.id, 1.0) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase stock for ${item.name}",
                                        modifier = Modifier.size(20.dp)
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
