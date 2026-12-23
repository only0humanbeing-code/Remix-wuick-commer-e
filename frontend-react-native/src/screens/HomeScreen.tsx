import React, { useState } from "react";
import { Image, ScrollView, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { CATEGORY_ICON_MAP } from "../assets/categoryIcons";
import { CartFloatingBanner } from "../components/CartFloatingBanner";
import { DeliveryLocationModal } from "../components/DeliveryLocationModal";
import { PastOrdersCarouselSection } from "../components/PastOrdersCarouselSection";
import { ProductCard } from "../components/ProductCard";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";

export const HomeScreen: React.FC<{ navigation: any }> = ({ navigation }) => {
  const {
    brands,
    taxonomy,
    products,
    orders,
    storeConfig,
    activeAddress,
    addresses,
    cartSummary,
    notifyProductIds,
    getCartQty,
    incrementCart,
    decrementCart,
    toggleNotify,
    setFilterState,
    clearFilters,
    setDefaultAddress,
    saveAddress
  } = useApp();

  const [locationModalVisible, setLocationModalVisible] = useState(false);

  const featuredProducts = products.filter((p) => p.isFeatured).slice(0, 8);

  return (
    <View style={styles.root}>
      <ScrollView showsVerticalScrollIndicator={false}>
        <View style={styles.header}>
          <TouchableOpacity onPress={() => setLocationModalVisible(true)}>
            <Text style={styles.etaBadge}>DELIVERY IN {storeConfig.etaMinutes} MINS</Text>
            <Text style={styles.addressText} numberOfLines={1}>
              {activeAddress
                ? `${activeAddress.label} - ${activeAddress.houseFlat}, ${activeAddress.streetArea}`
                : "Select delivery address"}
            </Text>
          </TouchableOpacity>

          <TouchableOpacity
            style={styles.searchBar}
            onPress={() => {
              clearFilters();
              navigation.navigate("ProductList", { title: "Search QuickKart" });
            }}
          >
            <Text style={styles.searchPlaceholder}>Search atta, snacks, soaps, beverages...</Text>
          </TouchableOpacity>

          <View style={styles.promoPill}>
            <Text style={styles.promoText}>{storeConfig.promoBannerText}</Text>
          </View>
        </View>

        <PastOrdersCarouselSection
          products={products}
          orders={orders}
          taxonomy={taxonomy}
          getCartQty={getCartQty}
          onProductPress={(p) => navigation.navigate("ProductDetail", { productId: p.id })}
          onAdd={(p) => incrementCart(p)}
          onIncrement={(p) => incrementCart(p)}
          onDecrement={(p) => decrementCart(p)}
        />

        <View style={styles.section}>
          <View style={styles.sectionRow}>
            <Text style={styles.sectionTitle}>Shop by Category</Text>
            <TouchableOpacity onPress={() => navigation.navigate("Categories")}>
              <Text style={styles.seeAll}>See all</Text>
            </TouchableOpacity>
          </View>
          <View style={styles.grid3}>
            {taxonomy.slice(0, 9).map((group) => {
              const icon = CATEGORY_ICON_MAP[group.iconKey];
              return (
                <TouchableOpacity
                  key={group.id}
                  style={styles.catTile}
                  onPress={() => {
                    clearFilters();
                    setFilterState((prev) => ({ ...prev, shopCategory: group.title }));
                    navigation.navigate("ProductList", { title: group.title });
                  }}
                >
                  <View style={styles.catImgBox}>
                    {icon ? (
                      <Image source={icon} style={styles.catImg} resizeMode="contain" />
                    ) : (
                      <Text style={styles.catFallback}>{group.title.slice(0, 2)}</Text>
                    )}
                  </View>
                  <Text style={styles.catLabel} numberOfLines={2}>
                    {group.title}
                  </Text>
                </TouchableOpacity>
              );
            })}
          </View>
        </View>

        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Shop by Manufacturer</Text>
          <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ gap: 10 }}>
            {brands.slice(0, 10).map((brand) => (
              <TouchableOpacity
                key={brand.id}
                style={styles.brandChip}
                onPress={() => navigation.navigate("ManufacturerBrands", { brandId: brand.id })}
              >
                <View style={[styles.brandBadge, { backgroundColor: brand.colorHex }]}>
                  <Text style={styles.brandInitials}>{brand.name.slice(0, 2).toUpperCase()}</Text>
                </View>
                <Text style={styles.brandName} numberOfLines={1}>
                  {brand.name}
                </Text>
                <Text style={styles.brandCount}>{brand.badgeText}</Text>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </View>

        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Featured Deals</Text>
          <View style={styles.grid2}>
            {featuredProducts.map((p) => (
              <View key={p.id} style={{ width: "50%" }}>
                <ProductCard
                  product={p}
                  quantityInCart={getCartQty(p.id, p.variants[0]?.id || "")}
                  isNotified={notifyProductIds.includes(p.id)}
                  onPress={() => navigation.navigate("ProductDetail", { productId: p.id })}
                  onAdd={() => incrementCart(p)}
                  onIncrement={() => incrementCart(p)}
                  onDecrement={() => decrementCart(p)}
                  onNotifyToggle={() => toggleNotify(p.id)}
                />
              </View>
            ))}
          </View>
        </View>
      </ScrollView>

      <CartFloatingBanner summary={cartSummary} onPress={() => navigation.navigate("Cart")} />

      <DeliveryLocationModal
        visible={locationModalVisible}
        addresses={addresses}
        onSelect={setDefaultAddress}
        onSaveNew={saveAddress}
        onClose={() => setLocationModalVisible(false)}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.background },
  header: {
    backgroundColor: Colors.green,
    paddingHorizontal: Spacing.md,
    paddingTop: Spacing.lg,
    paddingBottom: Spacing.md,
    borderBottomLeftRadius: Radius.lg,
    borderBottomRightRadius: Radius.lg
  },
  etaBadge: { color: Colors.amber, fontSize: 11, fontWeight: "800" },
  addressText: { color: "#FFFFFF", fontSize: 15, fontWeight: "800", marginTop: 2 },
  searchBar: {
    marginTop: Spacing.md,
    backgroundColor: "#FFFFFF",
    borderRadius: Radius.md,
    paddingHorizontal: 14,
    paddingVertical: 11
  },
  searchPlaceholder: { color: Colors.muted, fontSize: 13 },
  promoPill: {
    marginTop: Spacing.sm,
    backgroundColor: Colors.greenDark,
    alignSelf: "flex-start",
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: Radius.pill
  },
  promoText: { color: "#FFFFFF", fontSize: 11, fontWeight: "700" },
  section: { padding: Spacing.md },
  sectionRow: { flexDirection: "row", justifyContent: "space-between", alignItems: "center", marginBottom: 10 },
  sectionTitle: { fontSize: 18, fontWeight: "800", color: Colors.slate, marginBottom: 10 },
  seeAll: { color: Colors.greenDark, fontWeight: "700", fontSize: 13 },
  grid3: { flexDirection: "row", flexWrap: "wrap" },
  catTile: { width: "33.33%", padding: 4, alignItems: "center", marginBottom: 8 },
  catImgBox: {
    width: "100%",
    height: 76,
    backgroundColor: Colors.surfaceVariant,
    borderRadius: Radius.md,
    alignItems: "center",
    justifyContent: "center",
    padding: 6
  },
  catImg: { width: "100%", height: "100%" },
  catFallback: { fontWeight: "800", color: Colors.greenDark },
  catLabel: { fontSize: 11, fontWeight: "600", color: Colors.slate, textAlign: "center", marginTop: 4 },
  brandChip: {
    width: 116,
    borderRadius: Radius.md,
    borderWidth: 1,
    borderColor: Colors.outline,
    padding: Spacing.sm,
    alignItems: "center",
    backgroundColor: "#FFFFFF"
  },
  brandBadge: {
    width: 44,
    height: 44,
    borderRadius: 22,
    alignItems: "center",
    justifyContent: "center"
  },
  brandInitials: { color: "#FFFFFF", fontWeight: "800", fontSize: 14 },
  brandName: { fontSize: 12, fontWeight: "700", color: Colors.slate, marginTop: 6 },
  brandCount: { fontSize: 10, color: Colors.muted, marginTop: 2 },
  grid2: { flexDirection: "row", flexWrap: "wrap" }
});
