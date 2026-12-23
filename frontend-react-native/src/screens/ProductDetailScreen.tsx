import React, { useMemo, useState } from "react";
import { ScrollView, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";
import { defaultVariant, discountPercent, inrExact } from "../utils/format";

export const ProductDetailScreen: React.FC<{ navigation: any; route: any }> = ({
  navigation,
  route
}) => {
  const {
    products,
    brands,
    savedProductIds,
    notifyProductIds,
    getCartQty,
    incrementCart,
    decrementCart,
    toggleSaved,
    toggleNotify,
    clearFilters,
    setFilterState
  } = useApp();

  const product = products.find((p) => p.id === route.params?.productId);
  const [selectedVariantId, setSelectedVariantId] = useState(
    product ? defaultVariant(product).id : ""
  );

  const brand = useMemo(
    () => brands.find((b) => b.id === product?.brandId),
    [brands, product]
  );

  if (!product) {
    return (
      <View style={styles.center}>
        <Text>Product not found.</Text>
      </View>
    );
  }

  const activeVariant =
    product.variants.find((v) => v.id === selectedVariantId) || defaultVariant(product);
  const disc = discountPercent(activeVariant);
  const qty = getCartQty(product.id, activeVariant.id);
  const isSaved = savedProductIds.includes(product.id);
  const isNotified = notifyProductIds.includes(product.id);

  return (
    <View style={styles.root}>
      <ScrollView contentContainerStyle={{ padding: Spacing.lg, paddingBottom: 100 }}>
        <Text style={styles.title}>{product.name}</Text>

        <View style={styles.priceRow}>
          <Text style={styles.price}>{inrExact(activeVariant.sellingPrice)}</Text>
          {activeVariant.mrp > activeVariant.sellingPrice && (
            <Text style={styles.mrp}>MRP {inrExact(activeVariant.mrp)}</Text>
          )}
          {disc > 0 && (
            <View style={styles.discBadge}>
              <Text style={styles.discText}>{disc}% OFF</Text>
            </View>
          )}
        </View>
        <Text style={styles.taxMeta}>
          Inclusive of {product.gstPercent}% GST • HSN {product.hsnCode || "N/A"} • Art #{product.articleNo}
        </Text>

        <View style={[styles.heroCard, { backgroundColor: product.colorHex || Colors.surfaceVariant }]}>
          <Text style={styles.heroBrand}>{product.subBrand || brand?.name || "QuickKart"}</Text>
          <Text style={styles.heroEta}>Get it in 10 mins</Text>
        </View>

        <Text style={styles.sectionHeading}>Select Pack Size</Text>
        <View style={styles.variantRow}>
          {product.variants.map((v) => {
            const active = v.id === activeVariant.id;
            return (
              <TouchableOpacity
                key={v.id}
                style={[styles.variantCard, active && styles.variantCardActive]}
                onPress={() => setSelectedVariantId(v.id)}
              >
                <Text style={styles.variantLabel}>{v.label}</Text>
                <Text style={styles.variantPrice}>{inrExact(v.sellingPrice)}</Text>
                <Text style={styles.stockMeta}>
                  {v.stock > 0 ? `${v.stock} in stock` : "Out of stock"}
                </Text>
              </TouchableOpacity>
            );
          })}
        </View>

        <Text style={styles.sectionHeading}>About this product</Text>
        <Text style={styles.description}>{product.description}</Text>

        {brand && (
          <TouchableOpacity
            style={styles.brandMoreBtn}
            onPress={() => {
              clearFilters();
              setFilterState((prev) => ({
                ...prev,
                brandId: brand.id,
                subBrand: product.subBrand || null
              }));
              navigation.navigate("BrandProducts", {
                brandId: brand.id,
                subBrand: product.subBrand
              });
            }}
          >
            <Text style={styles.brandMoreText}>
              See more {product.subBrand || brand.name} products →
            </Text>
          </TouchableOpacity>
        )}

        <Text style={styles.sectionHeading}>Ratings & Reviews ({product.reviewCount})</Text>
        {product.reviews.map((rev) => (
          <View key={rev.id} style={styles.reviewCard}>
            <Text style={styles.reviewAuthor}>
              {rev.authorName} • ★ {rev.rating.toFixed(1)}
            </Text>
            <Text style={styles.reviewComment}>{rev.comment}</Text>
          </View>
        ))}
      </ScrollView>

      <View style={styles.bottomBar}>
        <TouchableOpacity
          style={styles.saveBtn}
          onPress={() => toggleSaved(product.id)}
        >
          <Text style={styles.saveBtnText}>{isSaved ? "Saved" : "Save For Later"}</Text>
        </TouchableOpacity>

        {activeVariant.stock <= 0 ? (
          <TouchableOpacity
            style={[styles.addBtn, { backgroundColor: Colors.gold }]}
            onPress={() => toggleNotify(product.id)}
          >
            <Text style={styles.addBtnText}>{isNotified ? "Notified ✓" : "Notify Me"}</Text>
          </TouchableOpacity>
        ) : qty === 0 ? (
          <TouchableOpacity
            style={styles.addBtn}
            onPress={() => incrementCart(product, activeVariant.id)}
          >
            <Text style={styles.addBtnText}>Add to Cart</Text>
          </TouchableOpacity>
        ) : (
          <View style={styles.stepperBar}>
            <TouchableOpacity onPress={() => decrementCart(product, activeVariant.id)} style={styles.stepTouch}>
              <Text style={styles.stepTxt}>-</Text>
            </TouchableOpacity>
            <Text style={styles.stepTxt}>{qty} in Cart</Text>
            <TouchableOpacity onPress={() => incrementCart(product, activeVariant.id)} style={styles.stepTouch}>
              <Text style={styles.stepTxt}>+</Text>
            </TouchableOpacity>
          </View>
        )}
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.background },
  center: { flex: 1, alignItems: "center", justifyContent: "center" },
  title: { fontSize: 19, fontWeight: "800", color: Colors.slate },
  priceRow: { flexDirection: "row", alignItems: "center", gap: 10, marginTop: 8 },
  price: { fontSize: 22, fontWeight: "800", color: Colors.slate },
  mrp: { fontSize: 14, color: Colors.muted, textDecorationLine: "line-through" },
  discBadge: { backgroundColor: Colors.green, borderRadius: 6, paddingHorizontal: 8, paddingVertical: 3 },
  discText: { color: "#FFFFFF", fontSize: 11, fontWeight: "800" },
  taxMeta: { fontSize: 12, color: Colors.muted, marginTop: 4 },
  heroCard: {
    height: 180,
    borderRadius: Radius.lg,
    marginVertical: Spacing.lg,
    alignItems: "center",
    justifyContent: "center"
  },
  heroBrand: { fontSize: 22, fontWeight: "800", color: Colors.slate },
  heroEta: { fontSize: 12, color: Colors.greenDark, fontWeight: "700", marginTop: 6 },
  sectionHeading: { fontSize: 15, fontWeight: "800", color: Colors.slate, marginTop: 12, marginBottom: 8 },
  variantRow: { flexDirection: "row", flexWrap: "wrap", gap: 10 },
  variantCard: {
    borderWidth: 1.5,
    borderColor: Colors.outline,
    borderRadius: Radius.md,
    padding: 10,
    minWidth: 110
  },
  variantCardActive: { borderColor: Colors.green, backgroundColor: Colors.greenContainer },
  variantLabel: { fontSize: 13, fontWeight: "700", color: Colors.slate },
  variantPrice: { fontSize: 15, fontWeight: "800", color: Colors.slate, marginTop: 2 },
  stockMeta: { fontSize: 11, color: Colors.greenDark, marginTop: 2 },
  description: { fontSize: 13, color: Colors.slateSecondary, lineHeight: 20 },
  brandMoreBtn: {
    marginTop: 14,
    padding: 12,
    borderRadius: Radius.md,
    backgroundColor: Colors.greenContainer
  },
  brandMoreText: { color: Colors.greenDark, fontWeight: "800", fontSize: 13 },
  reviewCard: {
    padding: 10,
    borderWidth: 1,
    borderColor: Colors.outline,
    borderRadius: Radius.sm,
    marginBottom: 8
  },
  reviewAuthor: { fontWeight: "700", fontSize: 12, color: Colors.slate },
  reviewComment: { fontSize: 12, color: Colors.slateSecondary, marginTop: 4 },
  bottomBar: {
    position: "absolute",
    bottom: 0,
    left: 0,
    right: 0,
    flexDirection: "row",
    height: 58
  },
  saveBtn: {
    flex: 1,
    backgroundColor: Colors.charcoalAction,
    alignItems: "center",
    justifyContent: "center"
  },
  saveBtnText: { color: "#FFFFFF", fontWeight: "700", fontSize: 14 },
  addBtn: {
    flex: 1,
    backgroundColor: Colors.coralAction,
    alignItems: "center",
    justifyContent: "center"
  },
  addBtnText: { color: "#FFFFFF", fontWeight: "800", fontSize: 14 },
  stepperBar: {
    flex: 1,
    backgroundColor: Colors.green,
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-around"
  },
  stepTouch: { padding: 12 },
  stepTxt: { color: "#FFFFFF", fontWeight: "800", fontSize: 15 }
});
