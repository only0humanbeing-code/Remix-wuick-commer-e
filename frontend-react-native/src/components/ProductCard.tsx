import React from "react";
import { Image, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { Colors, Radius, Spacing } from "../theme/theme";
import { Product } from "../types/models";
import { defaultVariant, discountPercent, inr } from "../utils/format";

interface ProductCardProps {
  product: Product;
  quantityInCart: number;
  isNotified: boolean;
  onPress: () => void;
  onAdd: () => void;
  onIncrement: () => void;
  onDecrement: () => void;
  onNotifyToggle: () => void;
}

export const ProductCard: React.FC<ProductCardProps> = ({
  product,
  quantityInCart,
  isNotified,
  onPress,
  onAdd,
  onIncrement,
  onDecrement,
  onNotifyToggle
}) => {
  const variant = defaultVariant(product);
  const disc = discountPercent(variant);
  const inStock = variant.stock > 0;

  return (
    <TouchableOpacity
      style={styles.card}
      activeOpacity={0.85}
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel={product.name}
    >
      <View style={[styles.artworkBox, { backgroundColor: product.colorHex || Colors.surfaceVariant }]}>
        {product.imageUrl ? (
          <Image source={{ uri: product.imageUrl }} style={styles.productImg} resizeMode="contain" />
        ) : (
          <Text style={styles.artworkTag}>{product.subBrand || product.imageKey.toUpperCase()}</Text>
        )}

        {disc > 0 && (
          <View style={styles.discountBadge}>
            <Text style={styles.discountText}>{disc}% OFF</Text>
          </View>
        )}

        <View style={[styles.vegBox, { borderColor: product.isVeg ? Colors.green : Colors.red }]}>
          <View style={[styles.vegDot, { backgroundColor: product.isVeg ? Colors.green : Colors.red }]} />
        </View>
      </View>

      <Text style={styles.title} numberOfLines={2}>
        {product.name}
      </Text>
      <Text style={styles.packLabel} numberOfLines={1}>
        {variant.label}
      </Text>

      <View style={styles.footerRow}>
        <View>
          <Text style={styles.sellingPrice}>{inr(variant.sellingPrice)}</Text>
          {variant.mrp > variant.sellingPrice && (
            <Text style={styles.mrpText}>{inr(variant.mrp)}</Text>
          )}
        </View>

        {!inStock ? (
          <TouchableOpacity
            style={[styles.notifyBtn, isNotified && styles.notifyBtnActive]}
            onPress={onNotifyToggle}
          >
            <Text style={[styles.notifyText, isNotified && styles.notifyTextActive]}>
              {isNotified ? "Notified" : "Notify"}
            </Text>
          </TouchableOpacity>
        ) : quantityInCart === 0 ? (
          <TouchableOpacity style={styles.addBtn} onPress={onAdd}>
            <Text style={styles.addBtnText}>ADD</Text>
          </TouchableOpacity>
        ) : (
          <View style={styles.stepper}>
            <TouchableOpacity style={styles.stepTouch} onPress={onDecrement}>
              <Text style={styles.stepSymbol}>-</Text>
            </TouchableOpacity>
            <Text style={styles.stepQty}>{quantityInCart}</Text>
            <TouchableOpacity style={styles.stepTouch} onPress={onIncrement}>
              <Text style={styles.stepSymbol}>+</Text>
            </TouchableOpacity>
          </View>
        )}
      </View>
    </TouchableOpacity>
  );
};

const styles = StyleSheet.create({
  card: {
    flex: 1,
    backgroundColor: Colors.surface,
    borderRadius: Radius.md,
    borderWidth: 1,
    borderColor: Colors.outline,
    padding: Spacing.sm,
    margin: 4
  },
  artworkBox: {
    height: 112,
    borderRadius: Radius.sm,
    alignItems: "center",
    justifyContent: "center",
    marginBottom: Spacing.sm,
    overflow: "hidden"
  },
  productImg: {
    width: "85%",
    height: "85%"
  },
  artworkTag: {
    fontSize: 12,
    fontWeight: "700",
    color: Colors.slateSecondary,
    textAlign: "center",
    paddingHorizontal: 6
  },
  discountBadge: {
    position: "absolute",
    top: 0,
    left: 0,
    backgroundColor: Colors.badgeRed,
    paddingHorizontal: 6,
    paddingVertical: 3,
    borderBottomRightRadius: Radius.sm
  },
  discountText: {
    color: "#FFFFFF",
    fontSize: 10,
    fontWeight: "800"
  },
  vegBox: {
    position: "absolute",
    bottom: 6,
    right: 6,
    width: 14,
    height: 14,
    borderWidth: 1.2,
    borderRadius: 2,
    alignItems: "center",
    justifyContent: "center",
    backgroundColor: "#FFFFFF"
  },
  vegDot: {
    width: 7,
    height: 7,
    borderRadius: 4
  },
  title: {
    fontSize: 13,
    fontWeight: "700",
    color: Colors.slate,
    minHeight: 36
  },
  packLabel: {
    fontSize: 11,
    color: Colors.muted,
    marginTop: 2
  },
  footerRow: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    marginTop: Spacing.sm
  },
  sellingPrice: {
    fontSize: 15,
    fontWeight: "800",
    color: Colors.slate
  },
  mrpText: {
    fontSize: 11,
    color: Colors.muted,
    textDecorationLine: "line-through"
  },
  addBtn: {
    borderWidth: 1.5,
    borderColor: Colors.green,
    backgroundColor: Colors.greenContainer,
    borderRadius: Radius.sm,
    paddingHorizontal: 14,
    paddingVertical: 6
  },
  addBtnText: {
    color: Colors.greenDark,
    fontWeight: "800",
    fontSize: 12
  },
  stepper: {
    flexDirection: "row",
    alignItems: "center",
    backgroundColor: Colors.green,
    borderRadius: Radius.sm,
    height: 30
  },
  stepTouch: {
    paddingHorizontal: 9,
    justifyContent: "center",
    height: "100%"
  },
  stepSymbol: {
    color: "#FFFFFF",
    fontSize: 15,
    fontWeight: "800"
  },
  stepQty: {
    color: "#FFFFFF",
    fontSize: 12,
    fontWeight: "800",
    minWidth: 16,
    textAlign: "center"
  },
  notifyBtn: {
    borderWidth: 1,
    borderColor: Colors.gold,
    backgroundColor: Colors.amberContainer,
    borderRadius: Radius.sm,
    paddingHorizontal: 10,
    paddingVertical: 6
  },
  notifyBtnActive: {
    borderColor: Colors.green,
    backgroundColor: Colors.greenContainer
  },
  notifyText: {
    fontSize: 11,
    fontWeight: "700",
    color: Colors.gold
  },
  notifyTextActive: {
    color: Colors.greenDark
  }
});
