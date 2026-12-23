import React, { useEffect } from "react";
import { StatusBar } from "expo-status-bar";
import {
  ActivityIndicator,
  StyleSheet,
  Text,
  TouchableOpacity,
  View
} from "react-native";
import { SafeAreaProvider } from "react-native-safe-area-context";
import { AppNavigator } from "./src/navigation/AppNavigator";
import { AppProvider, useApp } from "./src/state/AppContext";
import { Colors, Radius, Spacing } from "./src/theme/theme";

const AppShell: React.FC = () => {
  const { isReady, error, toastMessage, clearToast, refreshBootstrap } = useApp();

  useEffect(() => {
    if (!toastMessage) return;
    const timer = setTimeout(() => {
      clearToast();
    }, 2600);
    return () => clearTimeout(timer);
  }, [toastMessage, clearToast]);

  if (!isReady) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" color={Colors.green} />
        <Text style={styles.loadingText}>Connecting to QuickKart store...</Text>
      </View>
    );
  }

  if (error) {
    return (
      <View style={styles.center}>
        <View style={styles.errorCard}>
          <Text style={styles.errorTitle}>Backend Not Reachable</Text>
          <Text style={styles.errorBody}>{error}</Text>
          <Text style={styles.errorHint}>
            Start the Node.js server (`npm run dev` in backend-nodejs) and verify
            EXPO_PUBLIC_API_BASE_URL in .env.
          </Text>
          <TouchableOpacity style={styles.retryBtn} onPress={refreshBootstrap}>
            <Text style={styles.retryText}>Retry Connection</Text>
          </TouchableOpacity>
        </View>
      </View>
    );
  }

  return (
    <View style={styles.root}>
      <StatusBar style="dark" />
      <AppNavigator />
      {toastMessage ? (
        <View style={styles.toast}>
          <Text style={styles.toastText}>{toastMessage}</Text>
        </View>
      ) : null}
    </View>
  );
};

export default function App() {
  return (
    <SafeAreaProvider>
      <AppProvider>
        <AppShell />
      </AppProvider>
    </SafeAreaProvider>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: Colors.background },
  center: {
    flex: 1,
    alignItems: "center",
    justifyContent: "center",
    padding: Spacing.xl,
    backgroundColor: Colors.surfaceVariant
  },
  loadingText: {
    marginTop: 12,
    fontSize: 14,
    fontWeight: "600",
    color: Colors.slateSecondary
  },
  errorCard: {
    backgroundColor: Colors.surface,
    borderRadius: Radius.lg,
    padding: Spacing.xl,
    borderWidth: 1,
    borderColor: Colors.outline,
    gap: 10,
    width: "100%"
  },
  errorTitle: { fontSize: 18, fontWeight: "800", color: Colors.red },
  errorBody: { fontSize: 13, color: Colors.slate },
  errorHint: { fontSize: 12, color: Colors.muted },
  retryBtn: {
    marginTop: 6,
    backgroundColor: Colors.green,
    borderRadius: Radius.md,
    paddingVertical: 12,
    alignItems: "center"
  },
  retryText: { color: "#FFF", fontWeight: "800", fontSize: 14 },
  toast: {
    position: "absolute",
    bottom: 84,
    left: 20,
    right: 20,
    backgroundColor: Colors.slate,
    paddingHorizontal: 16,
    paddingVertical: 11,
    borderRadius: Radius.md,
    alignItems: "center"
  },
  toastText: { color: "#FFF", fontSize: 13, fontWeight: "700" }
});
