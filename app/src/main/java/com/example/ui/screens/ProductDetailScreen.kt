package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Brand
import com.example.model.CartItem
import com.example.model.Category
import com.example.model.Product
import com.example.ui.components.BrandVisualIcon
import com.example.ui.components.DeliveryEtaBadge
import com.example.ui.components.ProductAiInsightCard
import com.example.ui.components.ProductVisual
import com.example.ui.components.resolveLocalProductBackDrawableRes
import com.example.ui.components.resolveLocalProductSideDrawableRes
import com.example.ui.components.resolveSubBrandLogoUrl
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickAmberContainer
import com.example.ui.theme.QuickBlue
import com.example.ui.theme.QuickGold
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickRed
import com.example.util.FormatUtils
import com.example.viewmodel.AiProductInsightUiState
import kotlin.math.roundToInt

private val DetailAddCoral = Color(0xFFE05353)
private val DetailSaveCharcoal = Color(0xFF474D50)

@Composable
fun ProductDetailScreen(
    product: Product,
    brand: Brand?,
    category: Category?,
    cartItems: List<CartItem>,
    totalCartCount: Int,
    isNotified: Boolean,
    isSaved: Boolean,
    etaMinutes: Int,
    seeMoreBrandLabel: String,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onCartClick: () -> Unit,
    onSeeMoreBrandClick: () -> Unit,
    onSaveForLaterClick: () -> Unit,
    onAddClick: (variantId: String) -> Unit,
    onIncrementClick: (variantId: String) -> Unit,
    onDecrementClick: (variantId: String) -> Unit,
    onNotifyClick: () -> Unit,
    onOpen3DStudio: () -> Unit = {},
    similarProducts: List<Product> = emptyList(),
    onBuyNowClick: ((variantId: String) -> Unit)? = null,
    onSimilarProductClick: (Product) -> Unit = {},
    onSimilarAddClick: (Product) -> Unit = {},
    aiInsightState: AiProductInsightUiState = AiProductInsightUiState.Idle,
    onGenerateAiInsight: () -> Unit = {},
    onAiPairingAddClick: (Product) -> Unit = onSimilarAddClick,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var selectedVariantId by remember(product.id) {
        mutableStateOf(product.defaultVariant.id)
    }
    val selectedVariant = product.variants.firstOrNull { it.id == selectedVariantId }
        ?: product.defaultVariant

    var selectedGalleryIndex by remember(product.id) { mutableIntStateOf(0) }
    var aboutExpanded by remember(product.id) { mutableStateOf(true) }

    val qtyInCart = cartItems
        .firstOrNull { it.productId == product.id && it.variantId == selectedVariant.id }
        ?.quantity ?: 0

    val unitRate = remember(selectedVariant.sellingPrice, selectedVariant.label) {
        FormatUtils.unitRateLabel(selectedVariant.sellingPrice, selectedVariant.label)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = QuickGreen,
                contentColor = Color.White,
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = category?.name.orEmpty(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.95f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val shareText = buildString {
                                    append("${product.name} (${selectedVariant.label})\n")
                                    append("Price: ${FormatUtils.inr(selectedVariant.sellingPrice)}")
                                    if (selectedVariant.mrp > selectedVariant.sellingPrice) {
                                        append("  •  MRP: ${FormatUtils.inr(selectedVariant.mrp)}")
                                        if (selectedVariant.discountPercent > 0) {
                                            append(" (${selectedVariant.discountPercent}% OFF)")
                                        }
                                    }
                                    val brandLabel = product.subBrand.ifBlank { brand?.name.orEmpty() }
                                    if (brandLabel.isNotBlank()) {
                                        append("\nBrand: $brandLabel")
                                    }
                                    if (product.articleNo.isNotBlank()) {
                                        append("  •  Art #${product.articleNo}")
                                    }
                                    append("\nOrder in $etaMinutes mins on Metl quick!")
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, product.name)
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                runCatching {
                                    val chooser = Intent.createChooser(sendIntent, "Share product via WhatsApp or apps")
                                    if (context !is android.app.Activity) {
                                        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(chooser)
                                }
                            },
                            modifier = Modifier.testTag("detail_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share product",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = onSearchClick,
                            modifier = Modifier.testTag("detail_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search products",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = onCartClick,
                            modifier = Modifier.testTag("detail_cart_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (totalCartCount > 0) {
                                        Badge(
                                            containerColor = Color.White,
                                            contentColor = QuickGreenDark
                                        ) {
                                            Text("$totalCartCount", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ShoppingBag,
                                    contentDescription = "Cart",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DetailSaveCharcoal)
                    .navigationBarsPadding()
            ) {
                val showBuyNow = onBuyNowClick != null && selectedVariant.isInStock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    // Save For Later (compact icon when Buy Now is shown; full label otherwise)
                    Box(
                        modifier = Modifier
                            .then(if (showBuyNow) Modifier.width(64.dp) else Modifier.weight(1f))
                            .fillMaxHeight()
                            .background(DetailSaveCharcoal)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSaveForLaterClick()
                            }
                            .testTag("detail_save_for_later"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (showBuyNow) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Save For Later",
                                    tint = if (isSaved) QuickAmber else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isSaved) "Saved" else "Save",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSaved) QuickAmber else Color.White.copy(alpha = 0.9f)
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Save For Later",
                                    tint = if (isSaved) QuickAmber else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isSaved) "Saved" else "Save For Later",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSaved) QuickAmber else Color.White
                                )
                            }
                        }
                    }

                    // Express Buy Now CTA when in stock
                    if (showBuyNow) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(QuickGreen)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onBuyNowClick?.invoke(selectedVariant.id)
                                }
                                .testTag("detail_buy_now_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = "Buy Now",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Buy Now",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Right CTA: Add to Cart / Stepper / Notify Me
                    Box(
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight()
                            .background(DetailAddCoral),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = Triple(selectedVariant.isInStock, qtyInCart > 0, isNotified),
                            transitionSpec = {
                                (fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(180)))
                                    .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.94f, animationSpec = tween(140)))
                                    .using(SizeTransform(clip = false))
                            },
                            label = "detail_bottom_cta"
                        ) { (stockAvail, hasQty, notified) ->
                            if (!stockAvail) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(if (notified) QuickGreenDark else DetailAddCoral)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onNotifyClick()
                                        }
                                        .testTag("detail_notify_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (notified) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                            contentDescription = "Notify Me",
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (notified) "Notified ✓" else "Notify Me",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            } else if (!hasQty) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onAddClick(selectedVariant.id)
                                        }
                                        .testTag("detail_add_to_cart"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.ShoppingBag,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Add to Cart",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onDecrementClick(selectedVariant.id)
                                        },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("detail_dec_qty")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Decrease quantity",
                                            tint = Color.White
                                        )
                                    }
                                    Text(
                                        text = "$qtyInCart in Cart",
                                        fontSize = 13.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onIncrementClick(selectedVariant.id)
                                        },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("detail_inc_qty")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Increase quantity",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header Block matching bb saathi: "See more <Brand> products", Title + Pack, Price + Unit Rate + MRP + Margin badge
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onSeeMoreBrandClick,
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF7FBF3),
                            border = BorderStroke(1.dp, QuickGreen.copy(alpha = 0.55f)),
                            modifier = Modifier.testTag("detail_see_more_brand")
                        ) {
                            Text(
                                text = "See more $seeMoreBrandLabel products",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = QuickGreenDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        DeliveryEtaBadge(
                            etaMinutes = etaMinutes,
                            labelOverride = "$etaMinutes MINS EXPRESS",
                            testTagKey = "detail_${product.id}"
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = "${product.name}, ${selectedVariant.label}",
                        fontSize = 20.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = FormatUtils.inr(selectedVariant.sellingPrice),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (unitRate != null) {
                            Text(
                                text = unitRate,
                                fontSize = 13.sp,
                                color = QuickMuted
                            )
                        }
                        if (selectedVariant.mrp > selectedVariant.sellingPrice) {
                            Text(
                                text = "MRP: ${FormatUtils.inr(selectedVariant.mrp)}",
                                fontSize = 12.sp,
                                color = QuickMuted,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        if (selectedVariant.marginPercent > 0.0) {
                            Surface(
                                color = Color(0xFFEB5757),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "${selectedVariant.marginPercent.roundToInt()}% MARGIN",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        } else if (selectedVariant.discountPercent > 0) {
                            Surface(
                                color = QuickGreen,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "${selectedVariant.discountPercent}% OFF",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    val taxLabel = buildString {
                        append("(Inclusive of ")
                        if (product.gstPercent > 0.0) {
                            val gstStr = if (product.gstPercent % 1.0 == 0.0) product.gstPercent.toInt().toString() else product.gstPercent.toString()
                            append("$gstStr% GST")
                        } else {
                            append("0% GST / Exempt")
                        }
                        if (product.hsnCode.isNotBlank()) {
                            append(" • HSN ${product.hsnCode}")
                        }
                        if (product.articleNo.isNotBlank()) {
                            append(" • Art #${product.articleNo}")
                        }
                        append(")")
                    }
                    Text(
                        text = taxLabel,
                        fontSize = 11.sp,
                        color = QuickMuted
                    )
                }
            }

            // Hero Image Showcase + Veg Indicator + Gallery Thumbnails Strip
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val badgeLogoUrl = resolveSubBrandLogoUrl(
                        product.subBrand,
                        brand?.logoUrl.orEmpty()
                    )
                    val backDrawableRes = remember(product.imageKey) {
                        resolveLocalProductBackDrawableRes(product.imageKey)
                    }
                    val sideDrawableRes = remember(product.imageKey) {
                        resolveLocalProductSideDrawableRes(product.imageKey)
                    }
                    val showSavingsSlide = selectedVariant.discountPercent > 0 || selectedVariant.marginPercent > 0.0
                    val gallerySlides = remember(backDrawableRes, sideDrawableRes, showSavingsSlide) {
                        buildList {
                            if (backDrawableRes != null || sideDrawableRes != null) {
                                add("Front")
                                if (backDrawableRes != null) add("Back")
                                if (sideDrawableRes != null) add("Side")
                            } else {
                                add("Product")
                            }
                            add("Freshness")
                            if (showSavingsSlide) {
                                add("Savings")
                            }
                        }
                    }
                    val safeSlideIndex = selectedGalleryIndex.coerceIn(0, gallerySlides.lastIndex)
                    val activeSlideKey = gallerySlides[safeSlideIndex]

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(256.dp)
                    ) {
                        when (activeSlideKey) {
                            "Front", "Product" -> {
                                ProductVisual(
                                    imageKey = product.imageKey,
                                    colorHex = product.colorHex,
                                    iconSize = 84.dp,
                                    showTag = false,
                                    imageUrl = product.imageUrl,
                                    brandName = product.subBrand.ifBlank { brand?.name.orEmpty() },
                                    brandLogoUrl = badgeLogoUrl,
                                    brandColorHex = brand?.colorHex ?: 0xFF0C831FL,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            "Back" -> {
                                backDrawableRes?.let { resId ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Image(
                                            painter = painterResource(id = resId),
                                            contentDescription = "${product.name} back pack nutrition & ingredients",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(6.dp)
                                        )
                                    }
                                }
                            }
                            "Side" -> {
                                sideDrawableRes?.let { resId ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Image(
                                            painter = painterResource(id = resId),
                                            contentDescription = "${product.name} side pack details",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(6.dp)
                                        )
                                    }
                                }
                            }
                            "Freshness" -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = QuickGreenContainer,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = QuickGreen,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = "$etaMinutes-Minute Freshness",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = QuickGreenDark
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "Temperature-controlled dark store storage & quality check.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = QuickMuted
                                        )
                                    }
                                }
                            }
                            else -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = QuickAmberContainer.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        val highlightPct = if (selectedVariant.marginPercent > 0.0) {
                                            selectedVariant.marginPercent.roundToInt()
                                        } else {
                                            selectedVariant.discountPercent
                                        }
                                        val highlightLabel = if (selectedVariant.marginPercent > 0.0) {
                                            "Partner Margin"
                                        } else {
                                            "Off on MRP"
                                        }
                                        Text(
                                            text = "$highlightPct%",
                                            style = MaterialTheme.typography.displayMedium,
                                            color = QuickGold,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = highlightLabel,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "You save ${FormatUtils.inr(selectedVariant.savingsAmount)} on ${selectedVariant.label}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = QuickMuted
                                        )
                                    }
                                }
                            }
                        }

                        // Veg / Non-Veg Square Badge bottom-left
                        val dietColor = if (product.isVeg) QuickGreen else Color(0xFFB91C1C)
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(3.dp),
                            border = BorderStroke(1.2.dp, dietColor),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                                .size(20.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(dietColor, CircleShape)
                                )
                            }
                        }

                        // Interactive Three.js 3D Studio Launch Pill bottom-right
                        Surface(
                            onClick = onOpen3DStudio,
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF0E291E),
                            border = BorderStroke(1.dp, Color(0xFF285C45)),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .height(38.dp)
                                .testTag("product_detail_3d_view_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ViewInAr,
                                    contentDescription = "Inspect product in interactive 3D studio",
                                    tint = Color(0xFF4ADE80),
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "3D View",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }

                        if (!selectedVariant.isInStock) {
                            Surface(
                                color = Color.White.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, QuickMuted.copy(alpha = 0.45f)),
                                modifier = Modifier.align(Alignment.Center)
                            ) {
                                Text(
                                    text = "OUT OF STOCK",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF374151),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Interactive Thumbnail Strip (Front Pack + Back Pack when available + Freshness + Savings)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(gallerySlides.indices.toList()) { idx ->
                            val slideKey = gallerySlides[idx]
                            val active = safeSlideIndex == idx
                            Surface(
                                onClick = { selectedGalleryIndex = idx },
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                border = BorderStroke(
                                    width = if (active) 1.8.dp else 1.dp,
                                    color = if (active) QuickGreen else Color(0xFFD1D5DB)
                                ),
                                modifier = Modifier
                                    .size(60.dp)
                                    .testTag("detail_gallery_thumb_${slideKey.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                    when (slideKey) {
                                        "Front", "Product" -> ProductVisual(
                                            imageKey = product.imageKey,
                                            colorHex = product.colorHex,
                                            iconSize = 24.dp,
                                            imageUrl = product.imageUrl,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        "Back" -> backDrawableRes?.let { resId ->
                                            Image(
                                                painter = painterResource(id = resId),
                                                contentDescription = "Back pack view",
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        "Side" -> sideDrawableRes?.let { resId ->
                                            Image(
                                                painter = painterResource(id = resId),
                                                contentDescription = "Side pack view",
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        "Freshness" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Rounded.Bolt,
                                                contentDescription = "Freshness highlight",
                                                tint = QuickGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text("${etaMinutes}m", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = QuickGreenDark)
                                        }
                                        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            val pct = if (selectedVariant.marginPercent > 0.0) {
                                                selectedVariant.marginPercent.roundToInt()
                                            } else {
                                                selectedVariant.discountPercent
                                            }
                                            Text(
                                                text = "$pct%",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = QuickGold
                                            )
                                            Text(
                                                text = if (selectedVariant.marginPercent > 0.0) "Margin" else "OFF",
                                                fontSize = 9.sp,
                                                color = QuickMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
            }

            // Delivery ETA + Brand Badge + Rating Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocalShipping,
                            contentDescription = "Delivery speed",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Get it in $etaMinutes mins",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = QuickGreen,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${product.rating}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = QuickAmber,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${product.reviewCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickMuted
                        )
                    }
                }
            }

            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 6.dp)
            }

            // Size Variants Selector
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Select Pack Size",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(product.variants, key = { it.id }) { variant ->
                            val isSelected = variant.id == selectedVariant.id
                            val varRate = FormatUtils.unitRateLabel(variant.sellingPrice, variant.label)
                            Surface(
                                modifier = Modifier
                                    .width(156.dp)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedVariantId = variant.id
                                    }
                                    .testTag("variant_chip_${variant.id}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 1.8.dp else 1.dp,
                                    color = if (isSelected) QuickGreen else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = variant.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (variant.discountPercent > 0) {
                                            Text(
                                                text = "${variant.discountPercent}% OFF",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = QuickBlue
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = FormatUtils.inr(variant.sellingPrice),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        if (variant.mrp > variant.sellingPrice) {
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = FormatUtils.inr(variant.mrp),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = QuickMuted,
                                                textDecoration = TextDecoration.LineThrough
                                            )
                                        }
                                    }
                                    if (varRate != null) {
                                        Text(
                                            text = varRate,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = QuickMuted
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (variant.isInStock) {
                                            if (variant.marginPercent > 0.0) {
                                                "Margin ${variant.marginPercent.roundToInt()}% • ${variant.stock} left"
                                            } else {
                                                "${variant.stock} in stock"
                                            }
                                        } else {
                                            "Out of stock"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (variant.isInStock) QuickGreen else QuickRed
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 6.dp)
            }

            item(key = "detail_ai_insight_card") {
                ProductAiInsightCard(
                    productId = product.id,
                    state = aiInsightState,
                    onGenerateClick = onGenerateAiInsight,
                    onPairingClick = onSimilarProductClick,
                    onAddPairing = onAiPairingAddClick
                )
            }

            // About this product collapsible card matching Screenshot 1
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { aboutExpanded = !aboutExpanded }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "About this product",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (aboutExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Toggle about this product",
                            tint = QuickMuted
                        )
                    }
                    AnimatedVisibility(visible = aboutExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = product.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (brand != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clickable(onClick = onSeeMoreBrandClick)
                                        .padding(vertical = 2.dp)
                                ) {
                                    BrandVisualIcon(brand = brand, size = 24.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Manufacturer: ${brand.name}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(brand.colorHex)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ratings & Reviews
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ratings & Customer Reviews",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    product.reviews.forEach { review ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = review.authorName,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        if (review.isVerified) {
                                            Spacer(Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = "Verified buyer",
                                                tint = QuickGreen,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        color = QuickGreenContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${review.rating}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = QuickGreen
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = QuickGreen,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = review.comment,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = review.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QuickMuted
                                )
                            }
                        }
                    }
                }
            }

            // Similar Products Carousel
            if (similarProducts.isNotEmpty()) {
                item(key = "detail_similar_divider") {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 6.dp)
                }
                item(key = "detail_similar_products_section") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("detail_similar_products_section"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Similar Products You May Like",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${similarProducts.size} picks",
                                style = MaterialTheme.typography.labelMedium,
                                color = QuickGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(similarProducts, key = { "sim_${it.id}" }) { sim ->
                                val simVar = sim.defaultVariant
                                Surface(
                                    onClick = { onSimilarProductClick(sim) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .width(148.dp)
                                        .testTag("detail_similar_card_${sim.id}")
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(94.dp)
                                        ) {
                                            ProductVisual(
                                                imageKey = sim.imageKey,
                                                colorHex = sim.colorHex,
                                                iconSize = 40.dp,
                                                imageUrl = sim.imageUrl,
                                                brandName = sim.subBrand,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            if (simVar.discountPercent > 0) {
                                                Surface(
                                                    color = QuickGreen,
                                                    shape = RoundedCornerShape(4.dp),
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(2.dp)
                                                ) {
                                                    Text(
                                                        text = "${simVar.discountPercent}% OFF",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = sim.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            minLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = simVar.label,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = FormatUtils.inr(simVar.sellingPrice),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (simVar.mrp > simVar.sellingPrice) {
                                                    Text(
                                                        text = FormatUtils.inr(simVar.mrp),
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        textDecoration = TextDecoration.LineThrough
                                                    )
                                                }
                                            }
                                            Surface(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    onSimilarAddClick(sim)
                                                },
                                                shape = CircleShape,
                                                color = QuickGreen,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .testTag("detail_similar_add_${sim.id}")
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Add,
                                                        contentDescription = "Add ${sim.name}",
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
                }
            }
        }
    }
}
