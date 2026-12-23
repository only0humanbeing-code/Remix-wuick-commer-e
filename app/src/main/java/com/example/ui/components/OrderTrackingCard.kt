package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickBlue
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickGreenLight
import com.example.ui.theme.QuickGreenOnContainer
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickRed
import com.example.ui.theme.QuickRedContainer
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import com.example.ui.theme.QuickSurfaceVariant
import com.example.util.FormatUtils
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Canonical 4-stage order delivery journey from Placed to Delivered.
 */
enum class OrderTrackingStage(
    val status: OrderStatus,
    val label: String,
    val shortLabel: String,
    val headline: String,
    val description: String,
    val icon: ImageVector
) {
    PLACED(
        status = OrderStatus.PLACED,
        label = "Placed",
        shortLabel = "Placed",
        headline = "Order Placed",
        description = "Confirmed at Metl quick dark store — assigning a picker now",
        icon = Icons.Rounded.ReceiptLong
    ),
    PACKING(
        status = OrderStatus.PACKING,
        label = "Packed",
        shortLabel = "Packed",
        headline = "Packing Your Order",
        description = "Freshly picked, quality-checked & sealed for express dispatch",
        icon = Icons.Rounded.Inventory2
    ),
    OUT_FOR_DELIVERY(
        status = OrderStatus.OUT_FOR_DELIVERY,
        label = "Out for Delivery",
        shortLabel = "On the way",
        headline = "Out for Delivery",
        description = "Delivery partner is heading to your doorstep right now",
        icon = Icons.Rounded.LocalShipping
    ),
    DELIVERED(
        status = OrderStatus.DELIVERED,
        label = "Delivered",
        shortLabel = "Delivered",
        headline = "Order Delivered",
        description = "Safely handed over at your doorstep",
        icon = Icons.Rounded.CheckCircle
    )
}

fun OrderStatus.isActiveDelivery(): Boolean =
    this == OrderStatus.PLACED ||
        this == OrderStatus.PACKING ||
        this == OrderStatus.OUT_FOR_DELIVERY

fun orderTrackingStepIndex(status: OrderStatus): Int = when (status) {
    OrderStatus.PLACED -> 0
    OrderStatus.PACKING -> 1
    OrderStatus.OUT_FOR_DELIVERY -> 2
    OrderStatus.DELIVERED, OrderStatus.RETURNED -> 3
    OrderStatus.CANCELLED -> -1
}

/**
 * Normalized [0f..1f] progress along the 4-stage delivery bar from Placed (25%) to Delivered (100%).
 */
fun orderTrackingProgress(status: OrderStatus): Float = when (status) {
    OrderStatus.PLACED -> 0.25f
    OrderStatus.PACKING -> 0.50f
    OrderStatus.OUT_FOR_DELIVERY -> 0.75f
    OrderStatus.DELIVERED, OrderStatus.RETURNED -> 1.0f
    OrderStatus.CANCELLED -> 0.0f
}

fun activeDeliveryOrders(orders: List<OrderRecord>): List<OrderRecord> =
    orders
        .filter { it.status.isActiveDelivery() }
        .sortedByDescending { it.createdAtMillis }

fun formatLiveEtaCountdown(expectedDeliveryMillis: Long, nowMillis: Long): String {
    if (expectedDeliveryMillis <= 0L) return "Arriving soon"
    val remainingSeconds = ((expectedDeliveryMillis - nowMillis) / 1000L).coerceAtLeast(0L)
    if (remainingSeconds == 0L) return "Arriving now"
    if (remainingSeconds < 60L) return "In ${remainingSeconds}s"
    val minutes = remainingSeconds / 60L
    val seconds = remainingSeconds % 60L
    if (minutes < 60L) {
        val secPadded = seconds.toString().padStart(2, '0')
        return "In ${minutes}m ${secPadded}s"
    }
    val hours = minutes / 60L
    val remMins = minutes % 60L
    return if (remMins > 0L) "ETA ${hours}h ${remMins}m" else "ETA ${hours}h"
}

@Composable
private fun rememberLiveClockMillis(enabled: Boolean): Long {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(enabled) {
        if (!enabled) return@LaunchedEffect
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }
    return nowMillis
}

@Composable
private fun LivePulseBeacon(
    dotColor: Color = Color.White,
    ringColor: Color = QuickAmber,
    size: Dp = 8.dp
) {
    val transition = rememberInfiniteTransition(label = "live_order_pulse")
    val ringScale by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring_scale"
    )
    val ringAlpha by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring_alpha"
    )

    Box(
        modifier = Modifier.size(size * 2),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .scale(ringScale)
                .clip(CircleShape)
                .background(ringColor.copy(alpha = ringAlpha))
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(dotColor)
        )
    }
}

/**
 * Full real-time Order Tracking component for OrderDetailScreen.
 * Displays live status, ticking ETA countdown, animated horizontal progress bar
 * from 'Placed' to 'Delivered', and 4-step milestone timeline with timestamps.
 */
@Composable
fun OrderTrackingCard(
    order: OrderRecord,
    modifier: Modifier = Modifier
) {
    val isActive = order.status.isActiveDelivery()
    val isCancelled = order.status == OrderStatus.CANCELLED
    val isReturned = order.status == OrderStatus.RETURNED
    val nowMillis = rememberLiveClockMillis(enabled = isActive)
    val stepIndex = orderTrackingStepIndex(order.status)
    val targetProgress = orderTrackingProgress(order.status)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "order_tracking_progress"
    )

    val currentStage = OrderTrackingStage.entries.getOrNull(stepIndex.coerceIn(0, 3))
        ?: OrderTrackingStage.PLACED
    val etaText = remember(order.expectedDeliveryMillis, nowMillis, order.status) {
        when {
            isActive -> formatLiveEtaCountdown(order.expectedDeliveryMillis, nowMillis)
            order.status == OrderStatus.DELIVERED -> order.deliveredAtMillis?.let {
                "Delivered ${FormatUtils.formatCompactDateTime(it)}"
            } ?: "Delivered"
            isReturned -> "Return Processed"
            else -> "Cancelled"
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) QuickGreen.copy(alpha = 0.45f) else QuickOutline
        ),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("order_tracking_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Live Status Header Banner
            val headerBrush = when {
                isCancelled -> Brush.linearGradient(listOf(Color(0xFFB91C1C), QuickRed))
                isReturned -> Brush.linearGradient(listOf(Color(0xFF991B1B), QuickRed))
                order.status == OrderStatus.OUT_FOR_DELIVERY ->
                    Brush.linearGradient(listOf(QuickGreenDark, Color(0xFF15803D), QuickGreen))
                else -> Brush.linearGradient(listOf(QuickGreenDark, QuickGreen))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBrush)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isActive) {
                                LivePulseBeacon(
                                    dotColor = QuickAmber,
                                    ringColor = QuickAmber,
                                    size = 7.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isCancelled) Icons.Rounded.Cancel else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = when {
                                    isActive -> "LIVE DELIVERY TRACKING"
                                    isCancelled -> "ORDER CANCELLED"
                                    isReturned -> "ORDER RETURNED"
                                    else -> "DELIVERY COMPLETED"
                                },
                                fontSize = 11.sp,
                                letterSpacing = 0.6.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White.copy(alpha = 0.94f)
                            )
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                            modifier = Modifier.testTag("order_tracking_eta_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = if (isActive) QuickAmber else Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = etaText,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Text(
                        text = when {
                            isCancelled -> "Order Cancelled"
                            isReturned -> "Order Returned"
                            else -> currentStage.headline
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.testTag("order_tracking_status_title")
                    )

                    Text(
                        text = when {
                            isCancelled -> "Placed on ${FormatUtils.formatCompactDateTime(order.createdAtMillis)}. Tap Reorder All to buy these items again."
                            isReturned -> order.returnReason.ifBlank { "Your return has been completed and refunded." }
                            else -> currentStage.description
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.90f),
                        lineHeight = 17.sp
                    )
                }
            }

            // 2. Progress Bar + 4-Stage Milestone Timeline
            if (isCancelled) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = QuickRedContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = "Cancelled",
                            tint = QuickRed,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Delivery stopped before completion. Stock has been restored and any prepaid wallet amount was refunded.",
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickSlateSecondary
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Placed -> Delivered Linear Progress Bar with Step Summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Placed",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = QuickGreenDark
                        )
                        Surface(
                            color = if (isReturned) QuickRedContainer else QuickGreenContainer,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "Step ${stepIndex + 1} of 4 • ${(animatedProgress * 100f).roundToInt()}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isReturned) QuickRed else QuickGreenOnContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = if (isReturned) "Returned" else "Delivered",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (stepIndex >= 3) {
                                if (isReturned) QuickRed else QuickGreenDark
                            } else {
                                QuickMuted
                            }
                        )
                    }

                    AnimatedOrderProgressBar(
                        progress = animatedProgress,
                        isActive = isActive,
                        isReturned = isReturned,
                        height = 10.dp,
                        statusDescription = "Order status: ${order.status.displayName}, ${(animatedProgress * 100f).roundToInt()} percent complete",
                        modifier = Modifier.testTag("order_tracking_progress_bar")
                    )

                    // 4-Step Milestone Icons + Connector Row
                    val placedTime = FormatUtils.formatCompactDateTime(order.createdAtMillis)
                    val packedTime = FormatUtils.formatCompactDateTime(order.createdAtMillis + 300_000L)
                    val outTime = FormatUtils.formatCompactDateTime(order.createdAtMillis + 600_000L)
                    val finalTime = order.deliveredAtMillis?.let { FormatUtils.formatCompactDateTime(it) }
                        ?: order.expectedDeliveryMillis.takeIf { it > 0L }?.let {
                            "ETA ${FormatUtils.formatTimeOnly(it)}"
                        }

                    val stepSubtitles = listOf(
                        placedTime,
                        if (stepIndex >= 1) packedTime else null,
                        if (stepIndex >= 2) outTime else null,
                        if (stepIndex >= 3 || isActive) finalTime else null
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OrderTrackingStage.entries.forEachIndexed { index, stage ->
                            val completed = stepIndex > index || (stepIndex == 3 && index == 3)
                            val active = stepIndex == index && isActive
                            val isFinalReturned = index == 3 && isReturned

                            val nodeBg = when {
                                isFinalReturned -> QuickRed
                                completed -> QuickGreen
                                active -> QuickGreenContainer
                                else -> QuickSurfaceVariant
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(nodeBg)
                                    .then(
                                        if (active) {
                                            Modifier.border(2.5.dp, QuickGreen, CircleShape)
                                        } else if (!completed && !isFinalReturned) {
                                            Modifier.border(1.dp, QuickOutline, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("order_tracking_step_${stage.status.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isFinalReturned -> Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Returned",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    completed -> Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "${stage.label} completed",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    active -> Icon(
                                        imageVector = stage.icon,
                                        contentDescription = "${stage.label} in progress",
                                        tint = QuickGreenDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    else -> Icon(
                                        imageVector = stage.icon,
                                        contentDescription = "${stage.label} pending",
                                        tint = QuickMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            if (index < OrderTrackingStage.entries.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.dp)
                                        .background(
                                            color = if (index < stepIndex) QuickGreen else QuickOutline,
                                            shape = RoundedCornerShape(2.dp)
                                        )
                                )
                            }
                        }
                    }

                    // 4-Step Labels + Timestamps
                    Row(modifier = Modifier.fillMaxWidth()) {
                        OrderTrackingStage.entries.forEachIndexed { index, stage ->
                            val reached = stepIndex >= index
                            val isCurrent = stepIndex == index && isActive
                            val labelText = if (index == 3 && isReturned) "Returned" else stage.label
                            val align = when (index) {
                                0 -> Alignment.Start
                                3 -> Alignment.End
                                else -> Alignment.CenterHorizontally
                            }
                            val textAlign = when (index) {
                                0 -> TextAlign.Start
                                3 -> TextAlign.End
                                else -> TextAlign.Center
                            }
                            Column(
                                horizontalAlignment = align,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = labelText,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = if (reached) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = when {
                                        isCurrent -> QuickGreenDark
                                        reached -> QuickSlate
                                        else -> QuickMuted
                                    },
                                    textAlign = textAlign,
                                    maxLines = 2
                                )
                                stepSubtitles[index]?.let { sub ->
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = sub,
                                        fontSize = 9.5.sp,
                                        lineHeight = 12.sp,
                                        color = if (isCurrent) QuickGreen else QuickMuted,
                                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                        textAlign = textAlign,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }

                    // Live Sync Footer Strip for Active Orders
                    if (isActive) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = QuickSurfaceVariant,
                            border = BorderStroke(1.dp, QuickOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = QuickGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${order.deliverySlotLabel} • ${order.items.size} item(s)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = QuickSlate,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Live Sync",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = QuickGreen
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
 * Compact, high-visibility Live Order Tracking Banner for HomeScreen and top of OrdersScreen.
 * Shows live delivery status, ETA countdown, and animated progress bar from Placed to Delivered.
 */
@Composable
fun ActiveOrderTrackingBanner(
    order: OrderRecord,
    onTrackClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeOrderCount: Int = 1
) {
    val isActive = order.status.isActiveDelivery()
    val nowMillis = rememberLiveClockMillis(enabled = isActive)
    val stepIndex = orderTrackingStepIndex(order.status)
    val targetProgress = orderTrackingProgress(order.status)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "banner_tracking_progress"
    )
    val currentStage = OrderTrackingStage.entries.getOrNull(stepIndex.coerceIn(0, 3))
        ?: OrderTrackingStage.PLACED
    val etaText = remember(order.expectedDeliveryMillis, nowMillis, isActive) {
        if (isActive) formatLiveEtaCountdown(order.expectedDeliveryMillis, nowMillis) else "Delivered"
    }

    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.2.dp, colorScheme.primary.copy(alpha = 0.50f)),
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onTrackClick)
            .testTag("active_order_tracker_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colorScheme.primaryContainer.copy(alpha = 0.45f),
                            colorScheme.surface
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Top Row: Pulsing LIVE indicator + Stage Headline + ETA Pill + Track CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = QuickGreen,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = currentStage.icon,
                                contentDescription = currentStage.headline,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Surface(
                                color = QuickGreenDark,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    LivePulseBeacon(
                                        dotColor = QuickAmber,
                                        ringColor = QuickAmber,
                                        size = 4.5.dp
                                    )
                                    Text(
                                        text = "LIVE",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = currentStage.headline,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = buildString {
                                append("Order #${order.id} • $etaText")
                                if (activeOrderCount > 1) {
                                    append(" (+${activeOrderCount - 1} more)")
                                }
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    color = QuickGreen,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Track",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open live order tracking",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Animated Progress Bar from Placed -> Delivered
            AnimatedOrderProgressBar(
                progress = animatedProgress,
                isActive = isActive,
                isReturned = false,
                height = 7.dp,
                statusDescription = "Active order ${order.id} status ${order.status.displayName}, ${(animatedProgress * 100f).roundToInt()} percent complete",
                modifier = Modifier.testTag("active_order_progress_bar")
            )

            // Compact 4-Stage Milestone Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OrderTrackingStage.entries.forEachIndexed { idx, stage ->
                    val reached = stepIndex >= idx
                    val isCurrent = stepIndex == idx
                    Text(
                        text = stage.shortLabel,
                        fontSize = 10.5.sp,
                        fontWeight = if (isCurrent) FontWeight.ExtraBold else if (reached) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            isCurrent -> colorScheme.primary
                            reached -> colorScheme.onSurface
                            else -> colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

/**
 * Lightweight inline progress bar from 'Placed' to 'Delivered' for Ongoing order cards
 * in OrdersScreen and the Order Placed confirmation view.
 */
@Composable
fun OrderTrackingMiniProgressBar(
    status: OrderStatus,
    modifier: Modifier = Modifier
) {
    if (status == OrderStatus.CANCELLED) return
    val stepIndex = orderTrackingStepIndex(status)
    val animatedProgress by animateFloatAsState(
        targetValue = orderTrackingProgress(status),
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "mini_tracking_progress"
    )
    val isActive = status.isActiveDelivery()
    val isReturned = status == OrderStatus.RETURNED

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(QuickGreenContainer.copy(alpha = 0.45f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (isActive) {
                    LivePulseBeacon(
                        dotColor = QuickGreen,
                        ringColor = QuickGreen,
                        size = 5.dp
                    )
                }
                Text(
                    text = status.displayName,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = QuickGreenDark
                )
            }
            Text(
                text = "Step ${stepIndex + 1}/4",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = QuickGreenOnContainer
            )
        }

        AnimatedOrderProgressBar(
            progress = animatedProgress,
            isActive = isActive,
            isReturned = isReturned,
            height = 6.dp,
            statusDescription = "Order progress ${status.displayName}, ${(animatedProgress * 100f).roundToInt()} percent",
            modifier = Modifier.testTag("mini_order_progress_bar")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OrderTrackingStage.entries.forEachIndexed { idx, stage ->
                Text(
                    text = if (idx == 3 && isReturned) "Returned" else stage.shortLabel,
                    fontSize = 9.5.sp,
                    fontWeight = if (stepIndex >= idx) FontWeight.Bold else FontWeight.Normal,
                    color = if (stepIndex == idx) QuickGreenDark else if (stepIndex > idx) QuickSlate else QuickMuted
                )
            }
        }
    }
}

@Composable
private fun AnimatedOrderProgressBar(
    progress: Float,
    isActive: Boolean,
    isReturned: Boolean,
    height: Dp,
    statusDescription: String,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    val trackColor = QuickOutline
    val fillBrush = if (isReturned) {
        Brush.horizontalGradient(listOf(QuickRed, Color(0xFFEF4444)))
    } else {
        Brush.horizontalGradient(listOf(QuickGreenDark, QuickGreen, QuickGreenLight))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
            .semantics {
                contentDescription = statusDescription
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = clamped,
                    range = 0f..1f
                )
            }
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(fillBrush)
            ) {
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 2.dp)
                            .size((height - 3.dp).coerceAtLeast(3.dp))
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.92f))
                    )
                }
            }
        }
    }
}
