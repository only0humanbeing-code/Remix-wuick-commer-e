package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CartSummary
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenDark
import com.example.util.FormatUtils
import kotlinx.coroutines.delay

@Composable
fun FloatingMiniCartButton(
    visible: Boolean,
    cartSummary: CartSummary,
    onCheckoutClick: () -> Unit,
    onViewCartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Subtle spring pulse whenever item count changes so additions feel responsive
    var pulseActive by remember { mutableStateOf(false) }
    LaunchedEffect(cartSummary.totalCount) {
        if (cartSummary.totalCount > 0) {
            pulseActive = true
            delay(140)
            pulseActive = false
        }
    }
    val pulseScale by animateFloatAsState(
        targetValue = if (pulseActive) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mini_cart_pulse"
    )

    AnimatedVisibility(
        visible = visible && cartSummary.totalCount > 0,
        enter = slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(tween(180)),
        exit = slideOutVertically(
            targetOffsetY = { it / 2 },
            animationSpec = tween(160)
        ) + fadeOut(tween(140)),
        modifier = modifier
    ) {
        val itemLabel = if (cartSummary.totalCount == 1) "1 Item" else "${cartSummary.totalCount} Items"
        val priceLabel = FormatUtils.inr(cartSummary.grandTotal)
        val previewItems = remember(cartSummary.items) { cartSummary.items.take(3) }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                }
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(QuickGreenDark, QuickGreen)
                    )
                )
                .clickable(
                    role = Role.Button,
                    onClick = onCheckoutClick
                )
                .semantics {
                    contentDescription = "Mini cart with $itemLabel totaling $priceLabel. Tap to proceed to checkout."
                }
                .testTag("floating_view_cart_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Stacked mini product thumbnails (tap to review full Cart) + Count & Total
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                role = Role.Button,
                                onClick = onViewCartClick
                            )
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .testTag("floating_mini_cart_view_cart_btn"),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (previewItems.isNotEmpty()) {
                            val stackWidth = (36 + (previewItems.size - 1) * 16).dp
                            Box(
                                modifier = Modifier
                                    .width(stackWidth)
                                    .height(38.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                previewItems.forEachIndexed { index, cartItem ->
                                    Box(
                                        modifier = Modifier
                                            .offset(x = (index * 16).dp)
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .border(1.5.dp, QuickGreenDark, CircleShape)
                                            .padding(3.dp)
                                    ) {
                                        ProductVisual(
                                            imageKey = cartItem.product.imageKey,
                                            colorHex = cartItem.product.colorHex,
                                            imageUrl = cartItem.product.imageUrl,
                                            iconSize = 16.dp,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBag,
                                    contentDescription = "Open cart",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = "$itemLabel • $priceLabel",
                            transitionSpec = {
                                fadeIn(tween(150)).togetherWith(fadeOut(tween(120)))
                            },
                            label = "mini_cart_price_count"
                        ) { summaryText ->
                            Text(
                                text = summaryText,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val subtext = when {
                            cartSummary.deliveryFee <= 0.0 && cartSummary.itemSavings > 0.0 ->
                                "FREE delivery • Saved ${FormatUtils.inr(cartSummary.itemSavings)}"
                            cartSummary.deliveryFee <= 0.0 ->
                                "FREE delivery unlocked"
                            cartSummary.itemSavings > 0.0 ->
                                "Saved ${FormatUtils.inr(cartSummary.itemSavings)} • +${FormatUtils.inr(cartSummary.amountForFreeDelivery)} for FREE delivery"
                            else ->
                                "Add ${FormatUtils.inr(cartSummary.amountForFreeDelivery)} for FREE delivery"
                        }
                        Text(
                            text = subtext,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Right: Prominent Checkout CTA pill (48dp touch-friendly height)
                Surface(
                    onClick = onCheckoutClick,
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("floating_fast_checkout_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Checkout",
                            style = MaterialTheme.typography.labelLarge,
                            color = QuickGreenDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Proceed to checkout",
                            tint = QuickGreenDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
