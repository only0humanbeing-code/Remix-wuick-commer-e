import React, { useMemo, useState } from "react";
import { FlatList, Image, ScrollView, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { CATEGORY_ICON_MAP } from "../assets/categoryIcons";
import { Colors, Radius, Spacing } from "../theme/theme";
import { OrderRecord, Product, ShopCategoryGroup } from "../types/models";
import { defaultVariant, discountPercent } from "../utils/format";

interface TabOption {
  id: string;
  title: string;
  iconKey: string;
  matches: (p: Product) => boolean;
}

interface PastOrdersCarouselSectionProps {
  products: Product[];
  orders: OrderRecord[];
  taxonomy: ShopCategoryGroup[];
  getCartQty: (productId: string, variantId: string) => number;
  onProductPress: (product: Product) => void;
  onAdd: (product: Product) => void;
  onIncrement: (product: Product) => void;
  onDecrement: (product: Product) => void;
}

export const PastOrdersCarouselSection: React.FC<PastOrdersCarouselSectionProps> = ({
  products,
  orders,
  taxonomy,
  getCartQty,
  onProductPress,
  onAdd,
  onIncrement,
  onDecrement
}) => {
  const tabs = useMemo<TabOption[]>(() => {
    const quickTabs: TabOption[] = [
      { id: "top_picks", title: "Top Picks", iconKey: "top_picks", matches: () => true },
      {
        id: "beauty",
        title: "Beauty",
        iconKey: "beauty",
        matches: (p) => p.shopCategory === "Body Care & Beauty"
      },
      {
        id: "masala_spices",
        title: "Masala, sugar & spices",
        iconKey: "masala_spices",
        matches: (p) => ["Masalas & Spices", "Salt, Sugar & Jaggery"].includes(p.subCategory)
      },
      {
        id: "atta_rice_grains",
        title: "Atta, rice & grains",
        iconKey: "atta_rice_grains",
        matches: (p) =>
          ["Atta, Flours & Sooji", "Rice & Rice Products", "Organic Staples"].includes(p.subCategory)
      },
      {
        id: "tea_coffee",
        title: "Tea & coffee",
        iconKey: "tea_coffee",
        matches: (p) => ["Tea", "Coffee"].includes(p.subCategory)
      },
      {
        id: "noodles_pasta",
        title: "Noodles & pasta",
        iconKey: "noodles_pasta",
        matches: (p) => ["Noodle, Pasta, Vermicelli", "Ready To Cook & Eat"].includes(p.subCategory)
      },
      {
        id: "dal_pulses",
        title: "Dal & pulses",
        iconKey: "dal_pulses",
        matches: (p) => p.subCategory === "Dals & Pulses"
      },
      {
        id: "bath_body",
        title: "Bath & body",
        iconKey: "bath_body",
        matches: (p) => ["Bath & Hand Wash", "Oral Care", "Feminine Hygiene"].includes(p.subCategory)
      },
      {
        id: "oil_ghee",
        title: "Oil & ghee",
        iconKey: "oil_ghee",
        matches: (p) => ["Edible Oils & Ghee", "Oils & Vinegar"].includes(p.subCategory)
      },
      {
        id: "breakfast_instant",
        title: "Breakfast & instant",
        iconKey: "breakfast_instant",
        matches: (p) =>
          p.categoryId === "cat_breakfast" ||
          ["Breakfast Cereals", "Cereals & Breakfast", "Ready To Cook & Eat"].includes(p.subCategory)
      },
      {
        id: "frozen_instant",
        title: "Frozen & instant",
        iconKey: "frozen_instant",
        matches: (p) => p.categoryId === "cat_frozen" || p.subCategory === "Fresh & Frozen"
      }
    ];

    const deptTabs: TabOption[] = taxonomy.map((g) => ({
      id: g.id,
      title: g.title,
      iconKey: g.iconKey,
      matches: (p) => p.shopCategory === g.title
    }));

    return [...quickTabs, ...deptTabs];
  }, [taxonomy]);

  const [selectedTabId, setSelectedTabId] = useState("top_picks");
  const activeTab = tabs.find((t) => t.id === selectedTabId) || tabs[0];

  const pastIds = useMemo(
    () => new Set(orders.flatMap((o) => o.items.map((i) => i.productId))),
    [orders]
  );

  const tabProducts = useMemo(() => {
    const matched = products.filter(activeTab.matches);
    const pool = matched.length > 0 ? matched : products;
    return [...pool]
      .sort((a, b) => Number(pastIds.has(b.id)) - Number(pastIds.has(a.id)))
      .slice(0, 12);
  }, [products, activeTab, pastIds]);

  if (products.length === 0) return null;

  return (
    <View style={styles.container}>
      <Text style={styles.heading}>Based on your Past Orders</Text>

      <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={styles.tabsRow}>
        {tabs.map((tab) => {
          const selected = tab.id === activeTab.id;
          const iconSource = CATEGORY_ICON_MAP[tab.iconKey];
          return (
            <TouchableOpacity
              key={tab.id}
              style={[styles.tabItem, selected && styles.tabItemSelected]}
              onPress={() => setSelectedTabId(tab.id)}
            >
              <View style={styles.tabIconWrap}>
                {iconSource ? (
                  <Image source={iconSource} style={styles.tabIconImg} resizeMode="contain" />
                ) : (
                  <View style={styles.tabFallbackBadge}>
                    <Text style={styles.tabFallbackText}>{tab.title.slice(0, 2).toUpperCase()}</Text>
                  </View>
                )}
              </View>
              <Text style={[styles.tabLabel, selected && styles.tabLabelSelected]} numberOfLines={2}>
                {tab.title}
              </Text>
            </TouchableOpacity>
          );
        })}
      </ScrollView>

      <View style={styles.shelf}>
        <FlatList
          horizontal
          data={tabProducts}
          keyExtractor={(item) => item.id}
          showsHorizontalScrollIndicator={false}
          contentContainerStyle={styles.shelfContent}
          renderItem={({ item }) => {
            const v = defaultVariant(item);
            const disc = discountPercent(v);
            const qty = getCartQty(item.id, v.id);
            const inStock = v.stock > 0;
            return (
              <TouchableOpacity style={styles.shelfCard} onPress={() => onProductPress(item)}>
                {disc > 0 && (
                  <View style={styles.shelfBadge}>
                    <Text style={styles.shelfBadgeText}>{disc}%{"\n"}OFF</Text>
                  </View>
                )}
                <View style={[styles.shelfArt, { backgroundColor: item.colorHex || Colors.surfaceVariant }]}>
                  <Text style={styles.shelfSubBrand} numberOfLines={1}>
                    {item.subBrand || item.imageKey}
                  </Text>
                </View>
                <Text style={styles.shelfTitle} numberOfLines={2}>
                  {item.name}
                </Text>
                <Text style={styles.shelfPack}>{v.label}</Text>
                <View style={styles.shelfBottom}>
                  <View>
                    <Text style={styles.shelfPrice}>₹{Math.round(v.sellingPrice)}</Text>
                    {v.mrp > v.sellingPrice && (
                      <Text style={styles.shelfMrp}>₹{Math.round(v.mrp)}</Text>
                    )}
                  </View>
                  {!inStock ? (
                    <View style={styles.oosTag}>
                      <Text style={styles.oosText}>OOS</Text>
                    </View>
                  ) : qty === 0 ? (
                    <TouchableOpacity style={styles.yellowPlusBtn} onPress={() => onAdd(item)}>
                      <Text style={styles.yellowPlusText}>+</Text>
                    </TouchableOpacity>
                  ) : (
                    <View style={styles.yellowStepper}>
                      <TouchableOpacity onPress={() => onDecrement(item)} style={styles.yStepBtn}>
                        <Text style={styles.yStepTxt}>-</Text>
                      </TouchableOpacity>
                      <Text style={styles.yStepQty}>{qty}</Text>
                      <TouchableOpacity onPress={() => onIncrement(item)} style={styles.yStepBtn}>
                        <Text style={styles.yStepTxt}>+</Text>
                      </TouchableOpacity>
                    </View>
                  )}
                </View>
              </TouchableOpacity>
            );
          }}
        />
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    backgroundColor: "#FFFFFF",
    paddingTop: Spacing.sm
  },
  heading: {
    fontSize: 18,
    fontWeight: "800",
    color: Colors.slate,
    paddingHorizontal: Spacing.md,
    marginBottom: Spacing.sm
  },
  tabsRow: {
    paddingHorizontal: Spacing.sm,
    gap: 6
  },
  tabItem: {
    width: 88,
    height: 102,
    borderTopLeftRadius: 10,
    borderTopRightRadius: 10,
    paddingHorizontal: 4,
    paddingVertical: 6,
    alignItems: "center"
  },
  tabItemSelected: {
    backgroundColor: Colors.mintTabEnd
  },
  tabIconWrap: {
    width: 62,
    height: 46,
    alignItems: "center",
    justifyContent: "center"
  },
  tabIconImg: {
    width: "100%",
    height: "100%"
  },
  tabFallbackBadge: {
    width: 42,
    height: 42,
    borderRadius: 21,
    backgroundColor: Colors.greenContainer,
    alignItems: "center",
    justifyContent: "center"
  },
  tabFallbackText: {
    color: Colors.greenDark,
    fontWeight: "800",
    fontSize: 12
  },
  tabLabel: {
    marginTop: 4,
    fontSize: 11,
    lineHeight: 13,
    textAlign: "center",
    color: Colors.muted,
    fontWeight: "500"
  },
  tabLabelSelected: {
    color: Colors.slate,
    fontWeight: "800"
  },
  shelf: {
    backgroundColor: Colors.shelfGray,
    paddingVertical: Spacing.md
  },
  shelfContent: {
    paddingHorizontal: Spacing.md,
    gap: 10
  },
  shelfCard: {
    width: 130,
    backgroundColor: "#FFFFFF",
    borderRadius: Radius.md,
    padding: Spacing.sm
  },
  shelfBadge: {
    position: "absolute",
    top: 0,
    left: 0,
    zIndex: 2,
    backgroundColor: Colors.badgeRed,
    paddingHorizontal: 6,
    paddingVertical: 3,
    borderTopLeftRadius: Radius.md,
    borderBottomRightRadius: Radius.md
  },
  shelfBadgeText: {
    color: "#FFFFFF",
    fontSize: 9,
    fontWeight: "800",
    textAlign: "center"
  },
  shelfArt: {
    height: 76,
    borderRadius: Radius.sm,
    alignItems: "center",
    justifyContent: "center",
    marginBottom: 6
  },
  shelfSubBrand: {
    fontSize: 11,
    fontWeight: "700",
    color: Colors.slateSecondary
  },
  shelfTitle: {
    fontSize: 12,
    fontWeight: "700",
    color: Colors.slate,
    height: 32
  },
  shelfPack: {
    fontSize: 11,
    color: Colors.muted,
    marginTop: 2
  },
  shelfBottom: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    marginTop: 8
  },
  shelfPrice: {
    fontSize: 14,
    fontWeight: "800",
    color: Colors.slate
  },
  shelfMrp: {
    fontSize: 10,
    color: Colors.muted,
    textDecorationLine: "line-through"
  },
  yellowPlusBtn: {
    width: 30,
    height: 30,
    borderRadius: 15,
    backgroundColor: Colors.amber,
    alignItems: "center",
    justifyContent: "center"
  },
  yellowPlusText: {
    fontSize: 18,
    fontWeight: "800",
    color: Colors.slate
  },
  yellowStepper: {
    flexDirection: "row",
    alignItems: "center",
    backgroundColor: Colors.amber,
    borderRadius: 15,
    height: 28,
    paddingHorizontal: 4
  },
  yStepBtn: { paddingHorizontal: 6 },
  yStepTxt: { fontWeight: "800", color: Colors.slate, fontSize: 14 },
  yStepQty: { fontWeight: "800", color: Colors.slate, fontSize: 11 },
  oosTag: {
    backgroundColor: Colors.outline,
    paddingHorizontal: 6,
    paddingVertical: 4,
    borderRadius: 6
  },
  oosText: { fontSize: 10, fontWeight: "700", color: Colors.muted }
});
