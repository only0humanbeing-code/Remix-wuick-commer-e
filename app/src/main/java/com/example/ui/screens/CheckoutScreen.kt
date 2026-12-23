package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.CheckoutOrderSubmission
import com.example.data.repository.DeliveryModeType
import com.example.data.repository.PaymentMethodType
import com.example.model.CartSummary
import com.example.model.DeliverySlot
import com.example.model.OrderRecord
import com.example.model.SavedAddress
import com.example.model.UserProfile
import com.example.ui.components.AddressFormModal
import com.example.ui.components.CheckoutCouponVoucherCard
import com.example.ui.components.CheckoutExpandableBottomBar
import com.example.ui.components.CheckoutLocationHeaderStrip
import com.example.ui.components.CheckoutOptionPickerDialog
import com.example.ui.components.CheckoutPaymentGatewayCard
import com.example.ui.components.CheckoutWalletRedeemCard
import com.example.ui.components.DeliveryModeAndSlotCard
import com.example.ui.components.OrderPlacedCelebrationView
import com.example.ui.components.ShipmentItemsPreviewDialog
import com.example.ui.components.checkoutAvailableCoupons
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickRed
import com.example.util.FormatUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val DEFAULT_PICKUP_HUB =
    "Metl quick Wholesale Hub, Plot A, Sector 1, Mini Bypass Rd, Gurgaon - 122506"

private const val STANDARD_HANDLING_FEE = 9.0

private fun buildRollingDeliveryDates(): List<String> {
    val dateFormat = SimpleDateFormat("dd-MMM-yyyy (EEEE)", Locale.getDefault())
    val shortFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
    return List(4) { offset ->
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
        when (offset) {
            0 -> "Today, ${shortFormat.format(cal.time)} (Express / Evening)"
            1 -> "Tomorrow, ${dateFormat.format(cal.time)}"
            else -> dateFormat.format(cal.time)
        }
    }
}

@Composable
fun CheckoutScreen(
    cartSummary: CartSummary,
    addresses: List<SavedAddress>,
    deliverySlots: List<DeliverySlot>,
    userProfile: UserProfile,
    isProcessing: Boolean,
    placedOrder: OrderRecord?,
    onBackClick: () -> Unit,
    onAddAddress: (SavedAddress) -> Unit,
    onOpenLocationPicker: (() -> Unit)? = null,
    onPlaceOrder: (SavedAddress, DeliverySlot, PaymentMethodType) -> Unit,
    onPlaceOrderWithSubmission: ((SavedAddress, DeliverySlot?, CheckoutOrderSubmission) -> Unit)? = null,
    onViewOrdersAfterSuccess: () -> Unit,
    onContinueShoppingAfterSuccess: () -> Unit,
    isBuyNowMode: Boolean = false,
    etaMinutes: Int = 10,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val enabledSlots = deliverySlots.filter { it.isEnabled }
    var selectedAddressId by remember(addresses) {
        mutableStateOf(addresses.firstOrNull { it.isDefault }?.id ?: addresses.firstOrNull()?.id)
    }

    var deliveryMode by rememberSaveable(
        stateSaver = androidx.compose.runtime.saveable.Saver(
            save = { it.name },
            restore = { runCatching { DeliveryModeType.valueOf(it) }.getOrDefault(DeliveryModeType.EXPRESS) }
        )
    ) { mutableStateOf(DeliveryModeType.EXPRESS) }
    var expressTimeOption by rememberSaveable { mutableStateOf("In $etaMinutes mins (Instant)") }

    val availableDates = remember { buildRollingDeliveryDates() }
    val availableTimeSlots = remember {
        listOf(
            "8:00 AM to 12:00 PM",
            "10:00 AM to 7:00 PM",
            "12:00 PM to 4:00 PM",
            "4:00 PM to 8:00 PM",
            "8:00 PM to 11:00 PM"
        )
    }
    var selectedDateLabel by rememberSaveable { mutableStateOf(availableDates[1]) }
    var selectedTimeLabel by rememberSaveable { mutableStateOf(availableTimeSlots[1]) }

    var appliedCouponCode by rememberSaveable { mutableStateOf<String?>(null) }
    var redeemWallet by rememberSaveable { mutableStateOf(false) }

    var selectedPayment by rememberSaveable(
        stateSaver = androidx.compose.runtime.saveable.Saver(
            save = { it.name },
            restore = { runCatching { PaymentMethodType.valueOf(it) }.getOrDefault(PaymentMethodType.UPI) }
        )
    ) { mutableStateOf(PaymentMethodType.UPI) }
    var selectedUpiApp by rememberSaveable { mutableStateOf("PhonePe") }
    var selectedCardLabel by rememberSaveable { mutableStateOf("HDFC Business Visa •••• 4281") }
    var selectedBankName by rememberSaveable { mutableStateOf("HDFC Bank") }
    var selectedPayLaterProvider by rememberSaveable { mutableStateOf("ePayLater") }

    var showAddAddressDialog by remember { mutableStateOf(false) }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showShipmentItemsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(addresses) {
        if (selectedAddressId == null || addresses.none { it.id == selectedAddressId }) {
            selectedAddressId = addresses.firstOrNull { it.isDefault }?.id ?: addresses.firstOrNull()?.id
        }
    }

    if (placedOrder != null) {
        OrderPlacedCelebrationView(
            order = placedOrder,
            onViewOrders = onViewOrdersAfterSuccess,
            onContinueShopping = onContinueShoppingAfterSuccess
        )
        return
    }

    val selectedAddress = addresses.firstOrNull { it.id == selectedAddressId }
    val matchingSlot = remember(enabledSlots, deliveryMode) {
        when (deliveryMode) {
            DeliveryModeType.EXPRESS -> enabledSlots.firstOrNull { it.isExpress } ?: enabledSlots.firstOrNull()
            else -> enabledSlots.firstOrNull { !it.isExpress } ?: enabledSlots.firstOrNull()
        }
    }

    val effectiveDeliveryFee = when (deliveryMode) {
        DeliveryModeType.SELF_PICKUP -> 0.0
        DeliveryModeType.STANDARD -> 0.0
        DeliveryModeType.EXPRESS -> cartSummary.deliveryFee
    }
    val handlingFeeWaived = deliveryMode == DeliveryModeType.SELF_PICKUP || cartSummary.itemTotal >= 499.0
    val effectiveHandlingFee = if (handlingFeeWaived) 0.0 else STANDARD_HANDLING_FEE

    val activeCoupon = remember(appliedCouponCode) {
        checkoutAvailableCoupons.firstOrNull { it.code.equals(appliedCouponCode, ignoreCase = true) }
    }
    val couponDiscount = remember(activeCoupon, cartSummary.itemTotal) {
        if (activeCoupon != null && cartSummary.itemTotal >= activeCoupon.minOrder) {
            activeCoupon.discountCalculator(cartSummary.itemTotal)
        } else {
            0.0
        }
    }

    val preWalletPayable = (cartSummary.itemTotal + effectiveDeliveryFee + effectiveHandlingFee - couponDiscount)
        .coerceAtLeast(0.0)
    val walletFullCoverage = userProfile.walletBalance + 0.001 >= preWalletPayable
    val walletRedeemed = when {
        selectedPayment == PaymentMethodType.WALLET -> userProfile.walletBalance.coerceAtMost(preWalletPayable)
        redeemWallet && userProfile.walletBalance > 0.0 -> userProfile.walletBalance.coerceAtMost(preWalletPayable)
        else -> 0.0
    }
    val netPayable = (preWalletPayable - walletRedeemed).coerceAtLeast(0.0)
    val walletShortfall = if (selectedPayment == PaymentMethodType.WALLET && !walletFullCoverage) {
        (preWalletPayable - userProfile.walletBalance).coerceAtLeast(0.0)
    } else {
        0.0
    }
    val totalSavings = cartSummary.itemSavings + couponDiscount + (if (handlingFeeWaived) STANDARD_HANDLING_FEE else 0.0)

    val paymentDisplayLabel = when {
        netPayable <= 0.001 && walletRedeemed > 0.0 -> "Paid via QuickWallet"
        selectedPayment == PaymentMethodType.UPI -> "UPI • $selectedUpiApp"
        selectedPayment == PaymentMethodType.CARD -> selectedCardLabel
        selectedPayment == PaymentMethodType.NET_BANKING -> "Net Banking • $selectedBankName"
        selectedPayment == PaymentMethodType.PAY_LATER -> "$selectedPayLaterProvider (Pay Later)"
        selectedPayment == PaymentMethodType.WALLET -> "QuickWallet"
        else -> "Pay On Delivery"
    }

    val codAllowed = netPayable <= 200_000.0
    val walletPaymentValid = selectedPayment != PaymentMethodType.WALLET || walletFullCoverage
    val canConfirmOrder = (selectedAddress != null || deliveryMode == DeliveryModeType.SELF_PICKUP) &&
        cartSummary.items.isNotEmpty() &&
        (selectedPayment != PaymentMethodType.COD || codAllowed) &&
        walletPaymentValid

    Scaffold(
        modifier = modifier.fillMaxSize(),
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
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = if (isBuyNowMode) "Express Checkout ⚡" else "Checkout & Payment",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isBuyNowMode) {
                                "Direct fast-track order • Existing basket stays safe"
                            } else {
                                "Delivery Mode • Timing Slot • Secure Payment"
                            },
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        },
        bottomBar = {
            CheckoutExpandableBottomBar(
                subtotal = cartSummary.itemTotal,
                deliveryFee = effectiveDeliveryFee,
                handlingFee = effectiveHandlingFee,
                handlingFeeWaived = handlingFeeWaived,
                couponDiscount = couponDiscount,
                walletRedeemed = walletRedeemed,
                totalSavings = totalSavings,
                netPayable = netPayable,
                paymentDisplayLabel = paymentDisplayLabel,
                isProcessing = isProcessing,
                canConfirm = canConfirmOrder,
                onConfirmClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    val targetAddress = selectedAddress ?: SavedAddress(
                        id = "pickup_hub",
                        label = "Self-Pickup Hub",
                        recipientName = userProfile.name,
                        phone = userProfile.phone.ifBlank { "9876543210" },
                        houseFlat = "Metl quick Hub",
                        streetArea = DEFAULT_PICKUP_HUB,
                        landmark = "Mini Bypass Rd",
                        city = "Gurgaon",
                        pincode = "122506",
                        isDefault = false
                    )
                    val dateLabel = if (deliveryMode == DeliveryModeType.EXPRESS) "Today" else selectedDateLabel
                    val timeLabel = if (deliveryMode == DeliveryModeType.EXPRESS) expressTimeOption else selectedTimeLabel

                    if (onPlaceOrderWithSubmission != null) {
                        onPlaceOrderWithSubmission(
                            targetAddress,
                            matchingSlot,
                            CheckoutOrderSubmission(
                                deliveryMode = deliveryMode,
                                deliveryDateLabel = dateLabel,
                                deliveryTimeLabel = timeLabel,
                                pickupHubAddress = DEFAULT_PICKUP_HUB,
                                paymentMethod = selectedPayment,
                                paymentSubLabel = paymentDisplayLabel,
                                couponCode = activeCoupon?.code,
                                couponDiscount = couponDiscount,
                                walletRedeemAmount = walletRedeemed,
                                handlingFee = effectiveHandlingFee,
                                shippingFee = effectiveDeliveryFee
                            )
                        )
                    } else if (matchingSlot != null) {
                        onPlaceOrder(targetAddress, matchingSlot, selectedPayment)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Dynamic Delivery Address or Self-Pickup Hub Header
            item(key = "checkout_location_strip") {
                CheckoutLocationHeaderStrip(
                    deliveryMode = deliveryMode,
                    selectedAddress = selectedAddress,
                    pickupHubAddress = DEFAULT_PICKUP_HUB,
                    onChangeAddressClick = {
                        if (onOpenLocationPicker != null) {
                            onOpenLocationPicker()
                        } else {
                            showAddAddressDialog = true
                        }
                    },
                    onAddAddressClick = { showAddAddressDialog = true }
                )
            }

            // 2. Delivery Mode (Express 10 Mins / Standard Delivery / Self-Pickup) + Timing Slot + View Items
            item(key = "checkout_delivery_mode") {
                DeliveryModeAndSlotCard(
                    deliveryMode = deliveryMode,
                    etaMinutes = etaMinutes,
                    expressTimeOption = expressTimeOption,
                    selectedDateLabel = selectedDateLabel,
                    selectedTimeLabel = selectedTimeLabel,
                    totalItemCount = cartSummary.totalCount,
                    deliveryFee = effectiveDeliveryFee,
                    onSelectDeliveryMode = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        deliveryMode = it
                    },
                    onSelectExpressTime = { expressTimeOption = it },
                    onOpenDatePicker = { showDatePickerDialog = true },
                    onOpenTimePicker = { showTimePickerDialog = true },
                    onViewItemsClick = { showShipmentItemsDialog = true }
                )
            }

            // 3. Apply Coupon / Voucher Card
            item(key = "checkout_coupons") {
                CheckoutCouponVoucherCard(
                    subtotal = cartSummary.itemTotal,
                    appliedCouponCode = activeCoupon?.code,
                    appliedDiscount = couponDiscount,
                    onApplyCoupon = { rawCode ->
                        val found = checkoutAvailableCoupons.firstOrNull {
                            it.code.equals(rawCode.trim(), ignoreCase = true)
                        }
                        when {
                            found == null -> "Invalid coupon code. Try QUICK10, FRESH50 or BULK500."
                            cartSummary.itemTotal < found.minOrder ->
                                "Minimum order of ${FormatUtils.inr(found.minOrder)} required for ${found.code}."
                            else -> {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                appliedCouponCode = found.code
                                null
                            }
                        }
                    },
                    onRemoveCoupon = { appliedCouponCode = null }
                )
            }

            // 4. Redeem QuickWallet Balance
            item(key = "checkout_wallet") {
                CheckoutWalletRedeemCard(
                    walletBalance = userProfile.walletBalance,
                    redeemWallet = redeemWallet || selectedPayment == PaymentMethodType.WALLET,
                    redeemedAmount = walletRedeemed,
                    onToggleRedeem = { checked ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        redeemWallet = checked
                        if (!checked && selectedPayment == PaymentMethodType.WALLET) {
                            selectedPayment = PaymentMethodType.UPI
                        }
                    }
                )
            }

            if (walletShortfall > 0.0) {
                item(key = "checkout_wallet_shortfall_warning") {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, QuickRed.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_wallet_shortfall_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "Insufficient wallet balance",
                                tint = QuickRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "QuickWallet is short by ${FormatUtils.inr(walletShortfall)}. Select UPI, Card, or Pay On Delivery to pay the remaining balance.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 5. Full Payment Gateway Options (UPI Apps, Card, Net Banking, ePayLater/SwitchPe, POD/COD)
            item(key = "checkout_payment_gateway") {
                CheckoutPaymentGatewayCard(
                    selectedPayment = selectedPayment,
                    selectedUpiApp = selectedUpiApp,
                    selectedCardLabel = selectedCardLabel,
                    selectedBankName = selectedBankName,
                    selectedPayLaterProvider = selectedPayLaterProvider,
                    netPayableAmount = netPayable,
                    onSelectUpiApp = { appName ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedUpiApp = appName
                        selectedPayment = PaymentMethodType.UPI
                    },
                    onSelectCard = { card ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedCardLabel = card
                        selectedPayment = PaymentMethodType.CARD
                    },
                    onSelectNetBanking = { bank ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedBankName = bank
                        selectedPayment = PaymentMethodType.NET_BANKING
                    },
                    onSelectPayLater = { provider ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedPayLaterProvider = provider
                        selectedPayment = PaymentMethodType.PAY_LATER
                    },
                    onSelectCod = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedPayment = PaymentMethodType.COD
                    }
                )
            }
        }
    }

    if (showAddAddressDialog) {
        AddEditAddressDialog(
            initial = null,
            defaultPhone = userProfile.phone.ifEmpty { "9876543210" },
            defaultName = userProfile.name,
            onDismiss = { showAddAddressDialog = false },
            onSave = { newAddr ->
                onAddAddress(newAddr)
                selectedAddressId = newAddr.id
                showAddAddressDialog = false
            }
        )
    }

    if (showDatePickerDialog) {
        CheckoutOptionPickerDialog(
            title = "Select Delivery Date",
            options = availableDates,
            selectedOption = selectedDateLabel,
            onSelect = { selectedDateLabel = it },
            onDismiss = { showDatePickerDialog = false }
        )
    }

    if (showTimePickerDialog) {
        CheckoutOptionPickerDialog(
            title = "Select Delivery Slot",
            options = availableTimeSlots,
            selectedOption = selectedTimeLabel,
            onSelect = { selectedTimeLabel = it },
            onDismiss = { showTimePickerDialog = false }
        )
    }

    if (showShipmentItemsDialog) {
        ShipmentItemsPreviewDialog(
            items = cartSummary.items,
            onDismiss = { showShipmentItemsDialog = false }
        )
    }
}

@Composable
fun AddEditAddressDialog(
    initial: SavedAddress?,
    defaultPhone: String,
    defaultName: String,
    onDismiss: () -> Unit,
    onSave: (SavedAddress) -> Unit
) {
    AddressFormModal(
        initial = initial,
        defaultPhone = defaultPhone,
        defaultName = defaultName,
        onDismiss = onDismiss,
        onSave = onSave
    )
}
