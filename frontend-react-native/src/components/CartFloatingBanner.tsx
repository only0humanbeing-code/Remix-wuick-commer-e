import React from "react";
import { StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { Colors, Radius, Spacing } from "../theme/theme";
import { CartSummary } from "../types/models";
import { inr } from "../utils/format";

interface CartFloatingBannerProps {
  summary: CartSummary;
  onPress: () => void;
}

export const CartFloatingBanner: React.FC<CartFloatingBannerProps> = ({ summary, onPress }) => {
  if (summary.totalCount === 0) return null;

  return (
    <TouchableOpacity style={styles.banner} activeOpacity={0.9} onPress={onPress}>
      <View>
        <Text style={styles.countText}>
          {summary.totalCount} {summary.totalCount === 1 ? "item" : "items"} • {inr(summary.grandTotal)}
        </Text>
        <Text style={styles.subText}>
          {summary.amountForFreeDelivery <= 0
            ? "Free delivery unlocked!"
            : `Add ${inr(summary.amountForFreeDelivery)} more for free delivery`}
        </Text>
      </View>
      <Text style={styles.ctaText}>View Basket →</Text>
    </TouchableOpacity>
  );
};

const styles = StyleSheet.create({
  banner: {
    backgroundColor: Colors.green,
    marginHorizontal: Spacing.md,
    marginBottom: Spacing.sm,
    borderRadius: Radius.md,
    paddingHorizontal: Spacing.lg,
    paddingVertical: 12,
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    elevation: 4
  },
  countText: { color: "#FFFFFF", fontSize: 14, fontWeight: "800" },
  subText: { color: Colors.greenContainer, fontSize: 11, marginTop: 2 },
  ctaText: { color: "#FFFFFF", fontSize: 14, fontWeight: "800" }
});
