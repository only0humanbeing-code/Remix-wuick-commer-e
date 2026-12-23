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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Brand
import com.example.model.CartItem
import com.example.model.Category
import com.example.model.Product
import com.example.model.ProductVariant
import com.example.ui.components.ProductVisual
import com.example.ui.components.SmartShoppingListMatcher
import com.example.ui.components.resolveSubBrandLogoUrl
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickRed
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import com.example.util.FormatUtils
import com.example.viewmodel.ShoppingListDraftItem
import kotlin.math.roundToInt

private data class ShoppingListProductSection(
    val requirement: ShoppingListDraftItem,
    val matchedProducts: List<Product>
)

@Composable
fun ShoppingListResultsScreen(
    draftItems: List<ShoppingListDraftItem>,
    products: List<Product>,
    brands: List<Brand>,
    categories: List<Category>,
    cartItems: List<CartItem>,
    savedProductIds: Set<String>,
    etaMinutes: Int,
    onProductClick: (Product) -> Unit,
    onAddVariantToCart: (Product, String) -> Unit,
    onDecrementVariantInCart: (String, String) -> Unit,
    onToggleSaveProduct: (Product) -> Unit,
    onSeeAllForQuery: (String) -> Unit,
    onBack: () -> Unit,
    onOpen3DStudio: () -> Unit = {},
    onAddAllTopPicks: ((List<Pair<Product, Int>>) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val brandsById = remember(brands) { brands.associateBy { it.id } }
    val categoriesById = remember(categories) { categories.associateBy { it.id } }

    val cartQtyByKey = remember(cartItems) {
        cartItems.associate { "${it.productId}::${it.variantId}" to it.quantity }
    }

    val activeItems = remember(draftItems) {
        val checked = draftItems.filter { it.isChecked }
        if (checked.isNotEmpty()) checked else draftItems
    }

    val sections = remember(activeItems, products, brandsById, categoriesById) {
        activeItems.map { req ->
            ShoppingListProductSection(
                requirement = req,
                matchedProducts = SmartShoppingListMatcher.findCatalogMatchesForRequirement(
                    query = req.text,
                    products = products,
                    brandsById = brandsById,
                    categoriesById = categoriesById,
                    maxResults = 12
                )
            )
        }
    }

    val topPicks = remember(sections) {
        sections.mapNotNull { sec ->
            sec.matchedProducts.firstOrNull { it.anyVariantInStock }
        }.distinctBy { it.id }
    }
    val unaddedTopPicks = remember(topPicks, cartQtyByKey) {
        topPicks.filter { prod ->
            (cartQtyByKey["${prod.id}::${prod.defaultVariant.id}"] ?: 0) == 0
        }
    }
    val addAllBatch = if (unaddedTopPicks.isNotEmpty()) unaddedTopPicks else topPicks
    val addAllTotal = remember(addAllBatch) {
        addAllBatch.sumOf { it.defaultVariant.sellingPrice }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("shopping_list_results_screen")
    ) {
        // Top Header Bar: Circular Back + "Shopping list" + "N products"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(44.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("shopping_list_results_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Shopping List",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.shopping_list_results_title),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${sections.size} ${if (sections.size == 1) "product" else "products"}",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("shopping_list_results_subtitle")
                )
            }

            if (sections.any { it.matchedProducts.isNotEmpty() }) {
                Surface(
                    onClick = onOpen3DStudio,
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF0E291E),
                    border = BorderStroke(1.dp, Color(0xFF285C45)),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("shopping_list_3d_view_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewInAr,
                            contentDescription = stringResource(R.string.studio_3d_open_desc),
                            tint = Color(0xFF4ADE80),
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = stringResource(R.string.studio_3d_view_label),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 12.dp, bottom = if (cartItems.isNotEmpty()) 104.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            items(sections, key = { it.requirement.id }) { section ->
                ShoppingListRequirementCarouselSection(
                    section = section,
                    brandsById = brandsById,
                    cartQtyByKey = cartQtyByKey,
                    savedProductIds = savedProductIds,
                    etaMinutes = etaMinutes,
                    onProductClick = onProductClick,
                    onAddVariantToCart = onAddVariantToCart,
                    onDecrementVariantInCart = onDecrementVariantInCart,
                    onToggleSaveProduct = onToggleSaveProduct,
                    onSeeAllClick = { onSeeAllForQuery(section.requirement.text) }
                )
            }
        }

        // One-Tap "Add All Top Picks to Cart" Sticky Bar
        if (topPicks.isNotEmpty() && onAddAllTopPicks != null) {
            val allAlreadyInCart = unaddedTopPicks.isEmpty()
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (allAlreadyInCart) {
                                    "All ${topPicks.size} top picks added"
                                } else {
                                    "${unaddedTopPicks.size} of ${topPicks.size} top picks ready"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = FormatUtils.inr(addAllTotal),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onAddAllTopPicks(addAllBatch.map { it to 1 })
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (allAlreadyInCart) QuickGreenDark else QuickGreen,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("shopping_list_add_all_top_picks_btn")
                        ) {
                            Icon(
                                imageVector = if (allAlreadyInCart) Icons.Rounded.CheckCircle else Icons.Rounded.AddShoppingCart,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = if (allAlreadyInCart) "Add +1 All Again" else "Add All (${unaddedTopPicks.size})",
                                fontSize = 14.sp,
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
private fun ShoppingListRequirementCarouselSection(
    section: ShoppingListProductSection,
    brandsById: Map<String, Brand>,
    cartQtyByKey: Map<String, Int>,
    savedProductIds: Set<String>,
    etaMinutes: Int,
    onProductClick: (Product) -> Unit,
    onAddVariantToCart: (Product, String) -> Unit,
    onDecrementVariantInCart: (String, String) -> Unit,
    onToggleSaveProduct: (Product) -> Unit,
    onSeeAllClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shopping_list_section_${section.requirement.text.lowercase()}")
    ) {
        // Section Header: e.g. "sooji" / "maida" / "atta" + circular ">" button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = section.requirement.text,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(36.dp)
            ) {
                IconButton(
                    onClick = onSeeAllClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("shopping_list_see_all_${section.requirement.text.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "See all results for ${section.requirement.text}",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (section.matchedProducts.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "No exact products for \"${section.requirement.text}\"",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap search to browse similar items in store",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    OutlinedButton(
                        onClick = onSeeAllClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, QuickGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = QuickGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Search",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuickGreen
                        )
                    }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(section.matchedProducts, key = { "${section.requirement.id}_${it.id}" }) { product ->
                    ShoppingListCarouselProductCard(
                        product = product,
                        brand = brandsById[product.brandId],
                        cartQtyByKey = cartQtyByKey,
                        isSaved = product.id in savedProductIds,
                        etaMinutes = etaMinutes,
                        onProductClick = { onProductClick(product) },
                        onAddVariant = { variantId -> onAddVariantToCart(product, variantId) },
                        onDecrementVariant = { variantId -> onDecrementVariantInCart(product.id, variantId) },
                        onToggleSave = { onToggleSaveProduct(product) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShoppingListCarouselProductCard(
    product: Product,
    brand: Brand?,
    cartQtyByKey: Map<String, Int>,
    isSaved: Boolean,
    etaMinutes: Int,
    onProductClick: () -> Unit,
    onAddVariant: (String) -> Unit,
    onDecrementVariant: (String) -> Unit,
    onToggleSave: () -> Unit
) {
    val variants = product.variants
    var selectedVariantIndex by remember(product.id) { mutableIntStateOf(0) }
    var variantMenuExpanded by remember { mutableStateOf(false) }

    val selectedVariant: ProductVariant = variants.getOrNull(selectedVariantIndex) ?: product.defaultVariant
    val qtyInCart = cartQtyByKey["${product.id}::${selectedVariant.id}"] ?: 0
    val inStock = selectedVariant.isInStock

    Column(
        modifier = Modifier
            .width(146.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onProductClick)
            .testTag("shopping_list_product_card_${product.id}")
    ) {
        // Product Image Container with Veg dot (top-right), Heart (bottom-left), Green "+" / Stepper (bottom-right)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFAFAFA),
            border = BorderStroke(1.dp, Color(0xFFECEFF3)),
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                ProductVisual(
                    imageKey = product.imageKey,
                    colorHex = product.colorHex,
                    iconSize = 48.dp,
                    imageUrl = product.imageUrl,
                    brandName = product.subBrand.ifBlank { brand?.name.orEmpty() },
                    brandLogoUrl = resolveSubBrandLogoUrl(product.subBrand, brand?.logoUrl.orEmpty()),
                    brandColorHex = brand?.colorHex ?: 0xFF0C831FL,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )

                // Top-Right Veg / Non-Veg Square Mark
                val dietColor = if (product.isVeg) QuickGreen else Color(0xFFB91C1C)
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(3.dp),
                    border = BorderStroke(1.2.dp, dietColor),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(15.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(dietColor, CircleShape)
                        )
                    }
                }

                // Bottom-Left Wishlist Heart Button
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(2.dp)
                        .size(34.dp)
                        .testTag("shopping_list_heart_${product.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isSaved) "Remove from saved" else "Save product",
                        tint = if (isSaved) QuickRed else Color(0xFF6B7280),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Bottom-Right Circular Vibrant Green "+" Button OR Quantity Stepper Pill
                if (!inStock) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = "OUT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                } else if (qtyInCart == 0) {
                    Surface(
                        shape = CircleShape,
                        color = QuickGreen,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(36.dp)
                    ) {
                        IconButton(
                            onClick = { onAddVariant(selectedVariant.id) },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("shopping_list_add_btn_${product.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add ${product.name} to cart",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = QuickGreen,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .height(34.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            IconButton(
                                onClick = { onDecrementVariant(selectedVariant.id) },
                                modifier = Modifier
                                    .size(30.dp)
                                    .testTag("shopping_list_dec_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease quantity",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "$qtyInCart",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                            IconButton(
                                onClick = { onAddVariant(selectedVariant.id) },
                                modifier = Modifier
                                    .size(30.dp)
                                    .testTag("shopping_list_inc_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase quantity",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(7.dp))

        // Pack Size / Variant Selector Pill (matches "1 kg - Pouch ▾" / "500 g")
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFF3F4F6),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(enabled = variants.size > 1) { variantMenuExpanded = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = selectedVariant.label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = QuickSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (variants.size > 1) {
                        Spacer(Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Choose pack size",
                            tint = QuickSlate,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            if (variants.size > 1) {
                DropdownMenu(
                    expanded = variantMenuExpanded,
                    onDismissRequest = { variantMenuExpanded = false }
                ) {
                    variants.forEachIndexed { idx, variant ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${variant.label} • ${FormatUtils.inrExact(variant.sellingPrice)}",
                                    fontSize = 13.sp,
                                    fontWeight = if (idx == selectedVariantIndex) FontWeight.Bold else FontWeight.Normal,
                                    color = if (idx == selectedVariantIndex) QuickGreenDark else QuickSlate
                                )
                            },
                            onClick = {
                                selectedVariantIndex = idx
                                variantMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Warm Yellow Discount Pill (matches "36% OFF" / "₹42 OFF" in Screenshots 3 & 4)
        if (selectedVariant.discountPercent > 0 || selectedVariant.savingsAmount >= 5.0) {
            val badgeLabel = if (selectedVariant.discountPercent >= 10) {
                "${selectedVariant.discountPercent}% OFF"
            } else if (selectedVariant.savingsAmount >= 5.0) {
                "₹${selectedVariant.savingsAmount.roundToInt()} OFF"
            } else {
                "${selectedVariant.discountPercent}% OFF"
            }
            Surface(
                color = Color(0xFFFDE047),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = badgeLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = QuickSlate,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
        }

        // Price Row: Bold Selling Price + Strikethrough MRP
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = FormatUtils.inrExact(selectedVariant.sellingPrice),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            if (selectedVariant.mrp > selectedVariant.sellingPrice) {
                Text(
                    text = "₹${selectedVariant.mrp.roundToInt()}",
                    fontSize = 11.5.sp,
                    color = QuickMuted,
                    textDecoration = TextDecoration.LineThrough,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(3.dp))

        // 2-Line Product Name
        Text(
            text = product.name,
            fontSize = 13.sp,
            lineHeight = 16.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.height(34.dp)
        )

        Spacer(Modifier.height(4.dp))

        // Delivery ETA Row: Green Lightning Bolt + "X mins"
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = QuickGreen,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(2.dp))
            Text(
                text = "$etaMinutes mins",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = QuickSlateSecondary
            )
        }
    }
}
