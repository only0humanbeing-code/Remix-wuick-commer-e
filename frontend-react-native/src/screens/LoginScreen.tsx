import React, { useState } from "react";
import { StyleSheet, Text, TextInput, TouchableOpacity, View } from "react-native";
import { useApp } from "../state/AppContext";
import { Colors, Radius, Spacing } from "../theme/theme";

export const LoginScreen: React.FC<{ navigation: any }> = ({ navigation }) => {
  const { userProfile, loginWithOtp } = useApp();
  const [phone, setPhone] = useState(userProfile.phone || "9876543210");
  const [otp, setOtp] = useState("1234");
  const [loading, setLoading] = useState(false);

  const handleSubmit = async () => {
    if (phone.trim().length < 10) return;
    setLoading(true);
    const ok = await loginWithOtp(phone.trim(), otp.trim());
    setLoading(false);
    if (ok) {
      navigation.goBack();
    }
  };

  return (
    <View style={styles.root}>
      <View style={styles.card}>
        <Text style={styles.brand}>QuickKart</Text>
        <Text style={styles.title}>Sign in with Mobile OTP</Text>
        <Text style={styles.subtitle}>
          Enter your 10-digit store or personal mobile number. Demo OTP is 1234.
        </Text>

        <Text style={styles.label}>Mobile Number</Text>
        <TextInput
          style={styles.input}
          value={phone}
          onChangeText={setPhone}
          keyboardType="phone-pad"
          maxLength={10}
          placeholder="9876543210"
        />

        <Text style={styles.label}>4-Digit OTP</Text>
        <TextInput
          style={styles.input}
          value={otp}
          onChangeText={setOtp}
          keyboardType="number-pad"
          maxLength={4}
          placeholder="1234"
        />

        <TouchableOpacity
          style={[styles.btn, loading && { opacity: 0.65 }]}
          disabled={loading}
          onPress={handleSubmit}
        >
          <Text style={styles.btnText}>{loading ? "Verifying..." : "Verify & Continue"}</Text>
        </TouchableOpacity>
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  root: {
    flex: 1,
    backgroundColor: Colors.surfaceVariant,
    justifyContent: "center",
    padding: Spacing.lg
  },
  card: {
    backgroundColor: Colors.surface,
    borderRadius: Radius.lg,
    padding: Spacing.xl,
    borderWidth: 1,
    borderColor: Colors.outline,
    gap: 10
  },
  brand: { fontSize: 22, fontWeight: "800", color: Colors.green },
  title: { fontSize: 18, fontWeight: "800", color: Colors.slate },
  subtitle: { fontSize: 13, color: Colors.muted, marginBottom: 6 },
  label: { fontSize: 12, fontWeight: "700", color: Colors.slateSecondary },
  input: {
    borderWidth: 1,
    borderColor: Colors.outline,
    borderRadius: Radius.md,
    paddingHorizontal: 14,
    paddingVertical: 11,
    fontSize: 15,
    color: Colors.slate
  },
  btn: {
    marginTop: 8,
    backgroundColor: Colors.green,
    borderRadius: Radius.md,
    paddingVertical: 14,
    alignItems: "center"
  },
  btnText: { color: "#FFF", fontWeight: "800", fontSize: 15 }
});
