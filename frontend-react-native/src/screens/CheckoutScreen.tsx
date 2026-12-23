import React, { useMemo, useState } from "react";
import { ScrollView, StyleSheet, Switch, Text, TouchableOpacity, View } from "react-native";
import { DeliveryLocationModal } from "../components/DeliveryLocationModal";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";
import { inr } from "../utils/format";

const PAYMENT_OPTIONS = [
  "UPI (GPay / PhonePe / Paytm)",
  "Credit / Debit Card",
  "Cash on Delivery"
];

export const CheckoutScreen: React.FC<{ navigation: any }> = ({ navigation }) => {
  const {
    addresses,
    activeAddress,
    deliverySlots,
    cartSummary,
    userProfile,
    setDefaultAddress,
    saveAddress,
    placeOrder
  } = useApp();

  const enabledSlots = useMemo(
    () => deliverySlots.filter((s) => s.isEnabled),
    [deliverySlots]
  );

  const [selectedSlotId, setSelectedSlotId] = useState<string>(enabledSlots[0]?.id || "slot_10min");
  const [paymentMethod, setPaymentMethod] = useState<string>(PAYMENT_OPTIONS[0]);
  const [useWallet, setUseWallet] = useState<boolean>(false);
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [locationModalVisible, setLocationModalVisible] = useState<boolean>(false);

  const selectedSlot = enabledSlots.find((s) => s.id === selectedSlotId) || enabledSlots[0];
  const slotFee =
    selectedSlot && selectedSlot.fee > 0
      ? selectedSlot.fee
      : cartSummary.deliveryFee;
  const orderTotal = cartSummary.itemTotal + slotFee;
  const walletUsed = useWallet ? Math.min(userProfile.walletBalance, orderTotal) : 0;
  const payableNow = Math.max(0, orderTotal - walletUsed);

  const handlePlaceOrder = async () => {
    if (!activeAddress) {
      setLocationModalVisible(true);
      return;
    }
    setIsSubmitting(true);
    const created = await placeOrder({
      addressId: activeAddress.id,
      slotId: selectedSlot?.id || "slot_10min",
      paymentMethodLabel: paymentMethod,
      useWallet
    });
    setIsSubmitting(false);
    if (created) {
      navigation.popToTop();
      navigation.navigate("MainTabs", { screen: "Orders" });
    }
  };

  return (
    <View style={styles.root}>
      <ScrollView contentContainerStyle={styles.scrollContent}>
        <View style={styles.card}>
          <View style={styles.cardHeader}>
            <Text style={styles.cardTitle}>Delivery Address</Text>
            <TouchableOpacity onPress={() => setLocationModalVisible(true)}>
              <Text style={styles.linkText}>Change</Text>
            </TouchableOpacity>
          </View>
          {activeAddress ? (
            <View>
              <Text style={styles.addrLabel}>
                {activeAddress.label} • {activeAddress.recipientName}
              </Text>
              <Text style={styles.addrText}>
                {activeAddress.houseFlat}, {activeAddress.streetArea}, {activeAddress.city} -{" "}
                {activeAddress.pincode}
              </Text>
              <Text style={styles.addrPhone}>Phone: {activeAddress.phone}</Text>
            </View>
          ) : (
            <Text style={styles.addrText}>No address selected. Tap Change to add one.</Text>
          )}
        </View>

        <View style={styles.card}>
          <Text style={styles.cardTitle}>Choose Delivery Slot</Text>
          {enabledSlots.map((slot) => {
            const active = slot.id === selectedSlot?.id;
            return (
              <TouchableOpacity
                key={slot.id}
                style={[styles.optionRow, active && styles.optionRowActive]}
                onPress={() => setSelectedSlotId(slot.id)}
              >
                <View style={{ flex: 1 }}>
                  <Text style={styles.optionTitle}>{slot.label}</Text>
                  <Text style={styles.optionSub}>{slot.timeRange}</Text>
                </View>
                <Text style={styles.slotFeeText}>
                  {slot.fee === 0 ? "FREE" : inr(slot.fee)}
                </Text>
              </TouchableOpacity>
            );
          })}
        </View>

        <View style={styles.card}>
          <Text style={styles.cardTitle}>Payment Method</Text>
          {userProfile.walletBalance > 0 ? (
            <View style={styles.walletRow}>
              <View style={{ flex: 1 }}>
                <Text style={styles.optionTitle}>Use QuickKart Wallet</Text>
                <Text style={styles.optionSub}>
                  Available balance: {inr(userProfile.walletBalance)}
                </Text>
              </View>
              <Switch
                value={useWallet}
                onValueChange={setUseWallet}
                trackColor={{ false: Colors.outline, true: Colors.greenLight }}
                thumbColor={useWallet ? Colors.greenDark : "#FFF"}
              />
            </View>
          ) : null}

          {PAYMENT_OPTIONS.map((option) => {
            const active = paymentMethod === option;
            return (
              <TouchableOpacity
                key={option}
                style={[styles.optionRow, active && styles.optionRowActive]}
                onPress={() => setPaymentMethod(option)}
              >
                <Text style={styles.optionTitle}>{option}</Text>
                <View style={[styles.radio, active && styles.radioActive]} />
              </TouchableOpacity>
            );
          })}
        </View>

        <View style={styles.card}>
          <Text style={styles.cardTitle}>Order Summary ({cartSummary.totalCount} items)</Text>
          <View style={styles.sumRow}>
            <Text style={styles.sumLabel}>Item Total</Text>
            <Text style={styles.sumValue}>{inr(cartSummary.itemTotal)}</Text>
          </View>
          <View style={styles.sumRow}>
            <Text style={styles.sumLabel}>Delivery Fee</Text>
            <Text style={styles.sumValue}>{slotFee === 0 ? "FREE" : inr(slotFee)}</Text>
          </View>
          {walletUsed > 0 ? (
            <View style={styles.sumRow}>
              <Text style={styles.sumLabel}>Wallet Applied</Text>
              <Text style={[styles.sumValue, { color: Colors.green }]}>-{inr(walletUsed)}</Text>
            </View>
          ) : null}
          <View style={styles.divider} />
          <View style={styles.sumRow}>
            <Text style={styles.grandLabel}>Payable Amount</Text>
            <Text style={styles.grandValue}>{inr(payableNow)}</Text>
          </View>
        </View>
      </ScrollView>

      <View style={styles.bottomBar}>
        <TouchableOpacity
          style={[styles.placeBtn, isSubmitting && { opacity: 0.65 }]}
          disabled={isSubmitting || cartSummary.items.length === 0}
          onPress={handlePlaceOrder}
        >
          <Text style={styles.placeBtnText}>
            {isSubmitting ? "Placing Order..." : `Place Order • ${inr(payableNow)}`}
          </Text>
        </TouchableOpacity>
      </View>

      <DeliveryLocationModal
        visible={locationModalVisible}
        addresses={addresses}
        onClose={() => setLocationModalVisible(false)}
        onSelectAddress={setDefaultAddress}
        onSaveNewAddress={saveAddress}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.surfaceVariant },
  scrollContent: { padding: Spacing.lg, paddingBottom: 100, gap: 12 },
  card: {
    backgroundColor: Colors.surface,
    borderRadius: Radius.lg,
    padding: Spacing.lg,
    borderWidth: 1,
    borderColor: Colors.outline,
    gap: 10
  },
  cardHeader: { flexDirection: "row", justifyContent: "space-between", alignItems: "center" },
  cardTitle: { fontSize: 15, fontWeight: "800", color: Colors.slate },
  linkText: { fontSize: 13, fontWeight: "700", color: Colors.green },
  addrLabel: { fontSize: 14, fontWeight: "700", color: Colors.slate },
  addrText: { fontSize: 13, color: Colors.slateSecondary, marginTop: 2 },
  addrPhone: { fontSize: 12, color: Colors.muted, marginTop: 4 },
  optionRow: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    borderWidth: 1,
    borderColor: Colors.outline,
    borderRadius: Radius.md,
    padding: 12
  },
  optionRowActive: {
    borderColor: Colors.green,
    backgroundColor: Colors.greenContainer
  },
  optionTitle: { fontSize: 13, fontWeight: "700", color: Colors.slate },
  optionSub: { fontSize: 12, color: Colors.muted, marginTop: 2 },
  slotFeeText: { fontSize: 13, fontWeight: "800", color: Colors.greenDark },
  walletRow: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    backgroundColor: Colors.surfaceVariant,
    padding: 12,
    borderRadius: Radius.md
  },
  radio: {
    width: 18,
    height: 18,
    borderRadius: 9,
    borderWidth: 2,
    borderColor: Colors.muted
  },
  radioActive: {
    borderColor: Colors.green,
    backgroundColor: Colors.green
  },
  sumRow: { flexDirection: "row", justifyContent: "space-between" },
  sumLabel: { fontSize: 13, color: Colors.slateSecondary },
  sumValue: { fontSize: 13, fontWeight: "700", color: Colors.slate },
  divider: { height: 1, backgroundColor: Colors.outline, marginVertical: 4 },
  grandLabel: { fontSize: 15, fontWeight: "800", color: Colors.slate },
  grandValue: { fontSize: 17, fontWeight: "800", color: Colors.slate },
  bottomBar: {
    position: "absolute",
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: Colors.surface,
    padding: Spacing.lg,
    borderTopWidth: 1,
    borderTopColor: Colors.outline
  },
  placeBtn: {
    backgroundColor: Colors.green,
    borderRadius: Radius.md,
    paddingVertical: 15,
    alignItems: "center"
  },
  placeBtnText: { color: "#FFF", fontSize: 15, fontWeight: "800" }
});
