import React from "react";
import { ScrollView, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";
import { OrderStatus } from "../types/models";
import { formatOrderDate, inr } from "../utils/format";

function statusColor(status: OrderStatus): { bg: string; text: string } {
  switch (status) {
    case "DELIVERED":
      return { bg: Colors.greenContainer, text: Colors.greenOnContainer };
    case "CANCELLED":
      return { bg: Colors.redContainer, text: Colors.red };
    case "OUT_FOR_DELIVERY":
      return { bg: Colors.blueContainer, text: Colors.blue };
    default:
      return { bg: Colors.amberContainer, text: Colors.gold };
  }
}

export const OrdersScreen: React.FC<{ navigation: any }> = ({ navigation }) => {
  const { orders, reorderOrder } = useApp();

  return (
    <View style={styles.root}>
      <View style={styles.header}>
        <Text style={styles.headerTitle}>Your Orders ({orders.length})</Text>
      </View>

      <ScrollView contentContainerStyle={styles.scrollContent}>
        {orders.length === 0 ? (
          <View style={styles.emptyCard}>
            <Text style={styles.emptyTitle}>No orders yet</Text>
            <Text style={styles.emptySub}>
              Once you place an order, track delivery status and reorder in one tap.
            </Text>
            <TouchableOpacity
              style={styles.shopBtn}
              onPress={() => navigation.navigate("Home")}
            >
              <Text style={styles.shopBtnText}>Start Shopping</Text>
            </TouchableOpacity>
          </View>
        ) : (
          orders.map((order) => {
            const badge = statusColor(order.status);
            return (
              <View key={order.id} style={styles.card}>
                <View style={styles.topRow}>
                  <View>
                    <Text style={styles.orderId}>{order.id}</Text>
                    <Text style={styles.orderDate}>{formatOrderDate(order.createdAtMillis)}</Text>
                  </View>
                  <View style={[styles.badge, { backgroundColor: badge.bg }]}>
                    <Text style={[styles.badgeText, { color: badge.text }]}>
                      {order.status.replace(/_/g, " ")}
                    </Text>
                  </View>
                </View>

                <Text style={styles.metaText} numberOfLines={2}>
                  {order.addressSnapshot}
                </Text>
                <Text style={styles.metaSub}>
                  {order.deliverySlotLabel} • {order.paymentMethodLabel}
                </Text>

                <View style={styles.itemsBox}>
                  {order.items.map((item, idx) => (
                    <View key={`${item.productId}-${item.variantId}-${idx}`} style={styles.itemRow}>
                      <Text style={styles.itemName} numberOfLines={1}>
                        {item.quantity}x {item.productName} ({item.variantLabel})
                      </Text>
                      <Text style={styles.itemPrice}>{inr(item.unitPrice * item.quantity)}</Text>
                    </View>
                  ))}
                </View>

                <View style={styles.footerRow}>
                  <View>
                    <Text style={styles.totalText}>Total: {inr(order.grandTotal)}</Text>
                    {order.totalSavings > 0 ? (
                      <Text style={styles.savedText}>Saved {inr(order.totalSavings)}</Text>
                    ) : null}
                  </View>

                  <TouchableOpacity
                    style={styles.reorderBtn}
                    onPress={async () => {
                      await reorderOrder(order);
                      navigation.navigate("Cart");
                    }}
                  >
                    <Text style={styles.reorderBtnText}>Reorder</Text>
                  </TouchableOpacity>
                </View>
              </View>
            );
          })
        )}
      </ScrollView>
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
  scrollContent: { padding: Spacing.lg, paddingBottom: 32, gap: 12 },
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
  shopBtn: {
    backgroundColor: Colors.green,
    paddingHorizontal: 20,
    paddingVertical: 12,
    borderRadius: Radius.md
  },
  shopBtnText: { color: "#FFF", fontWeight: "700", fontSize: 14 },
  card: {
    backgroundColor: Colors.surface,
    borderRadius: Radius.lg,
    padding: Spacing.lg,
    borderWidth: 1,
    borderColor: Colors.outline,
    gap: 8
  },
  topRow: { flexDirection: "row", justifyContent: "space-between", alignItems: "flex-start" },
  orderId: { fontSize: 15, fontWeight: "800", color: Colors.slate },
  orderDate: { fontSize: 12, color: Colors.muted, marginTop: 2 },
  badge: { paddingHorizontal: 10, paddingVertical: 4, borderRadius: Radius.pill },
  badgeText: { fontSize: 11, fontWeight: "800" },
  metaText: { fontSize: 12, color: Colors.slateSecondary },
  metaSub: { fontSize: 12, color: Colors.muted },
  itemsBox: {
    backgroundColor: Colors.surfaceVariant,
    borderRadius: Radius.md,
    padding: 10,
    gap: 6
  },
  itemRow: { flexDirection: "row", justifyContent: "space-between", gap: 8 },
  itemName: { flex: 1, fontSize: 12, fontWeight: "600", color: Colors.slate },
  itemPrice: { fontSize: 12, fontWeight: "700", color: Colors.slate },
  footerRow: {
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center",
    marginTop: 4
  },
  totalText: { fontSize: 15, fontWeight: "800", color: Colors.slate },
  savedText: { fontSize: 11, fontWeight: "700", color: Colors.green },
  reorderBtn: {
    backgroundColor: Colors.greenContainer,
    paddingHorizontal: 16,
    paddingVertical: 9,
    borderRadius: Radius.sm
  },
  reorderBtnText: { fontSize: 13, fontWeight: "800", color: Colors.greenOnContainer }
});
