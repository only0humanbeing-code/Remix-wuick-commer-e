import React, { useState } from "react";
import { ScrollView, StyleSheet, Text, TextInput, TouchableOpacity, View } from "react-native";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";
import { OrderStatus } from "../types/models";
import { defaultVariant, inr } from "../utils/format";

const ORDER_STATUSES: OrderStatus[] = [
  "PLACED",
  "PACKING",
  "OUT_FOR_DELIVERY",
  "DELIVERED",
  "CANCELLED"
];

export const AdminScreen: React.FC = () => {
  const {
    storeConfig,
    products,
    orders,
    adminUpdateConfig,
    adminUpsertProduct,
    adminUpdateOrderStatus
  } = useApp();

  const [fee, setFee] = useState(String(storeConfig.baseDeliveryFee));
  const [threshold, setThreshold] = useState(String(storeConfig.freeDeliveryThreshold));
  const [eta, setEta] = useState(String(storeConfig.etaMinutes));
  const [promo, setPromo] = useState(storeConfig.promoBannerText);

  const handleSaveConfig = async () => {
    await adminUpdateConfig({
      baseDeliveryFee: Number(fee) || 0,
      freeDeliveryThreshold: Number(threshold) || 199,
      etaMinutes: Number(eta) || 10,
      promoBannerText: promo.trim() || storeConfig.promoBannerText
    });
  };

  return (
    <ScrollView style={styles.root} contentContainerStyle={styles.content}>
      <View style={styles.card}>
        <Text style={styles.sectionTitle}>Store Delivery & Banner Settings</Text>

        <View style={styles.gridRow}>
          <View style={styles.field}>
            <Text style={styles.label}>Delivery Fee (₹)</Text>
            <TextInput style={styles.input} value={fee} onChangeText={setFee} keyboardType="numeric" />
          </View>
          <View style={styles.field}>
            <Text style={styles.label}>Free Above (₹)</Text>
            <TextInput
              style={styles.input}
              value={threshold}
              onChangeText={setThreshold}
              keyboardType="numeric"
            />
          </View>
          <View style={styles.field}>
            <Text style={styles.label}>ETA (mins)</Text>
            <TextInput style={styles.input} value={eta} onChangeText={setEta} keyboardType="numeric" />
          </View>
        </View>

        <Text style={styles.label}>Promo Banner Copy</Text>
        <TextInput style={styles.input} value={promo} onChangeText={setPromo} />

        <TouchableOpacity style={styles.saveBtn} onPress={handleSaveConfig}>
          <Text style={styles.saveBtnText}>Save Store Config</Text>
        </TouchableOpacity>
      </View>

      <View style={styles.card}>
        <Text style={styles.sectionTitle}>Quick Inventory & Price Control</Text>
        {products.slice(0, 6).map((prod) => {
          const v = defaultVariant(prod);
          return (
            <View key={prod.id} style={styles.itemRow}>
              <View style={{ flex: 1 }}>
                <Text style={styles.itemTitle} numberOfLines={1}>
                  {prod.name}
                </Text>
                <Text style={styles.itemMeta}>
                  {v.label} • Price {inr(v.sellingPrice)} • Stock {v.stock}
                </Text>
              </View>
              <TouchableOpacity
                style={styles.miniBtn}
                onPress={() => {
                  const nextVariants = prod.variants.map((item) =>
                    item.id === v.id ? { ...item, stock: item.stock + 5 } : item
                  );
                  adminUpsertProduct({ ...prod, variants: nextVariants });
                }}
              >
                <Text style={styles.miniBtnText}>+5 Stock</Text>
              </TouchableOpacity>
            </View>
          );
        })}
      </View>

      <View style={styles.card}>
        <Text style={styles.sectionTitle}>Order Fulfillment Status</Text>
        {orders.slice(0, 5).map((order) => (
          <View key={order.id} style={styles.orderBox}>
            <Text style={styles.itemTitle}>
              {order.id} • {inr(order.grandTotal)}
            </Text>
            <View style={styles.chipRow}>
              {ORDER_STATUSES.map((st) => {
                const active = order.status === st;
                return (
                  <TouchableOpacity
                    key={st}
                    style={[styles.statusChip, active && styles.statusChipActive]}
                    onPress={() => adminUpdateOrderStatus(order.id, st)}
                  >
                    <Text style={[styles.statusChipText, active && { color: "#FFF" }]}>
                      {st.replace(/_/g, " ")}
                    </Text>
                  </TouchableOpacity>
                );
              })}
            </View>
          </View>
        ))}
      </View>
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.surfaceVariant },
  content: { padding: Spacing.lg, gap: 14, paddingBottom: 32 },
  card: {
    backgroundColor: Colors.surface,
    borderRadius: Radius.lg,
    padding: Spacing.lg,
    borderWidth: 1,
    borderColor: Colors.outline,
    gap: 10
  },
  sectionTitle: { fontSize: 16, fontWeight: "800", color: Colors.slate },
  gridRow: { flexDirection: "row", gap: 8 },
  field: { flex: 1 },
  label: { fontSize: 11, fontWeight: "700", color: Colors.muted, marginBottom: 4 },
  input: {
    borderWidth: 1,
    borderColor: Colors.outline,
    borderRadius: Radius.sm,
    paddingHorizontal: 10,
    paddingVertical: 8,
    fontSize: 13,
    color: Colors.slate
  },
  saveBtn: {
    backgroundColor: Colors.green,
    borderRadius: Radius.md,
    paddingVertical: 12,
    alignItems: "center",
    marginTop: 4
  },
  saveBtnText: { color: "#FFF", fontWeight: "800", fontSize: 14 },
  itemRow: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    paddingTop: 8,
    borderTopWidth: 1,
    borderTopColor: Colors.outline,
    gap: 10
  },
  itemTitle: { fontSize: 13, fontWeight: "700", color: Colors.slate },
  itemMeta: { fontSize: 12, color: Colors.muted, marginTop: 2 },
  miniBtn: {
    backgroundColor: Colors.greenContainer,
    paddingHorizontal: 10,
    paddingVertical: 7,
    borderRadius: Radius.sm
  },
  miniBtnText: { fontSize: 12, fontWeight: "800", color: Colors.greenOnContainer },
  orderBox: {
    paddingTop: 10,
    borderTopWidth: 1,
    borderTopColor: Colors.outline,
    gap: 8
  },
  chipRow: { flexDirection: "row", flexWrap: "wrap", gap: 6 },
  statusChip: {
    borderWidth: 1,
    borderColor: Colors.outline,
    borderRadius: Radius.pill,
    paddingHorizontal: 10,
    paddingVertical: 5
  },
  statusChipActive: { backgroundColor: Colors.green, borderColor: Colors.green },
  statusChipText: { fontSize: 10, fontWeight: "700", color: Colors.slateSecondary }
});
