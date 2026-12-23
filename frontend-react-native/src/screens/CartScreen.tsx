import React from "react";
import { Image, ScrollView, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { CATEGORY_ICON_MAP } from "../assets/categoryIcons";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";
import { defaultVariant, inr } from "../utils/format";

export const CartScreen: React.FC<{ navigation: any }> = ({ navigation }) => {
  const {
    cartSummary,
    products,
    savedProductIds,
    incrementCart,
    decrementCart,
    toggleSaved
  } = useApp();

  const savedProducts = products.filter((p) => savedProductIds.includes(p.id));

  return (
    <View style={styles.root}>
      <View style={styles.header}>
        <Text style={styles.headerTitle}>Your Cart ({cartSummary.totalCount})</Text>
      </View>

      <ScrollView contentContainerStyle={styles.scrollContent}>
        {cartSummary.items.length === 0 ? (
          <View style={styles.emptyCard}>
            <Text style={styles.emptyTitle}>Your QuickKart basket is empty</Text>
            <Text style={styles.emptySub}>
              Add everyday groceries, staples, or FMCG packs to unlock free delivery.
            </Text>
            <TouchableOpacity
              style={styles.browseBtn}
              onPress={() => navigation.navigate("Home")}
            >
              <Text style={styles.browseBtnText}>Shop Fresh Deals</Text>
            </TouchableOpacity>
          </View>
        ) : (
          <>
            <View style={styles.deliveryBanner}>
              <Text style={styles.deliveryBannerText}>
                {cartSummary.amountForFreeDelivery > 0
                  ? `Add ${inr(cartSummary.amountForFreeDelivery)} more for FREE delivery`
                  : "Awesome! You unlocked FREE delivery on this order"}
              </Text>
            </View>

            {cartSummary.items.map((item) => {
              const iconSource = CATEGORY_ICON_MAP[item.product.imageKey];
              const isSaved = savedProductIds.includes(item.product.id);
              return (
                <View key={`${item.productId}-${item.variantId}`} style={styles.lineCard}>
                  <TouchableOpacity
                    style={[styles.thumbBox, { backgroundColor: `${item.product.colorHex}20` }]}
                    onPress={() => navigation.navigate("ProductDetail", { productId: item.product.id })}
                  >
                    {iconSource ? (
                      <Image source={iconSource} style={styles.thumbImg} resizeMode="contain" />
                    ) : (
                      <Text style={styles.thumbFallback}>{item.product.name.slice(0, 2)}</Text>
                    )}
                  </TouchableOpacity>

                  <View style={styles.lineBody}>
                    <Text style={styles.lineTitle} numberOfLines={2}>
                      {item.product.name}
                    </Text>
                    <Text style={styles.lineVariant}>
                      {item.product.subBrand} • {item.variant.label}
                    </Text>
                    <View style={styles.linePriceRow}>
                      <Text style={styles.lineSelling}>{inr(item.lineSellingTotal)}</Text>
                      {item.lineMrpTotal > item.lineSellingTotal ? (
                        <Text style={styles.lineMrp}>{inr(item.lineMrpTotal)}</Text>
                      ) : null}
                    </View>
                    <TouchableOpacity onPress={() => toggleSaved(item.product.id)}>
                      <Text style={styles.saveLink}>
                        {isSaved ? "Saved in wishlist" : "Save for later"}
                      </Text>
                    </TouchableOpacity>
                  </View>

                  <View style={styles.stepper}>
                    <TouchableOpacity
                      style={styles.stepBtn}
                      onPress={() => decrementCart(item.product, item.variantId)}
                    >
                      <Text style={styles.stepBtnText}>-</Text>
                    </TouchableOpacity>
                    <Text style={styles.stepQty}>{item.quantity}</Text>
                    <TouchableOpacity
                      style={styles.stepBtn}
                      onPress={() => incrementCart(item.product, item.variantId)}
                    >
                      <Text style={styles.stepBtnText}>+</Text>
                    </TouchableOpacity>
                  </View>
                </View>
              );
            })}

            <View style={styles.billCard}>
              <Text style={styles.billTitle}>Bill Details</Text>
              <View style={styles.billRow}>
                <Text style={styles.billLabel}>MRP Total</Text>
                <Text style={styles.billVal}>{inr(cartSummary.mrpTotal)}</Text>
              </View>
              <View style={styles.billRow}>
                <Text style={styles.billLabel}>Product Discount</Text>
                <Text style={[styles.billVal, { color: Colors.green }]}>
                  -{inr(cartSummary.itemSavings)}
                </Text>
              </View>
              <View style={styles.billRow}>
                <Text style={styles.billLabel}>Delivery Fee</Text>
                <Text
                  style={[
                    styles.billVal,
                    cartSummary.deliveryFee === 0 ? { color: Colors.green } : null
                  ]}
                >
                  {cartSummary.deliveryFee === 0 ? "FREE" : inr(cartSummary.deliveryFee)}
                </Text>
              </View>
              <View style={styles.divider} />
              <View style={styles.billRow}>
                <Text style={styles.grandLabel}>Grand Total</Text>
                <Text style={styles.grandVal}>{inr(cartSummary.grandTotal)}</Text>
              </View>
              {cartSummary.itemSavings > 0 ? (
                <View style={styles.savingsPill}>
                  <Text style={styles.savingsPillText}>
                    You are saving {inr(cartSummary.itemSavings)} on this order
                  </Text>
                </View>
              ) : null}
            </View>
          </>
        )}

        {savedProducts.length > 0 ? (
          <View style={styles.savedSection}>
            <Text style={styles.savedHeading}>Saved For Later ({savedProducts.length})</Text>
            {savedProducts.map((prod) => {
              const v = defaultVariant(prod);
              return (
                <View key={prod.id} style={styles.savedRow}>
                  <View style={{ flex: 1 }}>
                    <Text style={styles.savedName} numberOfLines={1}>
                      {prod.name}
                    </Text>
                    <Text style={styles.savedMeta}>
                      {v.label} • {inr(v.sellingPrice)}
                    </Text>
                  </View>
                  <TouchableOpacity
                    style={styles.moveBtn}
                    onPress={async () => {
                      await incrementCart(prod, v.id);
                      await toggleSaved(prod.id);
                    }}
                  >
                    <Text style={styles.moveBtnText}>Move to Cart</Text>
                  </TouchableOpacity>
                </View>
              );
            })}
          </View>
        ) : null}
      </ScrollView>

      {cartSummary.items.length > 0 ? (
        <View style={styles.bottomBar}>
          <View>
            <Text style={styles.totalLabel}>Total Payable</Text>
            <Text style={styles.totalValue}>{inr(cartSummary.grandTotal)}</Text>
          </View>
          <TouchableOpacity
            style={styles.checkoutBtn}
            onPress={() => navigation.navigate("Checkout")}
          >
            <Text style={styles.checkoutBtnText}>Proceed to Checkout</Text>
          </TouchableOpacity>
        </View>
      ) : null}
    </View>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.surfaceVariant },
  header: {
    backgroundColor: Colors.surface,
    paddingHorizontal: Spacing.lg,
    paddingTop: 48,
    paddingBottom: 14,
    borderBottomWidth: 1,
    borderBottomColor: Colors.outline
  },
  headerTitle: { fontSize: 20, fontWeight: "800", color: Colors.slate },
  scrollContent: { padding: Spacing.lg, paddingBottom: 110, gap: 12 },
  emptyCard: {
    backgroundColor: Colors.surface,
    borderRadius: Radius.lg,
    padding: Spacing.xl,
    alignItems: "center",
    borderWidth: 1,
    borderColor: Colors.outline
  },
  emptyTitle: { fontSize: 17, fontWeight: "800", color: Colors.slate, marginBottom: 6 },
  emptySub: { fontSize: 13, color: Colors.muted, textAlign: "center", marginBottom: 16 },
  browseBtn: {
    backgroundColor: Colors.green,
    paddingHorizontal: 20,
    paddingVertical: 12,
    borderRadius: Radius.md
  },
  browseBtnText: { color: "#FFF", fontWeight: "700", fontSize: 14 },
  deliveryBanner: {
    backgroundColor: Colors.greenContainer,
    padding: 12,
    borderRadius: Radius.md,
    borderWidth: 1,
    borderColor: "#CBE4B4"
  },
  deliveryBannerText: { color: Colors.greenOnContainer, fontWeight: "700", fontSize: 13 },
  lineCard: {
    flexDirection: "row",
    alignItems: "center",
    backgroundColor: Colors.surface,
    borderRadius: Radius.lg,
    padding: 12,
    borderWidth: 1,
    borderColor: Colors.outline,
    gap: 12
  },
  thumbBox: {
    width: 60,
    height: 60,
    borderRadius: Radius.md,
    alignItems: "center",
    justifyContent: "center"
  },
  thumbImg: { width: 46, height: 46 },
  thumbFallback: { fontSize: 16, fontWeight: "800", color: Colors.slate },
  lineBody: { flex: 1 },
  lineTitle: { fontSize: 14, fontWeight: "700", color: Colors.slate },
  lineVariant: { fontSize: 12, color: Colors.muted, marginTop: 2 },
  linePriceRow: { flexDirection: "row", alignItems: "center", gap: 6, marginTop: 4 },
  lineSelling: { fontSize: 14, fontWeight: "800", color: Colors.slate },
  lineMrp: { fontSize: 12, color: Colors.muted, textDecorationLine: "line-through" },
  saveLink: { fontSize: 11, color: Colors.green, fontWeight: "700", marginTop: 4 },
  stepper: {
    flexDirection: "row",
    alignItems: "center",
    backgroundColor: Colors.green,
    borderRadius: Radius.sm
  },
  stepBtn: { paddingHorizontal: 10, paddingVertical: 8 },
  stepBtnText: { color: "#FFF", fontWeight: "800", fontSize: 15 },
  stepQty: { color: "#FFF", fontWeight: "800", fontSize: 14, minWidth: 18, textAlign: "center" },
  billCard: {
    backgroundColor: Colors.surface,
    borderRadius: Radius.lg,
    padding: Spacing.lg,
    borderWidth: 1,
    borderColor: Colors.outline,
    gap: 8
  },
  billTitle: { fontSize: 15, fontWeight: "800", color: Colors.slate, marginBottom: 4 },
  billRow: { flexDirection: "row", justifyContent: "space-between", alignItems: "center" },
  billLabel: { fontSize: 13, color: Colors.slateSecondary },
  billVal: { fontSize: 13, fontWeight: "700", color: Colors.slate },
  divider: { height: 1, backgroundColor: Colors.outline, marginVertical: 4 },
  grandLabel: { fontSize: 15, fontWeight: "800", color: Colors.slate },
  grandVal: { fontSize: 16, fontWeight: "800", color: Colors.slate },
  savingsPill: {
    marginTop: 4,
    backgroundColor: Colors.greenContainer,
    borderRadius: Radius.sm,
    padding: 8,
    alignItems: "center"
  },
  savingsPillText: { fontSize: 12, fontWeight: "700", color: Colors.greenOnContainer },
  savedSection: {
    backgroundColor: Colors.surface,
    borderRadius: Radius.lg,
    padding: Spacing.lg,
    borderWidth: 1,
    borderColor: Colors.outline,
    gap: 10
  },
  savedHeading: { fontSize: 15, fontWeight: "800", color: Colors.slate },
  savedRow: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    paddingTop: 8,
    borderTopWidth: 1,
    borderTopColor: Colors.outline,
    gap: 10
  },
  savedName: { fontSize: 13, fontWeight: "700", color: Colors.slate },
  savedMeta: { fontSize: 12, color: Colors.muted, marginTop: 2 },
  moveBtn: {
    backgroundColor: Colors.greenContainer,
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: Radius.sm
  },
  moveBtnText: { fontSize: 12, fontWeight: "700", color: Colors.greenOnContainer },
  bottomBar: {
    position: "absolute",
    left: 0,
    right: 0,
    bottom: 0,
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    backgroundColor: Colors.surface,
    paddingHorizontal: Spacing.lg,
    paddingVertical: 12,
    borderTopWidth: 1,
    borderTopColor: Colors.outline
  },
  totalLabel: { fontSize: 11, color: Colors.muted },
  totalValue: { fontSize: 18, fontWeight: "800", color: Colors.slate },
  checkoutBtn: {
    backgroundColor: Colors.green,
    paddingHorizontal: 20,
    paddingVertical: 13,
    borderRadius: Radius.md
  },
  checkoutBtnText: { color: "#FFF", fontWeight: "800", fontSize: 14 }
});
