import React, { useState } from "react";
import { ScrollView, StyleSheet, Text, TouchableOpacity, View } from "react-native";
import { DeliveryLocationModal } from "../components/DeliveryLocationModal";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";
import { inr } from "../utils/format";

export const AccountScreen: React.FC<{ navigation: any }> = ({ navigation }) => {
  const {
    userProfile,
    addresses,
    activeAddress,
    orders,
    savedProductIds,
    topUpWallet,
    logout,
    setDefaultAddress,
    saveAddress
  } = useApp();

  const [locationModalVisible, setLocationModalVisible] = useState(false);

  return (
    <View style={styles.root}>
      <View style={styles.header}>
        <Text style={styles.headerTitle}>Account</Text>
      </View>

      <ScrollView contentContainerStyle={styles.scrollContent}>
        <View style={styles.profileCard}>
          <View style={styles.avatar}>
            <Text style={styles.avatarText}>
              {userProfile.name ? userProfile.name[0].toUpperCase() : "Q"}
            </Text>
          </View>
          <View style={{ flex: 1 }}>
            <Text style={styles.userName}>
              {userProfile.isLoggedIn ? userProfile.name : "Guest Retailer"}
            </Text>
            <Text style={styles.userSub}>
              {userProfile.isLoggedIn
                ? `+91 ${userProfile.phone} • ${userProfile.email}`
                : "Sign in with mobile OTP to sync wallet & orders"}
            </Text>
          </View>
          {!userProfile.isLoggedIn ? (
            <TouchableOpacity
              style={styles.loginBtn}
              onPress={() => navigation.navigate("Login")}
            >
              <Text style={styles.loginBtnText}>Login</Text>
            </TouchableOpacity>
          ) : null}
        </View>

        <View style={styles.walletCard}>
          <View style={styles.walletHeader}>
            <View>
              <Text style={styles.walletLabel}>QuickKart Wallet</Text>
              <Text style={styles.walletBalance}>{inr(userProfile.walletBalance)}</Text>
            </View>
            <View style={styles.topUpRow}>
              <TouchableOpacity style={styles.topUpBtn} onPress={() => topUpWallet(200)}>
                <Text style={styles.topUpText}>+₹200</Text>
              </TouchableOpacity>
              <TouchableOpacity style={styles.topUpBtn} onPress={() => topUpWallet(500)}>
                <Text style={styles.topUpText}>+₹500</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>

        <View style={styles.menuCard}>
          <TouchableOpacity
            style={styles.menuRow}
            onPress={() => setLocationModalVisible(true)}
          >
            <View>
              <Text style={styles.menuTitle}>Saved Addresses ({addresses.length})</Text>
              <Text style={styles.menuSub} numberOfLines={1}>
                {activeAddress
                  ? `${activeAddress.label}: ${activeAddress.houseFlat}, ${activeAddress.streetArea}`
                  : "Add delivery address"}
              </Text>
            </View>
            <Text style={styles.chevron}>Manage</Text>
          </TouchableOpacity>

          <TouchableOpacity
            style={styles.menuRow}
            onPress={() => navigation.navigate("Orders")}
          >
            <View>
              <Text style={styles.menuTitle}>My Orders ({orders.length})</Text>
              <Text style={styles.menuSub}>Track deliveries & reorder past baskets</Text>
            </View>
            <Text style={styles.chevron}>View</Text>
          </TouchableOpacity>

          <TouchableOpacity
            style={styles.menuRow}
            onPress={() => navigation.navigate("Cart")}
          >
            <View>
              <Text style={styles.menuTitle}>Saved Items ({savedProductIds.length})</Text>
              <Text style={styles.menuSub}>Wishlist items ready to move into cart</Text>
            </View>
            <Text style={styles.chevron}>Open</Text>
          </TouchableOpacity>

          <TouchableOpacity
            style={[styles.menuRow, { borderBottomWidth: 0 }]}
            onPress={() => navigation.navigate("Admin")}
          >
            <View>
              <Text style={styles.menuTitle}>Store Admin Console</Text>
              <Text style={styles.menuSub}>Update prices, stock, delivery fees & order status</Text>
            </View>
            <Text style={styles.chevron}>Open</Text>
          </TouchableOpacity>
        </View>

        {userProfile.isLoggedIn ? (
          <TouchableOpacity style={styles.logoutBtn} onPress={logout}>
            <Text style={styles.logoutText}>Sign Out</Text>
          </TouchableOpacity>
        ) : null}
      </ScrollView>

      <DeliveryLocationModal
        visible={locationModalVisible}
        addresses={addresses}
        onClose={() => setLocationModalVisible(false)}
        onSelectAddress={setDefaultAddress}
        onSaveNewAddress={saveAddress}
      />
    </View>
  );
};

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.surfaceVariant },
  header: {
    backgroundColor: Colors.surface,
    paddingHorizontal: Spacing.lg,
    paddingTop: 48,
    paddingBottom: 14,
    borderBottomWidth: 1,
    borderBottomColor: Colors.outline
  },
  headerTitle: { fontSize: 20, fontWeight: "800", color: Colors.slate },
  scrollContent: { padding: Spacing.lg, gap: 14, paddingBottom: 32 },
  profileCard: {
    flexDirection: "row",
    alignItems: "center",
    backgroundColor: Colors.surface,
    padding: Spacing.lg,
    borderRadius: Radius.lg,
    borderWidth: 1,
    borderColor: Colors.outline,
    gap: 12
  },
  avatar: {
    width: 48,
    height: 48,
    borderRadius: 24,
    backgroundColor: Colors.greenContainer,
    alignItems: "center",
    justifyContent: "center"
  },
  avatarText: { fontSize: 20, fontWeight: "800", color: Colors.greenOnContainer },
  userName: { fontSize: 16, fontWeight: "800", color: Colors.slate },
  userSub: { fontSize: 12, color: Colors.muted, marginTop: 2 },
  loginBtn: {
    backgroundColor: Colors.green,
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: Radius.sm
  },
  loginBtnText: { color: "#FFF", fontWeight: "700", fontSize: 13 },
  walletCard: {
    backgroundColor: Colors.greenDark,
    borderRadius: Radius.lg,
    padding: Spacing.lg
  },
  walletHeader: { flexDirection: "row", justifyContent: "space-between", alignItems: "center" },
  walletLabel: { color: "#DCFCE7", fontSize: 12, fontWeight: "600" },
  walletBalance: { color: "#FFF", fontSize: 24, fontWeight: "800", marginTop: 2 },
  topUpRow: { flexDirection: "row", gap: 8 },
  topUpBtn: {
    backgroundColor: "rgba(255,255,255,0.2)",
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: Radius.sm
  },
  topUpText: { color: "#FFF", fontWeight: "800", fontSize: 13 },
  menuCard: {
    backgroundColor: Colors.surface,
    borderRadius: Radius.lg,
    borderWidth: 1,
    borderColor: Colors.outline,
    paddingHorizontal: Spacing.lg
  },
  menuRow: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    paddingVertical: 14,
    borderBottomWidth: 1,
    borderBottomColor: Colors.outline,
    gap: 12
  },
  menuTitle: { fontSize: 14, fontWeight: "700", color: Colors.slate },
  menuSub: { fontSize: 12, color: Colors.muted, marginTop: 2, maxWidth: 240 },
  chevron: { fontSize: 12, fontWeight: "800", color: Colors.green },
  logoutBtn: {
    backgroundColor: Colors.redContainer,
    borderRadius: Radius.md,
    paddingVertical: 14,
    alignItems: "center"
  },
  logoutText: { color: Colors.red, fontWeight: "800", fontSize: 14 }
});
