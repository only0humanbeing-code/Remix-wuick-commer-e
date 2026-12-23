package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.QuickGreen
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

data class CashbackOfferTier(
    val id: String,
    val cashbackAmount: Int,
    val minOrderAmount: Int,
    val showInfoBadge: Boolean = false,
    val termsText: String
)

object CartCashbackOffersCatalog {
    val tiers: List<CashbackOfferTier> = listOf(
        CashbackOfferTier(
            id = "cashback_100",
            cashbackAmount = 100,
            minOrderAmount = 1299,
            showInfoBadge = false,
            termsText = "Collect before placing your order to earn ₹100 instant wallet cashback on orders of ₹1,299 or more."
        ),
        CashbackOfferTier(
            id = "cashback_200",
            cashbackAmount = 200,
            minOrderAmount = 2599,
            showInfoBadge = false,
            termsText = "Collect before placing your order to earn ₹200 total cashback on orders of ₹2,599 or more."
        ),
        CashbackOfferTier(
            id = "cashback_300",
            cashbackAmount = 300,
            minOrderAmount = 3799,
            showInfoBadge = true,
            termsText = "Collect before checkout to earn ₹300 total cashback on orders of ₹3,799 or more. Highest unlocked collected slab applies automatically per order."
        )
    )

    fun highestUnlockedCollectedTier(
        cartSubtotal: Double,
        collectedOfferIds: Set<String>
    ): CashbackOfferTier? {
        return tiers
            .filter { it.id in collectedOfferIds && cartSubtotal >= it.minOrderAmount }
            .maxByOrNull { it.cashbackAmount }
    }

    fun nextUnreachedTier(cartSubtotal: Double): CashbackOfferTier? {
        return tiers.firstOrNull { cartSubtotal < it.minOrderAmount }
    }
}

private val OfferAmberText = Color(0xFFC26A00)
private val OfferMintTrack = Color(0xFFD5F5E3)
private val OfferMintProgress = Color(0xFF16A34A)
private val OfferCollectYellow = Color(0xFFFFD814)
private val OfferCollectedBg = Color(0xFFF3F4F6)
private val OfferCollectedText = Color(0xFF9CA3AF)
private val OfferSheetBgLight = Color(0xFFF3F4F6)
private val OfferInk = Color(0xFF111827)

private fun formatRupeeNumber(amount: Int): String {
    return NumberFormat.getIntegerInstance(Locale("en", "IN")).format(amount.coerceAtLeast(0))
}

/**
 * Sleek Home page Cashback & Cart Offers entry bar showing live progress toward
 * Free Delivery and ₹100 / ₹200 / ₹300 cashback slabs, opening the full Cart Offers modal.
 */
@Composable
fun HomeCashbackOffersCard(
    cartSubtotal: Double,
    freeDeliveryThreshold: Double,
    baseDeliveryFee: Double,
    collectedOfferIds: Set<String>,
    onOpenOffersClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val effectiveThreshold = freeDeliveryThreshold.roundToInt().coerceAtLeast(1)
    val effectiveDeliveryFee = baseDeliveryFee.roundToInt().coerceAtLeast(1)
    val unlockedCashback = remember(cartSubtotal, collectedOfferIds) {
        CartCashbackOffersCatalog.highestUnlockedCollectedTier(cartSubtotal, collectedOfferIds)
    }
    val nextCashback = remember(cartSubtotal) {
        CartCashbackOffersCatalog.nextUnreachedTier(cartSubtotal)
    }
    val freeDeliveryRemaining = ceil((effectiveThreshold - cartSubtotal).coerceAtLeast(0.0)).toInt()
    val collectedCount = collectedOfferIds.size

    val highlightAmount = unlockedCashback?.cashbackAmount ?: nextCashback?.cashbackAmount ?: 300
    val highlightTarget = unlockedCashback?.minOrderAmount ?: nextCashback?.minOrderAmount ?: 3799
    val progress = (cartSubtotal / highlightTarget.toDouble()).toFloat().coerceIn(0f, 1f)

    val headlineText = when {
        unlockedCashback != null ->
            "₹${unlockedCashback.cashbackAmount} cashback unlocked!"
        cartSubtotal <= 0.0 ->
            "Free delivery & up to ₹300 cashback"
        freeDeliveryRemaining > 0 ->
            "Shop for ₹${formatRupeeNumber(freeDeliveryRemaining)} more for Free delivery"
        nextCashback != null -> {
            val rem = ceil((nextCashback.minOrderAmount - cartSubtotal).coerceAtLeast(0.0)).toInt()
            "Shop for ₹${formatRupeeNumber(rem)} more for ₹${nextCashback.cashbackAmount} cashback"
        }
        else -> "Free delivery & ₹300 cashback unlocked!"
    }

    val subText = when {
        collectedCount == CartCashbackOffersCatalog.tiers.size ->
            "All 3 cashback offers collected • Tap to view cart offers"
        collectedCount > 0 ->
            "$collectedCount of ${CartCashbackOffersCatalog.tiers.size} cashback offers collected • Tap to collect more"
        else ->
            "Collect ₹100, ₹200 & ₹300 cashback offers on your cart"
    }

    val ctaLabel = if (collectedCount >= CartCashbackOffersCatalog.tiers.size) "View" else "Collect"

    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val amberAccent = if (isDark) Color(0xFFFBBF24) else OfferAmberText
    val cardBorderColor = if (isDark) Color(0xFFB45309).copy(alpha = 0.65f) else Color(0xFFFDE68A)
    val cardGradientStart = if (isDark) Color(0xFF422006).copy(alpha = 0.55f) else Color(0xFFFFFBEB)
    val greenAccent = colorScheme.primary

    Surface(
        onClick = onOpenOffersClick,
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, cardBorderColor),
        shadowElevation = 1.5.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_cashback_offers_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            cardGradientStart,
                            colorScheme.surface
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GoldCashbackCoinBadge(
                amount = highlightAmount,
                progress = progress,
                isUnlocked = unlockedCashback != null,
                badgeSize = 48.dp
            )

            Spacer(Modifier.width(11.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "CART OFFERS",
                        fontSize = 10.sp,
                        letterSpacing = 0.7.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = amberAccent
                    )
                    if (collectedCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = greenAccent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "$collectedCount Collected",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = greenAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                            )
                        }
                    } else if (freeDeliveryRemaining == 0 && cartSubtotal > 0.0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = greenAccent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "Free Delivery",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = greenAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                Text(
                    text = headlineText,
                    fontSize = 13.5.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subText,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    color = if (unlockedCashback != null) greenAccent else amberAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (ctaLabel == "Collect") OfferCollectYellow else greenAccent.copy(alpha = 0.16f),
                shadowElevation = if (ctaLabel == "Collect") 1.dp else 0.dp,
                modifier = Modifier.height(36.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Text(
                        text = ctaLabel,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (ctaLabel == "Collect") OfferInk else greenAccent
                    )
                }
            }
        }
    }
}

/**
 * Full Cart Offers & Cashback bottom modal matching the clean floating close-button +
 * rounded sheet + white offer cards + yellow Collect / muted Collected pill flow.
 */
@Composable
fun CartOffersCashbackModal(
    cartSubtotal: Double,
    freeDeliveryThreshold: Double,
    baseDeliveryFee: Double,
    collectedOfferIds: Set<String>,
    onCollectOffer: (offerId: String, amount: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val effectiveThreshold = freeDeliveryThreshold.roundToInt().coerceAtLeast(1)
    val effectiveDeliveryFee = baseDeliveryFee.roundToInt().coerceAtLeast(1)
    val freeDeliveryRemaining = ceil((effectiveThreshold - cartSubtotal).coerceAtLeast(0.0)).toInt()
    val freeDeliveryProgress = (cartSubtotal / effectiveThreshold.toDouble()).toFloat().coerceIn(0f, 1f)
    val isFreeDeliveryUnlocked = freeDeliveryRemaining == 0

    val sheetSurfaceBg = if (MaterialTheme.colorScheme.background.red < 0.2f) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        OfferSheetBgLight
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.52f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .testTag("cart_offers_modal"),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                // Floating Circular Black Close Button right above sheet center
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color(0xFF0A0A0A),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("cart_offers_close_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close cart offers",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Rounded-Top Cart Offers Sheet
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = sheetSurfaceBg,
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // "CART OFFERS ──────────────────────" Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CART OFFERS",
                                fontSize = 13.sp,
                                letterSpacing = 0.9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(12.dp))
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline,
                                thickness = 1.dp,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Card 1: Free Delivery Offer Card
                        FreeDeliveryOfferCard(
                            remainingAmount = freeDeliveryRemaining,
                            deliveryFee = effectiveDeliveryFee,
                            progress = freeDeliveryProgress,
                            isUnlocked = isFreeDeliveryUnlocked
                        )

                        // Cards 2..4: Total ₹100 / ₹200 / ₹300 Cashback Offer Cards
                        CartCashbackOffersCatalog.tiers.forEach { tier ->
                            val remaining = ceil((tier.minOrderAmount - cartSubtotal).coerceAtLeast(0.0)).toInt()
                            val tierProgress = (cartSubtotal / tier.minOrderAmount.toDouble()).toFloat().coerceIn(0f, 1f)
                            val isCollected = tier.id in collectedOfferIds
                            val isUnlocked = remaining == 0

                            CashbackTierOfferCard(
                                tier = tier,
                                remainingAmount = remaining,
                                progress = tierProgress,
                                isUnlocked = isUnlocked,
                                isCollected = isCollected,
                                onCollectClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onCollectOffer(tier.id, tier.cashbackAmount)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FreeDeliveryOfferCard(
    remainingAmount: Int,
    deliveryFee: Int,
    progress: Float,
    isUnlocked: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val amberAccent = if (isDark) Color(0xFFFBBF24) else OfferAmberText
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        shadowElevation = 1.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_offer_free_delivery")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FreeDeliveryScooterBadge(
                progress = progress,
                isUnlocked = isUnlocked,
                badgeSize = 52.dp
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Free delivery",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (isUnlocked) {
                        "Unlocked! You save ₹$deliveryFee on delivery"
                    } else {
                        "Shop for ₹${formatRupeeNumber(remainingAmount)} more to save ₹$deliveryFee on delivery"
                    },
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    fontWeight = if (isUnlocked) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isUnlocked) colorScheme.primary else amberAccent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isUnlocked) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colorScheme.primary.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Unlocked",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Applied",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CashbackTierOfferCard(
    tier: CashbackOfferTier,
    remainingAmount: Int,
    progress: Float,
    isUnlocked: Boolean,
    isCollected: Boolean,
    onCollectClick: () -> Unit
) {
    var showTerms by remember(tier.id) { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val amberAccent = if (isDark) Color(0xFFFBBF24) else OfferAmberText

    val pillBg by animateColorAsState(
        targetValue = if (isCollected) {
            if (isDark) colorScheme.surfaceVariant else OfferCollectedBg
        } else {
            OfferCollectYellow
        },
        animationSpec = tween(200),
        label = "cashback_pill_bg_${tier.id}"
    )
    val pillTextColor by animateColorAsState(
        targetValue = if (isCollected) {
            if (isDark) colorScheme.onSurfaceVariant else OfferCollectedText
        } else {
            OfferInk
        },
        animationSpec = tween(200),
        label = "cashback_pill_txt_${tier.id}"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_offer_card_${tier.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldCashbackCoinBadge(
                    amount = tier.cashbackAmount,
                    progress = progress,
                    isUnlocked = isUnlocked,
                    badgeSize = 52.dp
                )

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Total ₹${tier.cashbackAmount} cashback",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (tier.showInfoBadge) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF6B7280))
                                    .clickable(
                                        role = Role.Button,
                                        onClick = { showTerms = !showTerms }
                                    )
                                    .semantics {
                                        contentDescription = "Cashback terms for ₹${tier.cashbackAmount}"
                                    }
                                    .testTag("cashback_info_${tier.id}")
                            ) {
                                Text(
                                    text = "i",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(3.dp))

                    val subtitle = when {
                        isUnlocked && isCollected ->
                            "Unlocked! ₹${tier.cashbackAmount} cashback ready at checkout"
                        isUnlocked ->
                            "Unlocked! Tap Collect to claim ₹${tier.cashbackAmount}"
                        else ->
                            "Shop for ₹${formatRupeeNumber(remainingAmount)} more to unlock"
                    }

                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = if (isUnlocked) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isUnlocked) colorScheme.primary else amberAccent,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(10.dp))

                Surface(
                    onClick = {
                        if (!isCollected) {
                            onCollectClick()
                        }
                    },
                    enabled = !isCollected,
                    shape = RoundedCornerShape(999.dp),
                    color = pillBg,
                    shadowElevation = if (isCollected) 0.dp else 1.dp,
                    modifier = Modifier
                        .widthIn(min = 96.dp)
                        .height(40.dp)
                        .testTag(if (isCollected) "cashback_collected_${tier.id}" else "cashback_collect_${tier.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = if (isCollected) "Collected" else "Collect",
                            fontSize = 14.sp,
                            fontWeight = if (isCollected) FontWeight.SemiBold else FontWeight.Bold,
                            color = pillTextColor
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showTerms,
                enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Text(
                        text = tier.termsText,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CircularOfferProgressRing(
    progress: Float,
    badgeSize: Dp,
    content: @Composable () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "offer_ring_progress"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(badgeSize)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 3.2.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            // Soft mint-green outer progress track
            drawArc(
                color = OfferMintTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // Live emerald progress arc
            if (animatedProgress > 0.005f) {
                drawArc(
                    color = OfferMintProgress,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = Color.White,
            modifier = Modifier.size(badgeSize - 9.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}

@Composable
private fun FreeDeliveryScooterBadge(
    progress: Float,
    isUnlocked: Boolean,
    badgeSize: Dp = 52.dp
) {
    CircularOfferProgressRing(
        progress = if (isUnlocked) 1f else progress,
        badgeSize = badgeSize
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.DeliveryDining,
                contentDescription = "Free delivery",
                tint = if (isUnlocked) QuickGreen else Color(0xFFDC2626),
                modifier = Modifier.size(badgeSize * 0.50f)
            )
        }
    }
}

@Composable
private fun GoldCashbackCoinBadge(
    amount: Int,
    progress: Float,
    isUnlocked: Boolean,
    badgeSize: Dp = 52.dp
) {
    CircularOfferProgressRing(
        progress = if (isUnlocked) 1f else progress,
        badgeSize = badgeSize
    ) {
        val coinDiameter = badgeSize - 15.dp
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(coinDiameter)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                // Outer golden coin body
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFEA61),
                            Color(0xFFF5B700),
                            Color(0xFFD97706)
                        ),
                        center = Offset(center.x * 0.8f, center.y * 0.75f),
                        radius = radius * 1.25f
                    ),
                    radius = radius,
                    center = center
                )
                // Subtle embossed inner gold rim
                drawCircle(
                    color = Color(0xFFFEF08A).copy(alpha = 0.85f),
                    radius = radius * 0.80f,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFFB45309).copy(alpha = 0.28f),
                    radius = radius * 0.94f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            Text(
                text = "$amount",
                fontSize = if (badgeSize >= 50.dp) 12.sp else 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF78350F),
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
