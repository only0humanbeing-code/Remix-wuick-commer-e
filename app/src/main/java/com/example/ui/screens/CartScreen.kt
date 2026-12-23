package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Brand
import com.example.model.CartItemDetailed
import com.example.model.CartSummary
import com.example.model.Product
import com.example.model.SavedAddress
import com.example.model.StoreConfig
import com.example.ui.components.CartAiDoctorCard
import com.example.ui.components.CartCategorySequenceHeader
import com.example.ui.components.CartCategorySequenceSummaryCard
import com.example.ui.components.DeliveryEtaBadge
import com.example.ui.components.ProductVisual
import com.example.ui.components.resolveSubBrandLogoUrl
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import com.example.util.CartCategorySequenceGroup
import com.example.util.DarkStoreCategorySequencer
import com.example.util.FormatUtils
import com.example.viewmodel.AiCartDoctorUiState
import com.example.viewmodel.RemovedCartItem
import kotlin.math.roundToInt

@Composable
fun CartScreen(
    cartSummary: CartSummary,
    storeConfig: StoreConfig,
    onIncrement: (productId: String, variantId: String) -> Unit,
    onDecrement: (productId: String, variantId: String) -> Unit,
    onRemoveItem: (productId: String, variantId: String) -> Unit,
    onClearCart: () -> Unit,
    onBrowseProducts: () -> Unit,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    brands: List<Brand> = emptyList(),
    quickAddProducts: List<Product> = emptyList(),
    lastRemovedCartItem: RemovedCartItem? = null,
    onUndoRemove: () -> Unit = {},
    onDismissUndo: () -> Unit = {},
    onQuickAddProduct: (Product) -> Unit = {},
    onProductClick: (Product) -> Unit = {},
    activeAddress: SavedAddress? = null,
    onAddressClick: (() -> Unit)? = null,
    aiDoctorState: AiCartDoctorUiState = AiCartDoctorUiState.Idle,
    onAnalyzeCartClick: (forceRefresh: Boolean) -> Unit = {},
    onAddAiProduct: (Product) -> Unit = onQuickAddProduct,
    onAddMoreInCategory: ((shopCategory: String) -> Unit)? = null
) {
    val brandMap = remember(brands) { brands.associateBy { it.id } }
    val sequencedGroups = remember(cartSummary.items) {
        DarkStoreCategorySequencer.groupCartItems(cartSummary.items)
    }
    val cartListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val cartProductIds = remember(cartSummary.items) {
        cartSummary.items.map { it.product.id }.toSet()
    }
    val suggestedAddProducts = remember(quickAddProducts, cartProductIds) {
        quickAddProducts
            .filter { it.anyVariantInStock && it.id !in cartProductIds }
            .take(12)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("cart_screen_root"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Review Basket",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (cartSummary.totalCount > 0) {
                            Surface(
                                color = QuickGreenContainer,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.25f)),
                                modifier = Modifier.testTag("cart_saved_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = QuickGreen,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Saved locally",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = QuickGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = if (cartSummary.totalCount > 0) {
                            "${cartSummary.totalCount} item(s) • Delivery in ${storeConfig.etaMinutes} mins"
                        } else {
                            "Fastest ${storeConfig.etaMinutes}-min grocery delivery"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickMuted,
                        modifier = Modifier.testTag("cart_header_subtitle")
                    )
                }
                if (cartSummary.items.isNotEmpty()) {
                    TextButton(
                        onClick = onClearCart,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_cart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Clear cart",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Clear", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Undo removal banner (appears after removing an item)
        AnimatedVisibility(
            visible = lastRemovedCartItem != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            lastRemovedCartItem?.let { removed ->
                Surface(
                    color = MaterialTheme.colorScheme.inverseSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("cart_undo_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Removed ${removed.productName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onUndoRemove,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("cart_undo_remove_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "Undo remove",
                                tint = Color(0xFF86EFAC),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Undo",
                                color = Color(0xFF86EFAC),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onDismissUndo,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("cart_undo_dismiss_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss notification",
                                tint = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.75f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        if (cartSummary.items.isEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .testTag("cart_empty_scroll_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 4.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_cart),
                            contentDescription = "Empty cart",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(168.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Your Metl quick basket is empty",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Add items below or browse categories — your cart stays saved as you navigate.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = QuickMuted
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onBrowseProducts,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("empty_cart_browse_button")
                        ) {
                            Text("Browse Groceries", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (suggestedAddProducts.isNotEmpty()) {
                    item {
                        QuickAddToCartSection(
                            title = "Quick Add to Cart",
                            subtitle = "Tap Add to start building your basket",
                            products = suggestedAddProducts,
                            brandMap = brandMap,
                            onAddClick = onQuickAddProduct,
                            onProductClick = onProductClick
                        )
                    }
                }
            }
        } else {
            // Compute exact LazyColumn index of each category header so summary chips jump cleanly
            val headerIndexByCategory = remember(sequencedGroups, cartSummary.itemSavings) {
                var offset = 1 // free_delivery_banner
                if (cartSummary.itemSavings > 0.0) offset += 1 // savings_banner
                offset += 1 // category_sequence_overview
                val map = HashMap<String, Int>(sequencedGroups.size)
                sequencedGroups.forEach { group ->
                    map[group.aisle.canonicalCategory] = offset
                    offset += 1 + group.items.size
                }
                map
            }
            LazyColumn(
                state = cartListState,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .testTag("cart_items_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Free delivery progress banner
                item(key = "free_delivery_banner") {
                    val targetProgress = (cartSummary.itemTotal / cartSummary.freeDeliveryThreshold)
                        .toFloat()
                        .coerceIn(0f, 1f)
                    val animatedProgress by animateFloatAsState(
                        targetValue = targetProgress,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "free_delivery_progress"
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = QuickGreenContainer,
                        border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = QuickGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (cartSummary.amountForFreeDelivery > 0.0) {
                                        "Add ${FormatUtils.inr(cartSummary.amountForFreeDelivery)} more for FREE delivery!"
                                    } else {
                                        "Yay! You unlocked FREE delivery on this order!"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = QuickGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                color = QuickGreen,
                                trackColor = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }

                // Savings banner
                if (cartSummary.itemSavings > 0) {
                    item(key = "savings_banner") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Total Savings: ${FormatUtils.inr(cartSummary.itemSavings)} saved on MRP!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Smart Category Sequence Overview Card (Customer check + Dark-store picker order)
                item(key = "category_sequence_overview") {
                    CartCategorySequenceSummaryCard(
                        groups = sequencedGroups,
                        totalSkus = cartSummary.items.size,
                        totalUnits = cartSummary.totalCount,
                        onCategoryChipClick = { categoryTitle ->
                            val targetIndex = headerIndexByCategory[categoryTitle] ?: return@CartCategorySequenceSummaryCard
                            coroutineScope.launch {
                                cartListState.animateScrollToItem(targetIndex)
                            }
                        }
                    )
                }

                // Auto-sequenced category-grouped basket items (canonical dark-store aisle order)
                sequencedGroups.forEach { group ->
                    val categoryTitle = group.aisle.canonicalCategory
                    item(key = "cat_hdr_$categoryTitle") {
                        CartCategorySequenceHeader(
                            group = group,
                            onAddMoreClick = onAddMoreInCategory?.let { cb ->
                                { cb(categoryTitle) }
                            }
                        )
                    }

                    items(
                        items = group.items,
                        key = { "${it.product.id}_${it.variant.id}" }
                    ) { item ->
                        CartLineItemCard(
                            item = item,
                            brand = brandMap[item.product.brandId],
                            etaMinutes = storeConfig.etaMinutes,
                            onProductClick = { onProductClick(item.product) },
                            onIncrement = { onIncrement(item.product.id, item.variant.id) },
                            onDecrement = { onDecrement(item.product.id, item.variant.id) },
                            onRemove = { onRemoveItem(item.product.id, item.variant.id) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }

                // Quick add more items shelf
                if (suggestedAddProducts.isNotEmpty()) {
                    item(key = "quick_add_more") {
                        QuickAddToCartSection(
                            title = "Add More Items",
                            subtitle = "Frequently bought together",
                            products = suggestedAddProducts,
                            brandMap = brandMap,
                            onAddClick = onQuickAddProduct,
                            onProductClick = onProductClick
                        )
                    }
                }

                // AI Cart Doctor Card (Nutrition score, meal idea, savings & missing pairings)
                if (cartSummary.items.isNotEmpty()) {
                    item(key = "cart_ai_doctor") {
                        CartAiDoctorCard(
                            state = aiDoctorState,
                            onAnalyzeClick = onAnalyzeCartClick,
                            onAddProduct = onAddAiProduct,
                            onProductClick = onProductClick
                        )
                    }
                }

                // Bill Details Card
                item(key = "bill_details") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cart_bill_details_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Bill Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            BillRow("MRP Total", FormatUtils.inr(cartSummary.mrpTotal))
                            if (cartSummary.itemSavings > 0.0) {
                                BillRow(
                                    "Product Discount Savings",
                                    "-${FormatUtils.inr(cartSummary.itemSavings)}",
                                    valueColor = QuickGreen
                                )
                            }
                            BillRow("Item Total", FormatUtils.inr(cartSummary.itemTotal))
                            BillRow(
                                "Delivery Charge",
                                if (cartSummary.deliveryFee == 0.0) "FREE" else FormatUtils.inr(cartSummary.deliveryFee),
                                valueColor = if (cartSummary.deliveryFee == 0.0) QuickGreen else MaterialTheme.colorScheme.onSurface
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Grand Total",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = FormatUtils.inr(cartSummary.grandTotal),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Address Switcher + Margin & Checkout CTA Dock
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (activeAddress != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = onAddressClick != null) { onAddressClick?.invoke() }
                                .background(Color(0xFFF9FAFB))
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                                .testTag("cart_delivery_address_bar"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Delivery address",
                                tint = QuickGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Deliver to ${activeAddress.label}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuickSlate
                                    )
                                    if (onAddressClick != null) {
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = "Change delivery address",
                                            tint = QuickSlate,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${activeAddress.shortSummary} • Ph: ${activeAddress.phone}",
                                    fontSize = 11.5.sp,
                                    color = QuickSlateSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            DeliveryEtaBadge(
                                etaMinutes = storeConfig.etaMinutes,
                                compact = true,
                                testTagKey = "cart_dock"
                            )
                        }
                        HorizontalDivider(color = QuickOutline.copy(alpha = 0.7f))
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total: ${FormatUtils.inr(cartSummary.grandTotal)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            val marginPct = if (cartSummary.mrpTotal > 0.0) {
                                ((cartSummary.itemSavings / cartSummary.mrpTotal) * 100.0).roundToInt()
                            } else 0
                            if (cartSummary.itemSavings > 0.0) {
                                Surface(
                                    color = QuickGreenContainer,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.padding(top = 3.dp)
                                ) {
                                    Text(
                                        text = if (marginPct > 0) {
                                            "Margin $marginPct% • Save ${FormatUtils.inr(cartSummary.itemSavings)}"
                                        } else {
                                            "Saving ${FormatUtils.inr(cartSummary.itemSavings)}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = QuickGreenDark,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = onCheckoutClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("proceed_to_checkout_button")
                        ) {
                            Text("Checkout", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartLineItemCard(
    item: CartItemDetailed,
    brand: Brand?,
    etaMinutes: Int,
    onProductClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("cart_item_card_${item.product.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onProductClick)
                ) {
                    ProductVisual(
                        imageKey = item.product.imageKey,
                        colorHex = item.product.colorHex,
                        iconSize = 28.dp,
                        imageUrl = item.product.imageUrl,
                        brandName = item.product.subBrand.ifBlank { brand?.name.orEmpty() },
                        brandLogoUrl = resolveSubBrandLogoUrl(item.product.subBrand, brand?.logoUrl.orEmpty()),
                        brandColorHex = brand?.colorHex ?: 0xFF0C831FL,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onProductClick)
                ) {
                    Text(
                        text = item.product.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.product.subCategory.isNotBlank()) {
                        Text(
                            text = item.product.subCategory,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = QuickGreenDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${item.variant.label} • ${FormatUtils.inr(item.variant.sellingPrice)} each",
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = FormatUtils.inr(item.lineSellingTotal),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (item.lineMrpTotal > item.lineSellingTotal) {
                            Text(
                                text = FormatUtils.inr(item.lineMrpTotal),
                                style = MaterialTheme.typography.bodySmall,
                                color = QuickMuted,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DeliveryEtaBadge(
                            etaMinutes = etaMinutes,
                            compact = true,
                            testTagKey = "cart_${item.product.id}"
                        )
                        val itemMarginPct = if (item.lineMrpTotal > item.lineSellingTotal && item.lineMrpTotal > 0.0) {
                            (((item.lineMrpTotal - item.lineSellingTotal) / item.lineMrpTotal) * 100.0).roundToInt()
                        } else 0
                        if (itemMarginPct > 0) {
                            Surface(
                                color = QuickGreenContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Margin $itemMarginPct%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuickGreenDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Dedicated single-tap Remove button
                TextButton(
                    onClick = onRemove,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cart_remove_${item.product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove ${item.product.name}",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Remove",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Accessible quantity stepper (- qty +)
                Surface(
                    color = QuickGreen,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDecrement,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("cart_dec_${item.product.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Decrease quantity of ${item.product.name}",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "${item.quantity}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .testTag("cart_qty_${item.product.id}")
                        )
                        IconButton(
                            onClick = onIncrement,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("cart_inc_${item.product.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Increase quantity of ${item.product.name}",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAddToCartSection(
    title: String,
    subtitle: String,
    products: List<Product>,
    brandMap: Map<String, Brand>,
    onAddClick: (Product) -> Unit,
    onProductClick: (Product) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_quick_add_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = QuickMuted
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cart_quick_add_row")
        ) {
            items(products, key = { "quick_${it.id}" }) { prod ->
                val brand = brandMap[prod.brandId]
                val variant = prod.defaultVariant
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .width(154.dp)
                        .testTag("cart_quick_card_${prod.id}")
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onProductClick(prod) }
                        ) {
                            ProductVisual(
                                imageKey = prod.imageKey,
                                colorHex = prod.colorHex,
                                iconSize = 28.dp,
                                imageUrl = prod.imageUrl,
                                brandName = prod.subBrand.ifBlank { brand?.name.orEmpty() },
                                brandLogoUrl = resolveSubBrandLogoUrl(prod.subBrand, brand?.logoUrl.orEmpty()),
                                brandColorHex = brand?.colorHex ?: 0xFF0C831FL,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        DeliveryEtaBadge(
                            etaMinutes = 10,
                            compact = true,
                            testTagKey = "quick_${prod.id}"
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = prod.name,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            minLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { onProductClick(prod) }
                        )
                        Text(
                            text = variant.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = QuickMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = FormatUtils.inr(variant.sellingPrice),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (variant.mrp > variant.sellingPrice) {
                                Text(
                                    text = FormatUtils.inr(variant.mrp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QuickMuted,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { onAddClick(prod) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, QuickGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = QuickGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 42.dp)
                                .testTag("cart_quick_add_${prod.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add ${prod.name} to cart",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = QuickMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}
