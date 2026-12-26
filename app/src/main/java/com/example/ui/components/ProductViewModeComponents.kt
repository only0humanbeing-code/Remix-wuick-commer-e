package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Brand
import com.example.model.Product
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenDark
import com.example.util.FormatUtils
import kotlin.math.roundToInt

enum class ProductViewMode(val columns: Int, val badgeLabel: String, val label: String) {
    SINGLE(1, "1", "Single row view"),
    DOUBLE(2, "2", "2-column grid view"),
    TRIPLE(3, "3", "3-column grid view");

    fun nextIn(modes: List<ProductViewMode>): ProductViewMode {
        if (modes.isEmpty()) return this
        val idx = modes.indexOf(this)
        return if (idx < 0) modes.first() else modes[(idx + 1) % modes.size]
    }
}

/**
 * DMart-Ready style compact bordered view-layout toggle box placed beside the Filter pill.
 * Cycles cleanly through 1-column (single horizontal card), 2-column (double), and 3-column views.
 */
@Composable
fun ProductViewModeToggleButton(
    currentMode: ProductViewMode,
    onModeChange: (ProductViewMode) -> Unit,
    modifier: Modifier = Modifier,
    availableModes: List<ProductViewMode> = listOf(
        ProductViewMode.SINGLE,
        ProductViewMode.DOUBLE,
        ProductViewMode.TRIPLE
    ),
    boxHeight: Dp = 34.dp,
    tag: String = "product_view_mode_toggle"
) {
    val haptic = LocalHapticFeedback.current
    val nextMode = currentMode.nextIn(availableModes)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics {
                contentDescription = "${currentMode.label}. Tap to switch to ${nextMode.label}"
            }
            .clickable(role = Role.Button) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onModeChange(nextMode)
            }
            .testTag(tag)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.72f)),
            shadowElevation = 0.5.dp,
            modifier = Modifier.height(boxHeight)
        ) {
            AnimatedContent(
                targetState = currentMode,
                transitionSpec = {
                    fadeIn(tween(140)) togetherWith fadeOut(tween(120))
                },
                label = "view_mode_icon"
            ) { mode ->
                val modeIcon = when (mode) {
                    ProductViewMode.SINGLE -> Icons.Rounded.ViewAgenda
                    ProductViewMode.DOUBLE -> Icons.Rounded.GridView
                    ProductViewMode.TRIPLE -> Icons.Rounded.ViewModule
                }
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = modeIcon,
                        contentDescription = null,
                        tint = QuickGreen,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = mode.badgeLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
                            QuickGreen
                        } else {
                            QuickGreenDark
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * DMart-Ready style single-product horizontal list card:
 * Left rounded square image with discount ribbon + veg/non-veg indicator,
 * Right title, interactive variant chip, price/MRP row, and full-width + ADD / qty stepper.
 */
@Composable
fun ProductSingleRowCard(
    product: Product,
    brand: Brand?,
    qtyForVariant: (String) -> Int,
    onProductClick: () -> Unit,
    onAddClick: (String) -> Unit,
    onIncrementClick: (String) -> Unit,
    onDecrementClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    isSaved: Boolean = false,
    onSaveClick: (() -> Unit)? = null,
    isNotified: Boolean = false,
    onNotifyClick: (() -> Unit)? = null,
    etaMinutes: Int = 10
) {
    val haptic = LocalHapticFeedback.current
    var selectedVariantId by remember(product.id) { mutableStateOf(product.defaultVariant.id) }
    val selectedVariant = product.variants.firstOrNull { it.id == selectedVariantId }
        ?: product.defaultVariant
    var showVariantMenu by remember { mutableStateOf(false) }

    val qty = qtyForVariant(selectedVariant.id)
    val inStock = selectedVariant.isInStock
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val savingsAmount = (selectedVariant.mrp - selectedVariant.sellingPrice).roundToInt()
    val dietColor = if (product.isVeg) QuickGreen else Color(0xFFB91C1C)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (qty > 0) 1.4.dp else 1.dp,
            color = if (qty > 0) QuickGreen.copy(alpha = 0.72f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        ),
        shadowElevation = if (isDark) 0.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onProductClick)
            .testTag("single_row_product_card_${product.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Left Image Frame
            Box(
                modifier = Modifier
                    .size(114.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFFAFAFA))
            ) {
                ProductVisual(
                    imageKey = product.imageKey,
                    colorHex = product.colorHex,
                    iconSize = 44.dp,
                    imageUrl = product.imageUrl,
                    brandName = product.subBrand.ifBlank { brand?.name.orEmpty() },
                    brandLogoUrl = resolveSubBrandLogoUrl(product.subBrand, brand?.logoUrl.orEmpty()),
                    brandColorHex = brand?.colorHex ?: 0xFF0C831FL,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )

                val ribbonText = when {
                    savingsAmount >= 1 -> "₹$savingsAmount OFF"
                    selectedVariant.discountPercent > 0 -> "${selectedVariant.discountPercent}% OFF"
                    else -> null
                }
                if (ribbonText != null) {
                    Surface(
                        color = Color(0xFFEA580C),
                        shape = RoundedCornerShape(topStart = 12.dp, bottomEnd = 10.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = ribbonText,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                        )
                    }
                }

                // Veg / Non-Veg dot indicator
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(3.dp),
                    border = BorderStroke(1.dp, dietColor),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .size(14.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(dietColor, CircleShape)
                        )
                    }
                }

                if (onSaveClick != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .minimumInteractiveComponentSize()
                            .clickable(role = Role.Button) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSaveClick()
                            }
                            .testTag("single_save_${product.id}")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = if (isSaved) "Remove bookmark" else "Save for later",
                                    tint = if (isSaved) QuickGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Right Details & Action Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = product.name,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Variant dropdown chip
                Box {
                    val hasMultiple = product.variants.size > 1
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (hasMultiple) QuickGreen.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (hasMultiple) {
                                    Modifier.clickable { showVariantMenu = true }
                                } else Modifier
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = selectedVariant.label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (hasMultiple) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Choose pack size",
                                    tint = QuickGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (hasMultiple) {
                        DropdownMenu(
                            expanded = showVariantMenu,
                            onDismissRequest = { showVariantMenu = false }
                        ) {
                            product.variants.forEach { variant ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${variant.label}  •  ${FormatUtils.inr(variant.sellingPrice)}",
                                            fontWeight = if (variant.id == selectedVariant.id) FontWeight.Bold else FontWeight.Normal,
                                            color = if (variant.id == selectedVariant.id) QuickGreen else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        selectedVariantId = variant.id
                                        showVariantMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Price + MRP Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = FormatUtils.inr(selectedVariant.sellingPrice),
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) QuickGreen else QuickGreenDark
                    )
                    if (selectedVariant.mrp > selectedVariant.sellingPrice) {
                        Text(
                            text = FormatUtils.inr(selectedVariant.mrp),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "$etaMinutes mins",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Full-width + ADD / Stepper / Notify button
                if (!inStock) {
                    if (onNotifyClick != null) {
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNotifyClick()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = if (isNotified) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                    contentDescription = null,
                                    tint = if (isNotified) QuickGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isNotified) "Alert Set" else "Notify Me",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNotified) QuickGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Out of Stock",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (qty == 0) {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAddClick(selectedVariant.id)
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = QuickGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("single_add_${product.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "ADD",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = QuickGreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(width = 56.dp, height = 40.dp)
                                    .clickable(role = Role.Button) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDecrementClick(selectedVariant.id)
                                    }
                                    .testTag("single_dec_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease quantity",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "$qty",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(width = 56.dp, height = 40.dp)
                                    .clickable(role = Role.Button) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onIncrementClick(selectedVariant.id)
                                    }
                                    .testTag("single_inc_${product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase quantity",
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
}

/**
 * Compact 3-column product card used when switching ProductListScreen or BrandProductsScreen to 3-per-row view.
 */
@Composable
fun ProductCompactThreeColCard(
    product: Product,
    brand: Brand?,
    qtyForVariant: (String) -> Int,
    onProductClick: () -> Unit,
    onAddClick: (String) -> Unit,
    onIncrementClick: (String) -> Unit,
    onDecrementClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val variant = product.defaultVariant
    val qty = qtyForVariant(variant.id)
    val inStock = variant.isInStock
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val dietColor = if (product.isVeg) QuickGreen else Color(0xFFB91C1C)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onProductClick)
            .testTag("triple_product_card_${product.id}"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
            border = BorderStroke(
                width = if (qty > 0) 1.2.dp else 0.8.dp,
                color = if (qty > 0) QuickGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                ProductVisual(
                    imageKey = product.imageKey,
                    colorHex = product.colorHex,
                    iconSize = 30.dp,
                    imageUrl = product.imageUrl,
                    brandName = product.subBrand.ifBlank { brand?.name.orEmpty() },
                    brandLogoUrl = resolveSubBrandLogoUrl(product.subBrand, brand?.logoUrl.orEmpty()),
                    brandColorHex = brand?.colorHex ?: 0xFF0C831FL,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                )

                if (variant.discountPercent > 0) {
                    Surface(
                        color = QuickGreenDark,
                        shape = RoundedCornerShape(topStart = 10.dp, bottomEnd = 6.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "${variant.discountPercent}%",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp)
                        )
                    }
                }

                // Veg / Non-Veg badge bottom-left
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(2.dp),
                    border = BorderStroke(0.8.dp, dietColor),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .size(10.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(4.5.dp)
                                .background(dietColor, CircleShape)
                        )
                    }
                }

                // Compact ADD / stepper bottom-right
                if (inStock) {
                    if (qty == 0) {
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAddClick(variant.id)
                            },
                            shape = RoundedCornerShape(7.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, QuickGreen),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("triple_add_${product.id}")
                        ) {
                            Text(
                                text = "ADD",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = QuickGreen,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = QuickGreen,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease quantity",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onDecrementClick(variant.id)
                                        }
                                )
                                Text(
                                    text = "$qty",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase quantity",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onIncrementClick(variant.id)
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = product.name,
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = variant.label,
            fontSize = 9.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = FormatUtils.inr(variant.sellingPrice),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (variant.mrp > variant.sellingPrice) {
                Text(
                    text = FormatUtils.inr(variant.mrp),
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textDecoration = TextDecoration.LineThrough,
                    maxLines = 1
                )
            }
        }
    }
}
