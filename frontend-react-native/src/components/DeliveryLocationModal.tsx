import React, { useState } from "react";
import { Modal, ScrollView, StyleSheet, Text, TextInput, TouchableOpacity, View } from "react-native";
import { Colors, Radius, Spacing } from "../theme/theme";
import { SavedAddress } from "../types/models";

interface DeliveryLocationModalProps {
  visible: boolean;
  addresses: SavedAddress[];
  onSelect: (addressId: string) => void;
  onSaveNew: (address: Partial<SavedAddress>) => Promise<void>;
  onClose: () => void;
}

export const DeliveryLocationModal: React.FC<DeliveryLocationModalProps> = ({
  visible,
  addresses,
  onSelect,
  onSaveNew,
  onClose
}) => {
  const [adding, setAdding] = useState(false);
  const [label, setLabel] = useState("Home");
  const [houseFlat, setHouseFlat] = useState("");
  const [streetArea, setStreetArea] = useState("");
  const [city, setCity] = useState("Bengaluru");
  const [pincode, setPincode] = useState("");

  const handleSave = async () => {
    if (!houseFlat.trim() || !streetArea.trim() || !pincode.trim()) return;
    await onSaveNew({
      label,
      houseFlat: houseFlat.trim(),
      streetArea: streetArea.trim(),
      city: city.trim() || "Bengaluru",
      pincode: pincode.trim(),
      isDefault: true
    });
    setAdding(false);
    setHouseFlat("");
    setStreetArea("");
    setPincode("");
    onClose();
  };

  return (
    <Modal visible={visible} transparent animationType="slide" onRequestClose={onClose}>
      <View style={styles.backdrop}>
        <View style={styles.sheet}>
          <View style={styles.header}>
            <Text style={styles.title}>Select Delivery Address</Text>
            <TouchableOpacity onPress={onClose}>
              <Text style={styles.closeText}>Close</Text>
            </TouchableOpacity>
          </View>

          <ScrollView style={{ maxHeight: 340 }}>
            {addresses.map((addr) => (
              <TouchableOpacity
                key={addr.id}
                style={[styles.addrCard, addr.isDefault && styles.addrCardActive]}
                onPress={() => {
                  onSelect(addr.id);
                  onClose();
                }}
              >
                <Text style={styles.addrLabel}>
                  {addr.label} {addr.isDefault ? "• Active" : ""}
                </Text>
                <Text style={styles.addrLine}>
                  {addr.houseFlat}, {addr.streetArea}, {addr.city} - {addr.pincode}
                </Text>
              </TouchableOpacity>
            ))}

            {adding && (
              <View style={styles.formBox}>
                <TextInput
                  style={styles.input}
                  placeholder="Label (Home / Work)"
                  value={label}
                  onChangeText={setLabel}
                />
                <TextInput
                  style={styles.input}
                  placeholder="Flat / House No."
                  value={houseFlat}
                  onChangeText={setHouseFlat}
                />
                <TextInput
                  style={styles.input}
                  placeholder="Street / Area"
                  value={streetArea}
                  onChangeText={setStreetArea}
                />
                <TextInput style={styles.input} placeholder="City" value={city} onChangeText={setCity} />
                <TextInput
                  style={styles.input}
                  placeholder="Pincode"
                  keyboardType="numeric"
                  value={pincode}
                  onChangeText={setPincode}
                />
                <TouchableOpacity style={styles.saveBtn} onPress={handleSave}>
                  <Text style={styles.saveText}>Save & Use Address</Text>
                </TouchableOpacity>
              </View>
            )}
          </ScrollView>

          {!adding && (
            <TouchableOpacity style={styles.addNewBtn} onPress={() => setAdding(true)}>
              <Text style={styles.addNewText}>+ Add New Address</Text>
            </TouchableOpacity>
          )}
        </View>
      </View>
    </Modal>
  );
};

const styles = StyleSheet.create({
  backdrop: { flex: 1, backgroundColor: "rgba(0,0,0,0.45)", justifyContent: "flex-end" },
  sheet: {
    backgroundColor: "#FFFFFF",
    borderTopLeftRadius: Radius.lg,
    borderTopRightRadius: Radius.lg,
    padding: Spacing.lg
  },
  header: { flexDirection: "row", justifyContent: "space-between", alignItems: "center", marginBottom: 12 },
  title: { fontSize: 17, fontWeight: "800", color: Colors.slate },
  closeText: { color: Colors.greenDark, fontWeight: "700" },
  addrCard: {
    padding: 12,
    borderRadius: Radius.md,
    borderWidth: 1,
    borderColor: Colors.outline,
    marginBottom: 8
  },
  addrCardActive: { borderColor: Colors.green, backgroundColor: Colors.greenContainer },
  addrLabel: { fontSize: 14, fontWeight: "800", color: Colors.slate },
  addrLine: { fontSize: 12, color: Colors.slateSecondary, marginTop: 2 },
  addNewBtn: {
    marginTop: 8,
    borderWidth: 1.5,
    borderColor: Colors.green,
    borderRadius: Radius.md,
    paddingVertical: 12,
    alignItems: "center"
  },
  addNewText: { color: Colors.greenDark, fontWeight: "800" },
  formBox: { marginTop: 10, gap: 8 },
  input: {
    borderWidth: 1,
    borderColor: Colors.outline,
    borderRadius: Radius.sm,
    paddingHorizontal: 10,
    paddingVertical: 8
  },
  saveBtn: {
    backgroundColor: Colors.green,
    borderRadius: Radius.md,
    paddingVertical: 12,
    alignItems: "center",
    marginTop: 4
  },
  saveText: { color: "#FFFFFF", fontWeight: "800" }
});
