package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.ElectricMoped
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.repository.DeliveryModeType
import com.example.data.repository.PaymentMethodType
import com.example.model.CartItemDetailed
import com.example.model.OrderRecord
import com.example.model.SavedAddress
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickBlue
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark
import com.example.ui.theme.QuickMuted
import com.example.ui.theme.QuickOutline
import com.example.ui.theme.QuickRed
import com.example.ui.theme.QuickSlate
import com.example.ui.theme.QuickSlateSecondary
import com.example.util.DarkStoreCategorySequencer
import com.example.util.FormatUtils

data class CheckoutCouponOption(
    val code: String,
    val title: String,
    val description: String,
    val minOrder: Double,
    val discountCalculator: (Double) -> Double
)

val checkoutAvailableCoupons = listOf(
    CheckoutCouponOption(
        code = "QUICK10",
        title = "10% OFF up to ₹250",
        description = "Valid on quick-commerce orders above ₹199",
        minOrder = 199.0,
        discountCalculator = { subtotal -> (subtotal * 0.10).coerceAtMost(250.0) }
    ),
    CheckoutCouponOption(
        code = "BULK500",
        title = "Flat ₹500 OFF",
        description = "Wholesale savings on baskets above ₹5,000",
        minOrder = 5000.0,
        discountCalculator = { 500.0 }
    ),
    CheckoutCouponOption(
        code = "FRESH50",
        title = "Flat ₹50 OFF",
        description = "Instant discount on orders above ₹499",
        minOrder = 499.0,
        discountCalculator = { 50.0 }
    )
)

data class UpiAppOption(
    val id: String,
    val name: String,
    val badgeText: String,
    val bgColor: Color,
    val textColor: Color = Color.White
)

val checkoutUpiApps = listOf(
    UpiAppOption("phonepe", "PhonePe", "Pe", Color(0xFF5F259F)),
    UpiAppOption("gpay", "Google Pay", "G", Color(0xFF1A73E8)),
    UpiAppOption("paytm", "Paytm", "Pm", Color(0xFF00BAF2)),
    UpiAppOption("payzapp", "PayZapp", "PZ", Color(0xFF004C8F)),
    UpiAppOption("bhim", "BHIM UPI", "BH", Color(0xFF0F766E))
)

@Composable
fun CheckoutLocationHeaderStrip(
    deliveryMode: DeliveryModeType,
    selectedAddress: SavedAddress?,
    pickupHubAddress: String,
    onChangeAddressClick: () -> Unit,
    onAddAddressClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (deliveryMode == DeliveryModeType.SELF_PICKUP) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (deliveryMode == DeliveryModeType.SELF_PICKUP) {
                            Icons.Outlined.Storefront
                        } else {
                            Icons.Outlined.LocationOn
                        },
                        contentDescription = null,
                        tint = if (deliveryMode == DeliveryModeType.SELF_PICKUP) QuickRed else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (deliveryMode == DeliveryModeType.SELF_PICKUP) {
                        "Pickup From"
                    } else {
                        "Deliver to: ${selectedAddress?.label ?: "Select Address"}"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (deliveryMode == DeliveryModeType.SELF_PICKUP) {
                        pickupHubAddress
                    } else {
                        selectedAddress?.let {
                            "${it.shortSummary}, Ph: ${it.phone}"
                        } ?: "Tap Change or Add New to pick a delivery address"
                    },
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (deliveryMode != DeliveryModeType.SELF_PICKUP) {
                Spacer(Modifier.width(8.dp))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = onChangeAddressClick,
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.testTag("checkout_select_location_button")
                    ) {
                        Text(
                            text = "Change",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onAddAddressClick)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("checkout_add_address_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add new address",
                            tint = QuickGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Add New",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuickGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeliveryModeAndSlotCard(
    deliveryMode: DeliveryModeType,
    etaMinutes: Int,
    expressTimeOption: String,
    selectedDateLabel: String,
    selectedTimeLabel: String,
    totalItemCount: Int,
    deliveryFee: Double,
    onSelectDeliveryMode: (DeliveryModeType) -> Unit,
    onSelectExpressTime: (String) -> Unit,
    onOpenDatePicker: () -> Unit,
    onOpenTimePicker: () -> Unit,
    onViewItemsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Select Delivery Mode",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    onClick = onViewItemsClick,
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.testTag("checkout_view_items_button")
                ) {
                    Text(
                        text = "View $totalItemCount ${if (totalItemCount == 1) "item" else "items"}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "1 Shipment",
                    fontSize = 12.sp,
                    color = QuickSlateSecondary
                )
                Text(
                    text = if (deliveryFee == 0.0 || deliveryMode == DeliveryModeType.SELF_PICKUP) {
                        "Delivery Charge FREE"
                    } else {
                        "Delivery Charge ${FormatUtils.inr(deliveryFee)}"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (deliveryFee == 0.0 || deliveryMode == DeliveryModeType.SELF_PICKUP) {
                        QuickGreen
                    } else {
                        QuickSlate
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            // 1. Express Delivery (10 Mins Quick-Commerce)
            DeliveryModeOptionBlock(
                selected = deliveryMode == DeliveryModeType.EXPRESS,
                icon = Icons.Rounded.ElectricMoped,
                iconTint = QuickGreen,
                iconBg = QuickGreenContainer,
                title = "Express Delivery",
                badge = {
                    DeliveryEtaBadge(
                        etaMinutes = etaMinutes,
                        compact = true,
                        testTagKey = "checkout_express"
                    )
                },
                subtitle = "Fastest doorstep dispatch • Priority rider",
                trailingLabel = if (deliveryFee == 0.0) "FREE" else FormatUtils.inr(deliveryFee),
                trailingColor = QuickGreen,
                onClick = { onSelectDeliveryMode(DeliveryModeType.EXPRESS) },
                testTag = "checkout_mode_express"
            ) {
                // Express timing toggle (Instant 10 mins vs Scheduled Today slot)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val expressOptions = listOf(
                        "In $etaMinutes mins (Instant)",
                        "Today 8:00 PM - 11:00 PM"
                    )
                    expressOptions.forEach { slotOpt ->
                        val active = expressTimeOption == slotOpt
                        Surface(
                            onClick = { onSelectExpressTime(slotOpt) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) QuickGreenContainer else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                1.dp,
                                if (active) QuickGreen else QuickOutline
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (slotOpt.contains("Instant")) Icons.Rounded.Bolt else Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = if (active) QuickGreen else QuickMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = slotOpt,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) QuickGreenDark else QuickSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                color = QuickOutline.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 10.dp)
            )

            // 2. Standard Delivery with Date & Time Slot dropdowns
            DeliveryModeOptionBlock(
                selected = deliveryMode == DeliveryModeType.STANDARD,
                icon = Icons.Outlined.LocalShipping,
                iconTint = QuickBlue,
                iconBg = Color(0xFFEFF6FF),
                title = "Standard Delivery",
                subtitle = "Schedule date & delivery window",
                trailingLabel = "FREE",
                trailingColor = QuickGreen,
                onClick = { onSelectDeliveryMode(DeliveryModeType.STANDARD) },
                testTag = "checkout_mode_standard"
            ) {
                DateAndTimePickerRow(
                    dateLabel = selectedDateLabel,
                    timeLabel = selectedTimeLabel,
                    onDateClick = onOpenDatePicker,
                    onTimeClick = onOpenTimePicker
                )
            }

            HorizontalDivider(
                color = QuickOutline.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 10.dp)
            )

            // 3. Self-Pickup with Date & Time Slot dropdowns + Zero Handling Fee
            DeliveryModeOptionBlock(
                selected = deliveryMode == DeliveryModeType.SELF_PICKUP,
                icon = Icons.Outlined.Storefront,
                iconTint = Color(0xFFDC2626),
                iconBg = Color(0xFFFEF2F2),
                title = "Self-Pickup",
                subtitle = "Collect from Metl quick Hub • Zero handling fee",
                trailingLabel = "FREE",
                trailingColor = QuickGreen,
                onClick = { onSelectDeliveryMode(DeliveryModeType.SELF_PICKUP) },
                testTag = "checkout_mode_self_pickup"
            ) {
                DateAndTimePickerRow(
                    dateLabel = selectedDateLabel,
                    timeLabel = selectedTimeLabel,
                    onDateClick = onOpenDatePicker,
                    onTimeClick = onOpenTimePicker
                )
            }
        }
    }
}

@Composable
private fun DeliveryModeOptionBlock(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    trailingLabel: String,
    trailingColor: Color,
    onClick: () -> Unit,
    testTag: String,
    badge: (@Composable () -> Unit)? = null,
    expandedContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = QuickGreen),
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.width(4.dp))
            Surface(
                color = iconBg,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    badge?.invoke()
                }
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = trailingLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = trailingColor
            )
        }

        AnimatedVisibility(
            visible = selected,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Box(modifier = Modifier.padding(start = 6.dp, end = 4.dp, bottom = 4.dp)) {
                expandedContent()
            }
        }
    }
}

@Composable
private fun DateAndTimePickerRow(
    dateLabel: String,
    timeLabel: String,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onDateClick,
            shape = RoundedCornerShape(9.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, QuickOutline),
            modifier = Modifier
                .weight(0.95f)
                .height(44.dp)
                .testTag("checkout_date_picker_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = "Select date",
                    tint = QuickGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = dateLabel.substringBefore(" ("),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = QuickSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = QuickMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Surface(
            onClick = onTimeClick,
            shape = RoundedCornerShape(9.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, QuickOutline),
            modifier = Modifier
                .weight(1.15f)
                .height(44.dp)
                .testTag("checkout_time_picker_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = "Select time slot",
                    tint = QuickRed,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = timeLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = QuickSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = QuickMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun CheckoutCouponVoucherCard(
    subtotal: Double,
    appliedCouponCode: String?,
    appliedDiscount: Double,
    onApplyCoupon: (String) -> String?,
    onRemoveCoupon: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var codeInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = { expanded = !expanded },
            shape = RoundedCornerShape(14.dp),
            color = if (appliedCouponCode != null) QuickGreenContainer else Color.White,
            border = BorderStroke(
                1.2.dp,
                if (appliedCouponCode != null) QuickGreen else QuickGreen.copy(alpha = 0.55f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("checkout_apply_coupon_toggle")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalOffer,
                    contentDescription = null,
                    tint = QuickGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (appliedCouponCode != null) {
                            "'$appliedCouponCode' applied — Saving ${FormatUtils.inr(appliedDiscount)}"
                        } else {
                            "Apply Coupon / Voucher"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickGreenDark
                    )
                    if (appliedCouponCode == null) {
                        Text(
                            text = "${checkoutAvailableCoupons.size} offers available for your basket",
                            fontSize = 11.5.sp,
                            color = QuickSlateSecondary
                        )
                    }
                }
                if (appliedCouponCode != null) {
                    TextButton(
                        onClick = onRemoveCoupon,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("checkout_remove_coupon_btn")
                    ) {
                        Text("Remove", color = QuickRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                } else {
                    Text(
                        text = if (expanded) "Hide" else "View",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickRed
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = QuickRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, QuickOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = {
                                codeInput = it.uppercase()
                                errorMsg = null
                            },
                            placeholder = { Text("Enter Coupon Code", fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = QuickGreen,
                                unfocusedBorderColor = QuickOutline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checkout_coupon_input")
                        )
                        Button(
                            onClick = {
                                val err = onApplyCoupon(codeInput.trim())
                                errorMsg = err
                                if (err == null) {
                                    codeInput = ""
                                    expanded = false
                                }
                            },
                            enabled = codeInput.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("checkout_coupon_apply_btn")
                        ) {
                            Text("APPLY", fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg.orEmpty(),
                            fontSize = 12.sp,
                            color = QuickRed,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    checkoutAvailableCoupons.forEach { coupon ->
                        val eligible = subtotal >= coupon.minOrder
                        val isApplied = appliedCouponCode == coupon.code
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isApplied) QuickGreenContainer else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                1.dp,
                                if (isApplied) QuickGreen else QuickOutline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            color = QuickGreen,
                                            shape = RoundedCornerShape(5.dp)
                                        ) {
                                            Text(
                                                text = coupon.code,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = coupon.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = QuickSlate
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (eligible) {
                                            coupon.description
                                        } else {
                                            "Add ${FormatUtils.inr(coupon.minOrder - subtotal)} more to unlock"
                                        },
                                        fontSize = 11.5.sp,
                                        color = if (eligible) QuickSlateSecondary else QuickMuted
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        val err = onApplyCoupon(coupon.code)
                                        errorMsg = err
                                        if (err == null) expanded = false
                                    },
                                    enabled = eligible && !isApplied,
                                    modifier = Modifier.testTag("checkout_coupon_chip_${coupon.code}")
                                ) {
                                    Text(
                                        text = if (isApplied) "Applied" else "APPLY",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (eligible) QuickGreen else QuickMuted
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

@Composable
fun CheckoutWalletRedeemCard(
    walletBalance: Double,
    redeemWallet: Boolean,
    redeemedAmount: Double,
    onToggleRedeem: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Redeem with Wallet",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = walletBalance > 0.0) { onToggleRedeem(!redeemWallet) }
                    .padding(vertical = 4.dp)
                    .testTag("checkout_wallet_redeem_row"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = redeemWallet && walletBalance > 0.0,
                    onCheckedChange = { if (walletBalance > 0.0) onToggleRedeem(it) },
                    enabled = walletBalance > 0.0,
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                )
                Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = if (walletBalance > 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "QuickWallet",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (walletBalance > 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Available Balance: ${FormatUtils.inr(walletBalance)}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (redeemedAmount > 0.0) "-${FormatUtils.inr(redeemedAmount)}" else FormatUtils.inr(0.0),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (redeemedAmount > 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CheckoutPaymentGatewayCard(
    selectedPayment: PaymentMethodType,
    selectedUpiApp: String,
    selectedCardLabel: String,
    selectedBankName: String,
    selectedPayLaterProvider: String,
    netPayableAmount: Double,
    onSelectUpiApp: (String) -> Unit,
    onSelectCard: (String) -> Unit,
    onSelectNetBanking: (String) -> Unit,
    onSelectPayLater: (String) -> Unit,
    onSelectCod: () -> Unit,
    modifier: Modifier = Modifier
) {
    var cardExpanded by remember { mutableStateOf(false) }
    var netBankingExpanded by remember { mutableStateOf(false) }
    var checkedEPayBalance by remember { mutableStateOf(false) }
    var checkedSwitchPeBalance by remember { mutableStateOf(false) }
    val codAllowed = netPayableAmount <= 200_000.0

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Select Payment Mode",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = QuickGreenContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = QuickGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "100% Secure",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuickGreenDark
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 1. UPI Apps Quick Grid (PhonePe, Google Pay, Paytm, PayZapp, BHIM)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = QuickGreen,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "UPI Apps (Instant & Zero Fee)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = QuickSlate
                )
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(checkoutUpiApps, key = { it.id }) { app ->
                    val isSelected = selectedPayment == PaymentMethodType.UPI && selectedUpiApp == app.name
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(66.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectUpiApp(app.name) }
                            .padding(vertical = 4.dp)
                            .testTag("payment_upi_${app.id}")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) QuickGreen else QuickOutline
                                ),
                                shadowElevation = if (isSelected) 2.dp else 0.dp,
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Surface(
                                        shape = CircleShape,
                                        color = app.bgColor,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = app.badgeText,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = app.textColor
                                            )
                                        }
                                    }
                                }
                            }
                            if (isSelected) {
                                Surface(
                                    shape = CircleShape,
                                    color = QuickGreen,
                                    modifier = Modifier.size(17.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = app.name,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) QuickGreenDark else QuickSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            HorizontalDivider(
                color = QuickOutline.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 12.dp)
            )

            // 2. Credit / Debit Card
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            cardExpanded = !cardExpanded
                            if (selectedPayment != PaymentMethodType.CARD) {
                                onSelectCard(selectedCardLabel)
                            }
                        }
                        .padding(vertical = 6.dp)
                        .testTag("payment_method_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedPayment == PaymentMethodType.CARD,
                        onClick = {
                            cardExpanded = true
                            onSelectCard(selectedCardLabel)
                        },
                        colors = RadioButtonDefaults.colors(selectedColor = QuickGreen),
                        modifier = Modifier.size(36.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.CreditCard,
                        contentDescription = null,
                        tint = QuickBlue,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Credit / Debit Card",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = QuickSlate
                        )
                        Text(
                            text = if (selectedPayment == PaymentMethodType.CARD) selectedCardLabel else "Visa, Mastercard, RuPay",
                            fontSize = 11.5.sp,
                            color = if (selectedPayment == PaymentMethodType.CARD) QuickGreenDark else QuickSlateSecondary
                        )
                    }
                    Icon(
                        imageVector = if (cardExpanded) Icons.Rounded.KeyboardArrowUp else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = QuickMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(visible = cardExpanded || selectedPayment == PaymentMethodType.CARD) {
                    val savedCards = listOf(
                        "HDFC Business Visa •••• 4281",
                        "ICICI Coral RuPay •••• 9104",
                        "SBI Corporate Card •••• 6630"
                    )
                    Column(
                        modifier = Modifier.padding(start = 36.dp, top = 6.dp, bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        savedCards.forEach { cardLabel ->
                            val picked = selectedPayment == PaymentMethodType.CARD && selectedCardLabel == cardLabel
                            Surface(
                                onClick = { onSelectCard(cardLabel) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (picked) QuickGreenContainer else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (picked) QuickGreen else QuickOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = cardLabel,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                        color = QuickSlate
                                    )
                                    if (picked) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = QuickGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                color = QuickOutline.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // 3. Net Banking
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            netBankingExpanded = !netBankingExpanded
                            if (selectedPayment != PaymentMethodType.NET_BANKING) {
                                onSelectNetBanking(selectedBankName)
                            }
                        }
                        .padding(vertical = 6.dp)
                        .testTag("payment_method_net_banking"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedPayment == PaymentMethodType.NET_BANKING,
                        onClick = {
                            netBankingExpanded = true
                            onSelectNetBanking(selectedBankName)
                        },
                        colors = RadioButtonDefaults.colors(selectedColor = QuickGreen),
                        modifier = Modifier.size(36.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Net Banking",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = QuickSlate
                        )
                        Text(
                            text = if (selectedPayment == PaymentMethodType.NET_BANKING) "$selectedBankName Selected" else "HDFC, ICICI, SBI, Axis & more",
                            fontSize = 11.5.sp,
                            color = if (selectedPayment == PaymentMethodType.NET_BANKING) QuickGreenDark else QuickSlateSecondary
                        )
                    }
                    Icon(
                        imageVector = if (netBankingExpanded) Icons.Rounded.KeyboardArrowUp else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = QuickMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(visible = netBankingExpanded || selectedPayment == PaymentMethodType.NET_BANKING) {
                    val banks = listOf("HDFC Bank", "ICICI Bank", "SBI", "Axis Bank", "PNB")
                    LazyRow(
                        modifier = Modifier.padding(start = 36.dp, top = 6.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(banks) { bank ->
                            val picked = selectedPayment == PaymentMethodType.NET_BANKING && selectedBankName == bank
                            Surface(
                                onClick = { onSelectNetBanking(bank) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (picked) QuickGreen else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (picked) QuickGreen else QuickOutline)
                            ) {
                                Text(
                                    text = bank,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (picked) Color.White else QuickSlate,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                color = QuickOutline.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // 4. Buy Now & Pay Later (ePayLater & SwitchPe B2B Credit)
            PayLaterProviderRow(
                providerName = "ePayLater",
                badgeLetters = "eP",
                badgeColor = Color(0xFF0284C7),
                selected = selectedPayment == PaymentMethodType.PAY_LATER && selectedPayLaterProvider == "ePayLater",
                balanceChecked = checkedEPayBalance,
                creditLimitLabel = "Available: ₹2,50,000",
                onSelect = { onSelectPayLater("ePayLater") },
                onCheckBalance = { checkedEPayBalance = true },
                testTag = "payment_epaylater"
            )

            Spacer(Modifier.height(6.dp))

            PayLaterProviderRow(
                providerName = "SwitchPe",
                badgeLetters = "SP",
                badgeColor = Color(0xFF4C1D95),
                selected = selectedPayment == PaymentMethodType.PAY_LATER && selectedPayLaterProvider == "SwitchPe",
                balanceChecked = checkedSwitchPeBalance,
                creditLimitLabel = "Available: ₹1,50,000",
                onSelect = { onSelectPayLater("SwitchPe") },
                onCheckBalance = { checkedSwitchPeBalance = true },
                testTag = "payment_switchpe"
            )

            HorizontalDivider(
                color = QuickOutline.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // 5. Pay On Delivery / Cash On Delivery with ₹2L cap notice
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = codAllowed) { onSelectCod() }
                    .padding(vertical = 4.dp)
                    .testTag("payment_method_cod")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedPayment == PaymentMethodType.COD,
                        onClick = { if (codAllowed) onSelectCod() },
                        enabled = codAllowed,
                        colors = RadioButtonDefaults.colors(selectedColor = QuickGreen),
                        modifier = Modifier.size(36.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = if (codAllowed) QuickGreen else QuickMuted,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pay On Delivery / Cash On Delivery",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (codAllowed) QuickSlate else QuickMuted
                        )
                        Text(
                            text = "Pay by cash or doorstep UPI scanner on arrival",
                            fontSize = 11.5.sp,
                            color = QuickSlateSecondary
                        )
                    }
                }
                Text(
                    text = "We cannot accept more than ₹2 lakhs in cash. Please use online options.",
                    fontSize = 11.sp,
                    color = if (codAllowed) QuickMuted else QuickRed,
                    modifier = Modifier.padding(start = 46.dp, top = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun PayLaterProviderRow(
    providerName: String,
    badgeLetters: String,
    badgeColor: Color,
    selected: Boolean,
    balanceChecked: Boolean,
    creditLimitLabel: String,
    onSelect: () -> Unit,
    onCheckBalance: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onSelect)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(selectedColor = QuickGreen),
            modifier = Modifier.size(36.dp)
        )
        Surface(
            color = badgeColor,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = badgeLetters,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = providerName,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = QuickSlate
            )
            Text(
                text = if (balanceChecked) creditLimitLabel else "Buy Now & Pay Later • 14 days interest-free",
                fontSize = 11.5.sp,
                color = if (balanceChecked) QuickGreen else QuickSlateSecondary,
                fontWeight = if (balanceChecked) FontWeight.Bold else FontWeight.Normal
            )
        }
        if (!balanceChecked) {
            Text(
                text = "Check Balance",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = QuickSlate,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onCheckBalance)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun CheckoutExpandableBottomBar(
    subtotal: Double,
    deliveryFee: Double,
    handlingFee: Double,
    handlingFeeWaived: Boolean,
    couponDiscount: Double,
    walletRedeemed: Double,
    totalSavings: Double,
    netPayable: Double,
    paymentDisplayLabel: String,
    isProcessing: Boolean,
    canConfirm: Boolean,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var billExpanded by remember { mutableStateOf(true) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Centered Interactive Pull-Tab Notch matching competitive checkout UX
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            HorizontalDivider(
                color = QuickGreen,
                thickness = 2.dp,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
            Surface(
                onClick = { billExpanded = !billExpanded },
                color = QuickGreenContainer,
                border = BorderStroke(1.2.dp, QuickGreen),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier
                    .width(56.dp)
                    .height(24.dp)
                    .testTag("checkout_bill_toggle_tab")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (billExpanded) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                        contentDescription = if (billExpanded) "Collapse bill summary" else "Expand bill summary",
                        tint = QuickGreenDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                // Collapsible itemized fee drawer
                AnimatedVisibility(
                    visible = billExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        CheckoutFeeRow(label = "Subtotal", value = FormatUtils.inr(subtotal))
                        CheckoutFeeRow(
                            label = "TCS Total",
                            value = FormatUtils.inr(0.0),
                            showInfoIcon = true
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Handling Fee", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (handlingFeeWaived) {
                                    Text(
                                        text = FormatUtils.inr(9.0),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                    Text(
                                        text = "FREE",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        text = FormatUtils.inr(handlingFee),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        CheckoutFeeRow(
                            label = "Shipping Charge",
                            value = if (deliveryFee == 0.0) "FREE" else FormatUtils.inr(deliveryFee),
                            valueColor = if (deliveryFee == 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        if (couponDiscount > 0.0) {
                            CheckoutFeeRow(
                                label = "Coupon Discount",
                                value = "-${FormatUtils.inr(couponDiscount)}",
                                valueColor = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (walletRedeemed > 0.0) {
                            CheckoutFeeRow(
                                label = "QuickWallet Redeemed",
                                value = "-${FormatUtils.inr(walletRedeemed)}",
                                valueColor = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (totalSavings > 0.0) {
                            Spacer(Modifier.height(2.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total Savings",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = FormatUtils.inr(totalSavings),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // Sticky Confirm Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Total Payable",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = FormatUtils.inr(netPayable),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = paymentDisplayLabel,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Button(
                        onClick = onConfirmClick,
                        enabled = canConfirm && !isProcessing,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("place_order_button")
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Placing...", color = Color.White, fontWeight = FontWeight.Bold)
                        } else {
                            Text(
                                text = "Confirm Order",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckoutFeeRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    showInfoIcon: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (showInfoIcon) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
fun CheckoutOptionPickerDialog(
    title: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickSlate
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close picker",
                            tint = QuickMuted
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                options.forEachIndexed { idx, opt ->
                    val isSelected = opt == selectedOption
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onSelect(opt)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opt,
                            fontSize = 14.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) QuickGreenDark else QuickSlate,
                            modifier = Modifier.weight(1f)
                        )
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                onSelect(opt)
                                onDismiss()
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = QuickGreen)
                        )
                    }
                    if (idx < options.lastIndex) {
                        HorizontalDivider(color = QuickOutline.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}

@Composable
fun ShipmentItemsPreviewDialog(
    items: List<CartItemDetailed>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Shipment Items (${items.sumOf { it.quantity }})",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickSlate
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = QuickMuted)
                    }
                }
                HorizontalDivider(color = QuickOutline, modifier = Modifier.padding(vertical = 8.dp))
                val sequencedGroups = remember(items) {
                    DarkStoreCategorySequencer.groupCartItems(items)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    sequencedGroups.forEach { group ->
                        item(key = "ship_cat_${group.aisle.canonicalCategory}") {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = QuickGreenContainer.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${group.sequenceNumber.toString().padStart(2, '0')} • ${group.aisle.canonicalCategory}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuickGreenDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${group.skuCount} ${if (group.skuCount == 1) "item" else "items"}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuickSlateSecondary
                                    )
                                }
                            }
                        }
                        items(group.items, key = { "${it.product.id}_${it.variant.id}" }) { ci ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    ProductVisual(
                                        imageKey = ci.product.imageKey,
                                        colorHex = ci.product.colorHex,
                                        iconSize = 20.dp,
                                        imageUrl = ci.product.imageUrl,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ci.product.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = QuickSlate,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ci.variant.label} × ${ci.quantity}",
                                        fontSize = 11.5.sp,
                                        color = QuickMuted
                                    )
                                }
                                Text(
                                    text = FormatUtils.inr(ci.lineSellingTotal),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuickSlate
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderPlacedCelebrationView(
    order: OrderRecord,
    onViewOrders: () -> Unit,
    onContinueShopping: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, QuickOutline),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("order_success_celebration_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = QuickGreen,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Order Placed",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Order Placed\nSuccessfully!",
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = QuickGreenDark,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(14.dp))

                // Celebratory vector quick-commerce dispatch badge illustration
                Canvas(modifier = Modifier.size(104.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawCircle(color = Color(0xFFE8F5E9), radius = size.minDimension * 0.48f, center = Offset(cx, cy))
                    drawCircle(
                        color = QuickGreen.copy(alpha = 0.25f),
                        radius = size.minDimension * 0.40f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4f)
                    )
                    // Express basket icon
                    drawRoundRect(
                        color = QuickGreen,
                        topLeft = Offset(cx - 34f, cy - 10f),
                        size = androidx.compose.ui.geometry.Size(68f, 44f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                    )
                    drawArc(
                        color = QuickGreenDark,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - 20f, cy - 30f),
                        size = androidx.compose.ui.geometry.Size(40f, 36f),
                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                    )
                    // Sparkles
                    drawCircle(color = QuickAmber, radius = 6f, center = Offset(cx + 42f, cy - 28f))
                    drawCircle(color = QuickBlue, radius = 5f, center = Offset(cx - 42f, cy - 22f))
                    drawCircle(color = QuickAmber, radius = 4f, center = Offset(cx + 38f, cy + 30f))
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Thank you for placing your order at Metl quick. Your order is confirmed and being packed right now.",
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = QuickSlateSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, QuickOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SuccessMetaRow("Order No :", order.id, boldValue = true)
                        SuccessMetaRow("Amount :", FormatUtils.inr(order.grandTotal), boldValue = true)
                        SuccessMetaRow("Delivery :", order.deliverySlotLabel)
                        SuccessMetaRow("Payment :", order.paymentMethodLabel)
                    }
                }

                Spacer(Modifier.height(14.dp))

                OrderTrackingMiniProgressBar(status = order.status)

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onViewOrders,
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = QuickGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("order_success_track_button")
                ) {
                    Text(
                        text = "Track My Order",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onContinueShopping,
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.2.dp, QuickOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("order_success_home_button")
                ) {
                    Text(
                        text = "Home",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuickSlate
                    )
                }
            }
        }
    }
}

@Composable
private fun SuccessMetaRow(
    label: String,
    value: String,
    boldValue: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = QuickSlateSecondary
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = if (boldValue) FontWeight.ExtraBold else FontWeight.Medium,
            color = QuickSlate,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
