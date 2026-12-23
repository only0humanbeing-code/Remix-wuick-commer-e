import React from "react";
import { ScrollView, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";

export const ManufacturerBrandsScreen: React.FC<{ navigation: any; route: any }> = ({
  navigation,
  route
}) => {
  const { brands, subBrandCatalog, clearFilters, setFilterState } = useApp();
  const brand = brands.find((b) => b.id === route.params?.brandId);
  const subBrands = subBrandCatalog[route.params?.brandId] || [];

  return (
    <ScrollView style={styles.root} contentContainerStyle={{ padding: Spacing.md }}>
      <Text style={styles.title}>{brand?.name || "Manufacturer Portfolio"}</Text>
      <Text style={styles.subtitle}>{brand?.tagline}</Text>

      <TouchableOpacity
        style={styles.viewAllBtn}
        onPress={() => {
          clearFilters();
          setFilterState((prev) => ({ ...prev, brandId: brand?.id || null }));
          navigation.navigate("BrandProducts", { brandId: brand?.id, subBrand: null });
        }}
      >
        <Text style={styles.viewAllText}>View All {brand?.name} Products →</Text>
      </TouchableOpacity>

      <View style={styles.grid}>
        {subBrands.map((sb) => (
          <TouchableOpacity
            key={sb.name}
            style={styles.card}
            onPress={() => {
              clearFilters();
              setFilterState((prev) => ({
                ...prev,
                brandId: brand?.id || null,
                subBrand: sb.name
              }));
              navigation.navigate("BrandProducts", {
                brandId: brand?.id,
                subBrand: sb.name
              });
            }}
          >
            <View style={[styles.badge, { backgroundColor: sb.colorHex }]}>
              <Text style={styles.badgeTxt}>{sb.name.slice(0, 2).toUpperCase()}</Text>
            </View>
            <Text style={styles.sbName}>{sb.name}</Text>
            <Text style={styles.sbTag} numberOfLines={2}>
              {sb.tagline}
            </Text>
          </TouchableOpacity>
        ))}
      </View>
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.background },
  title: { fontSize: 20, fontWeight: "800", color: Colors.slate },
  subtitle: { fontSize: 13, color: Colors.muted, marginTop: 4, marginBottom: 14 },
  viewAllBtn: {
    backgroundColor: Colors.greenContainer,
    borderRadius: Radius.md,
    padding: 12,
    marginBottom: 14
  },
  viewAllText: { color: Colors.greenDark, fontWeight: "800" },
  grid: { flexDirection: "row", flexWrap: "wrap", gap: 10 },
  card: {
    width: "48%",
    borderWidth: 1,
    borderColor: Colors.outline,
    borderRadius: Radius.md,
    padding: 12,
    backgroundColor: "#FFFFFF"
  },
  badge: {
    width: 40,
    height: 40,
    borderRadius: 20,
    alignItems: "center",
    justifyContent: "center",
    marginBottom: 8
  },
  badgeTxt: { color: "#FFFFFF", fontWeight: "800" },
  sbName: { fontSize: 14, fontWeight: "800", color: Colors.slate },
  sbTag: { fontSize: 11, color: Colors.muted, marginTop: 4 }
});
