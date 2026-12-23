import React from "react";
import { FlatList, StyleSheet, Text, View } from "react-native";
import { CartFloatingBanner } from "../components/CartFloatingBanner";
import { ProductCard } from "../components/ProductCard";
import { useApp } from "../state/AppContext";
import { Colors, Spacing } from "../theme/theme";

export const BrandProductsScreen: React.FC<{ navigation: any; route: any }> = ({
  navigation,
  route
}) => {
  const {
    products,
    brands,
    cartSummary,
    notifyProductIds,
    getCartQty,
    incrementCart,
    decrementCart,
    toggleNotify
  } = useApp();

  const brandId: string | undefined = route.params?.brandId;
  const subBrand: string | null = route.params?.subBrand || null;
  const brand = brands.find((b) => b.id === brandId);

  const items = products.filter(
    (p) =>
      (!brandId || p.brandId === brandId) &&
      (!subBrand || p.subBrand.toLowerCase() === subBrand.toLowerCase())
  );

  return (
    <View style={styles.root}>
      <Text style={styles.title}>{subBrand || brand?.name || "Brand Store"}</Text>
      <FlatList
        data={items}
        numColumns={2}
        keyExtractor={(item) => item.id}
        contentContainerStyle={{ paddingHorizontal: Spacing.sm, paddingBottom: 90 }}
        renderItem={({ item }) => (
          <ProductCard
            product={item}
            quantityInCart={getCartQty(item.id, item.variants[0]?.id || "")}
            isNotified={notifyProductIds.includes(item.id)}
            onPress={() => navigation.navigate("ProductDetail", { productId: item.id })}
            onAdd={() => incrementCart(item)}
            onIncrement={() => incrementCart(item)}
            onDecrement={() => decrementCart(item)}
            onNotifyToggle={() => toggleNotify(item.id)}
          />
        )}
      />
      <CartFloatingBanner summary={cartSummary} onPress={() => navigation.navigate("Cart")} />
    </View>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.background },
  title: { fontSize: 18, fontWeight: "800", color: Colors.slate, padding: Spacing.md }
});
