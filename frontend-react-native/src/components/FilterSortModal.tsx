import React from "react";
import { Modal, StyleSheet, Switch, Text, TouchableOpacity, View } from "react-native";
import { Colors, Radius, Spacing } from "../theme/theme";
import { ProductFilterState, SortOption } from "../types/models";

interface FilterSortModalProps {
  visible: boolean;
  filterState: ProductFilterState;
  onUpdate: (next: Partial<ProductFilterState>) => void;
  onReset: () => void;
  onClose: () => void;
}

const SORT_OPTIONS: { key: SortOption; label: string }[] = [
  { key: "RELEVANCE", label: "Relevance" },
  { key: "PRICE_LOW_HIGH", label: "Price: Low to High" },
  { key: "PRICE_HIGH_LOW", label: "Price: High to Low" },
  { key: "DISCOUNT_HIGH", label: "Discount: High to Low" },
  { key: "SAVINGS_HIGH", label: "Highest Savings (₹)" }
];

export const FilterSortModal: React.FC<FilterSortModalProps> = ({
  visible,
  filterState,
  onUpdate,
  onReset,
  onClose
}) => (
  <Modal visible={visible} transparent animationType="slide" onRequestClose={onClose}>
    <View style={styles.backdrop}>
      <View style={styles.sheet}>
        <View style={styles.header}>
          <Text style={styles.title}>Sort & Filters</Text>
          <TouchableOpacity onPress={onReset}>
            <Text style={styles.resetText}>Reset</Text>
          </TouchableOpacity>
        </View>

        <Text style={styles.sectionTitle}>Sort By</Text>
        {SORT_OPTIONS.map((opt) => {
          const active = filterState.sortOption === opt.key;
          return (
            <TouchableOpacity
              key={opt.key}
              style={[styles.optionRow, active && styles.optionRowActive]}
              onPress={() => onUpdate({ sortOption: opt.key })}
            >
              <Text style={[styles.optionText, active && styles.optionTextActive]}>{opt.label}</Text>
            </TouchableOpacity>
          );
        })}

        <View style={styles.switchRow}>
          <Text style={styles.sectionTitle}>In-Stock Only</Text>
          <Switch
            value={filterState.inStockOnly}
            onValueChange={(v) => onUpdate({ inStockOnly: v })}
            trackColor={{ true: Colors.green }}
          />
        </View>

        <TouchableOpacity style={styles.applyBtn} onPress={onClose}>
          <Text style={styles.applyText}>Apply</Text>
        </TouchableOpacity>
      </View>
    </View>
  </Modal>
);

const styles = StyleSheet.create({
  backdrop: {
    flex: 1,
    backgroundColor: "rgba(0,0,0,0.45)",
    justifyContent: "flex-end"
  },
  sheet: {
    backgroundColor: "#FFFFFF",
    borderTopLeftRadius: Radius.lg,
    borderTopRightRadius: Radius.lg,
    padding: Spacing.lg
  },
  header: {
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center",
    marginBottom: Spacing.md
  },
  title: { fontSize: 18, fontWeight: "800", color: Colors.slate },
  resetText: { fontSize: 14, fontWeight: "700", color: Colors.red },
  sectionTitle: { fontSize: 14, fontWeight: "700", color: Colors.slate, marginVertical: 6 },
  optionRow: {
    paddingVertical: 10,
    paddingHorizontal: 12,
    borderRadius: Radius.sm,
    marginBottom: 4
  },
  optionRowActive: { backgroundColor: Colors.greenContainer },
  optionText: { fontSize: 14, color: Colors.slateSecondary },
  optionTextActive: { color: Colors.greenDark, fontWeight: "700" },
  switchRow: {
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center",
    marginVertical: Spacing.md
  },
  applyBtn: {
    backgroundColor: Colors.green,
    borderRadius: Radius.md,
    paddingVertical: 14,
    alignItems: "center"
  },
  applyText: { color: "#FFFFFF", fontWeight: "800", fontSize: 15 }
});
