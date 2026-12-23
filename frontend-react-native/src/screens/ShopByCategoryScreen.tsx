import React, { useState } from "react";
import { Image, ScrollView, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { CATEGORY_ICON_MAP } from "../assets/categoryIcons";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";

export const ShopByCategoryScreen: React.FC<{ navigation: any }> = ({ navigation }) => {
  const { taxonomy, clearFilters, setFilterState } = useApp();
  const [expandedId, setExpandedId] = useState<string | null>(taxonomy[0]?.id || null);

  return (
    <ScrollView style={styles.root} contentContainerStyle={{ padding: Spacing.md }}>
      <Text style={styles.title}>Shop by Category</Text>
      {taxonomy.map((group) => {
        const expanded = expandedId === group.id;
        const icon = CATEGORY_ICON_MAP[group.iconKey];
        return (
          <View key={group.id} style={styles.card}>
            <TouchableOpacity
              style={styles.headerRow}
              onPress={() => setExpandedId(expanded ? null : group.id)}
            >
              <View style={styles.iconBox}>
                {icon ? (
                  <Image source={icon} style={styles.iconImg} resizeMode="contain" />
                ) : (
                  <Text style={styles.fallback}>{group.title.slice(0, 2)}</Text>
                )}
              </View>
              <Text style={styles.groupTitle}>{group.title}</Text>
              <Text style={styles.chevron}>{expanded ? "▲" : "▼"}</Text>
            </TouchableOpacity>

            {expanded && (
              <View style={styles.subList}>
                <TouchableOpacity
                  style={styles.subChipAll}
                  onPress={() => {
                    clearFilters();
                    setFilterState((prev) => ({ ...prev, shopCategory: group.title }));
                    navigation.navigate("ProductList", { title: group.title });
                  }}
                >
                  <Text style={styles.subChipAllText}>All {group.title}</Text>
                </TouchableOpacity>
                {group.subcategories.map((sub) => (
                  <TouchableOpacity
                    key={sub}
                    style={styles.subChip}
                    onPress={() => {
                      clearFilters();
                      setFilterState((prev) => ({
                        ...prev,
                        shopCategory: group.title,
                        subCategory: sub
                      }));
                      navigation.navigate("ProductList", { title: sub });
                    }}
                  >
                    <Text style={styles.subChipText}>{sub}</Text>
                  </TouchableOpacity>
                ))}
              </View>
            )}
          </View>
        );
      })}
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.background },
  title: { fontSize: 20, fontWeight: "800", color: Colors.slate, marginBottom: Spacing.md },
  card: {
    borderWidth: 1,
    borderColor: Colors.outline,
    borderRadius: Radius.md,
    marginBottom: Spacing.sm,
    backgroundColor: "#FFFFFF",
    overflow: "hidden"
  },
  headerRow: {
    flexDirection: "row",
    alignItems: "center",
    padding: Spacing.md
  },
  iconBox: {
    width: 48,
    height: 38,
    marginRight: Spacing.md,
    alignItems: "center",
    justifyContent: "center"
  },
  iconImg: { width: "100%", height: "100%" },
  fallback: { fontWeight: "800", color: Colors.greenDark },
  groupTitle: { flex: 1, fontSize: 14, fontWeight: "700", color: Colors.slate },
  chevron: { color: Colors.muted, fontSize: 12 },
  subList: {
    flexDirection: "row",
    flexWrap: "wrap",
    gap: 8,
    paddingHorizontal: Spacing.md,
    paddingBottom: Spacing.md
  },
  subChipAll: {
    backgroundColor: Colors.greenContainer,
    borderColor: Colors.green,
    borderWidth: 1,
    borderRadius: Radius.pill,
    paddingHorizontal: 12,
    paddingVertical: 6
  },
  subChipAllText: { fontSize: 12, fontWeight: "700", color: Colors.greenDark },
  subChip: {
    backgroundColor: Colors.surfaceVariant,
    borderRadius: Radius.pill,
    paddingHorizontal: 12,
    paddingVertical: 6
  },
  subChipText: { fontSize: 12, color: Colors.slate }
});
