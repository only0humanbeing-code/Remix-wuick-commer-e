import React from "react";
import { Ionicons } from "@expo/vector-icons";
import { createBottomTabNavigator } from "@react-navigation/bottom-tabs";
import { NavigationContainer } from "@react-navigation/native";
import { createNativeStackNavigator } from "@react-navigation/native-stack";
import { useApp } from "../state/AppContext";
import { Colors } from "../theme/theme";
import { AccountScreen } from "../screens/AccountScreen";
import { AdminScreen } from "../screens/AdminScreen";
import { BrandProductsScreen } from "../screens/BrandProductsScreen";
import { CartScreen } from "../screens/CartScreen";
import { CheckoutScreen } from "../screens/CheckoutScreen";
import { HomeScreen } from "../screens/HomeScreen";
import { LoginScreen } from "../screens/LoginScreen";
import { ManufacturerBrandsScreen } from "../screens/ManufacturerBrandsScreen";
import { OrdersScreen } from "../screens/OrdersScreen";
import { ProductDetailScreen } from "../screens/ProductDetailScreen";
import { ProductListScreen } from "../screens/ProductListScreen";
import { ShopByCategoryScreen } from "../screens/ShopByCategoryScreen";

export type MainTabParamList = {
  Home: undefined;
  Categories: undefined;
  Orders: undefined;
  Cart: undefined;
  Account: undefined;
};

export type RootStackParamList = {
  MainTabs: { screen?: keyof MainTabParamList } | undefined;
  ProductList: { title?: string } | undefined;
  ProductDetail: { productId: string };
  ManufacturerBrands: { brandId: string };
  BrandProducts: { brandId?: string; subBrand?: string | null };
  Checkout: undefined;
  Login: undefined;
  Admin: undefined;
};

const Tab = createBottomTabNavigator<MainTabParamList>();
const Stack = createNativeStackNavigator<RootStackParamList>();

const MainTabs: React.FC = () => {
  const { cartSummary } = useApp();

  return (
    <Tab.Navigator
      screenOptions={({ route }) => ({
        headerShown: false,
        tabBarActiveTintColor: Colors.green,
        tabBarInactiveTintColor: Colors.muted,
        tabBarStyle: {
          borderTopColor: Colors.outline,
          backgroundColor: Colors.surface,
          height: 60,
          paddingBottom: 6,
          paddingTop: 6
        },
        tabBarLabelStyle: {
          fontSize: 11,
          fontWeight: "700"
        },
        tabBarIcon: ({ focused, color, size }) => {
          let iconName: keyof typeof Ionicons.glyphMap = "home-outline";
          if (route.name === "Home") {
            iconName = focused ? "home" : "home-outline";
          } else if (route.name === "Categories") {
            iconName = focused ? "grid" : "grid-outline";
          } else if (route.name === "Orders") {
            iconName = focused ? "receipt" : "receipt-outline";
          } else if (route.name === "Cart") {
            iconName = focused ? "cart" : "cart-outline";
          } else if (route.name === "Account") {
            iconName = focused ? "person" : "person-outline";
          }
          return <Ionicons name={iconName} size={size} color={color} />;
        }
      })}
    >
      <Tab.Screen name="Home" component={HomeScreen} />
      <Tab.Screen name="Categories" component={ShopByCategoryScreen} />
      <Tab.Screen name="Orders" component={OrdersScreen} />
      <Tab.Screen
        name="Cart"
        component={CartScreen}
        options={{
          tabBarBadge: cartSummary.totalCount > 0 ? cartSummary.totalCount : undefined,
          tabBarBadgeStyle: { backgroundColor: Colors.green, color: "#FFFFFF" }
        }}
      />
      <Tab.Screen name="Account" component={AccountScreen} />
    </Tab.Navigator>
  );
};

export const AppNavigator: React.FC = () => {
  return (
    <NavigationContainer>
      <Stack.Navigator
        screenOptions={{
          headerStyle: { backgroundColor: Colors.surface },
          headerTintColor: Colors.slate,
          headerTitleStyle: { fontWeight: "800" }
        }}
      >
        <Stack.Screen
          name="MainTabs"
          component={MainTabs}
          options={{ headerShown: false }}
        />
        <Stack.Screen
          name="ProductList"
          component={ProductListScreen}
          options={({ route }) => ({
            title: route.params?.title || "Catalog"
          })}
        />
        <Stack.Screen
          name="ProductDetail"
          component={ProductDetailScreen}
          options={{ title: "Product Details" }}
        />
        <Stack.Screen
          name="ManufacturerBrands"
          component={ManufacturerBrandsScreen}
          options={{ title: "Brand Portfolio" }}
        />
        <Stack.Screen
          name="BrandProducts"
          component={BrandProductsScreen}
          options={({ route }) => ({
            title: route.params?.subBrand || "Brand Catalog"
          })}
        />
        <Stack.Screen
          name="Checkout"
          component={CheckoutScreen}
          options={{ title: "Checkout" }}
        />
        <Stack.Screen
          name="Login"
          component={LoginScreen}
          options={{ title: "Sign In" }}
        />
        <Stack.Screen
          name="Admin"
          component={AdminScreen}
          options={{ title: "Store Admin Console" }}
        />
      </Stack.Navigator>
    </NavigationContainer>
  );
};
