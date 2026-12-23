import React, { useState } from "react";
import { FlatList, StyleSheet, Text, TextInput, TouchableOpacity, View } from "react-native";
import { CartFloatingBanner } from "../components/CartFloatingBanner";
import { FilterSortModal } from "../components/FilterSortModal";
import { ProductCard } from "../components/ProductCard";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";

export const ProductListScreen: React.FC<{ navigation: any; route: any }> = ({
  navigation,
  route
}) => {
  const {
    filteredProducts,
    filterState,
    setFilterState,
    clearFilters,
    cartSummary,
    notifyProductIds,
    getCartQty,
    incrementCart,
    decrementCart,
    toggleNotify
  } = useApp();

  const [filterVisible, setFilterVisible] = useState(false);

  return (
    <View style={styles.root}>
      <View style={styles.searchRow}>
        <TextInput
          style={styles.searchInput}
          placeholder="Search products, brands..."
          value={filterState.query}
          onChangeText={(text) => setFilterState((prev) => ({ ...prev, query: text }))}
        />
        <TouchableOpacity style={styles.filterBtn} onPress={() => setFilterVisible(true)}>
          <Text style={styles.filterText}>Filter / Sort</Text>
        </TouchableOpacity>
      </View>

      <Text style={styles.countText}>
        {route.params?.title || "Catalog"} • {filteredProducts.length} items
      </Text>

      <FlatList
        data={filteredProducts}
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
        ListEmptyComponent={
          <View style={styles.emptyBox}>
            <Text style={styles.emptyText}>No products match your filters.</Text>
            <TouchableOpacity onPress={clearFilters}>
              <Text style={styles.resetLink}>Clear Filters</Text>
            </TouchableOpacity>
          </View>
        }
      />

      <CartFloatingBanner summary={cartSummary} onPress={() => navigation.navigate("Cart")} />

      <FilterSortModal
        visible={filterVisible}
        filterState={filterState}
        onUpdate={(next) => setFilterState((prev) => ({ ...prev, ...next }))}
        onReset={clearFilters}
        onClose={() => setFilterVisible(false)}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.background },
  searchRow: {
    flexDirection: "row",
    padding: Spacing.md,
    gap: 8,
    alignItems: "center"
  },
  searchInput: {
    flex: 1,
    borderWidth: 1,
    borderColor: Colors.outline,
    borderRadius: Radius.md,
    paddingHorizontal: 12,
    paddingVertical: 8,
    backgroundColor: Colors.surfaceVariant
  },
  filterBtn: {
    backgroundColor: Colors.greenContainer,
    borderRadius: Radius.md,
    paddingHorizontal: 12,
    paddingVertical: 10
  },
  filterText: { color: Colors.greenDark, fontWeight: "700", fontSize: 12 },
  countText: {
    paddingHorizontal: Spacing.md,
    paddingBottom: 6,
    fontSize: 12,
    fontWeight: "700",
    color: Colors.muted
  },
  emptyBox: { alignItems: "center", paddingTop: 48 },
  emptyText: { color: Colors.muted, fontSize: 14 },
  resetLink: { color: Colors.greenDark, fontWeight: "700", marginTop: 8 }
});
