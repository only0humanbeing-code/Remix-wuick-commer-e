import {
  BootstrapResponse,
  CartItem,
  CartSummary,
  DeliverySlot,
  OrderRecord,
  OrderStatus,
  Product,
  SavedAddress,
  StoreConfig,
  UserProfile
} from "../types/models";
import { apiRequest } from "./client";

export const quickKartApi = {
  bootstrap: () => apiRequest<BootstrapResponse>("/catalog/bootstrap"),

  getCart: () =>
    apiRequest<{
      cartItems: CartItem[];
      summary: CartSummary;
      savedProductIds: string[];
      notifyProductIds: string[];
    }>("/cart"),

  setCartQuantity: (productId: string, variantId: string, quantity: number) =>
    apiRequest<{ cartItems: CartItem[]; summary: CartSummary }>("/cart/items", {
      method: "PUT",
      body: JSON.stringify({ productId, variantId, quantity })
    }),

  clearCart: () =>
    apiRequest<{ cartItems: CartItem[]; summary: CartSummary }>("/cart", {
      method: "DELETE"
    }),

  toggleSaved: (productId: string) =>
    apiRequest<{ isSaved: boolean; savedProductIds: string[] }>(
      `/cart/saved/${encodeURIComponent(productId)}/toggle`,
      { method: "POST" }
    ),

  toggleNotify: (productId: string) =>
    apiRequest<{ isSubscribed: boolean; notifyProductIds: string[] }>(
      `/cart/notify/${encodeURIComponent(productId)}/toggle`,
      { method: "POST" }
    ),

  login: (phone: string, otp: string) =>
    apiRequest<{ userProfile: UserProfile }>("/auth/login", {
      method: "POST",
      body: JSON.stringify({ phone, otp })
    }),

  logout: () =>
    apiRequest<{ userProfile: UserProfile }>("/auth/logout", {
      method: "POST"
    }),

  updateProfile: (payload: Partial<UserProfile>) =>
    apiRequest<UserProfile>("/auth/profile", {
      method: "PATCH",
      body: JSON.stringify(payload)
    }),

  topUpWallet: (amount: number) =>
    apiRequest<UserProfile>("/auth/wallet/topup", {
      method: "POST",
      body: JSON.stringify({ amount })
    }),

  saveAddress: (address: Partial<SavedAddress>) =>
    apiRequest<SavedAddress[]>("/addresses", {
      method: "POST",
      body: JSON.stringify(address)
    }),

  setDefaultAddress: (addressId: string) =>
    apiRequest<SavedAddress[]>(`/addresses/${encodeURIComponent(addressId)}/default`, {
      method: "PATCH"
    }),

  deleteAddress: (addressId: string) =>
    apiRequest<SavedAddress[]>(`/addresses/${encodeURIComponent(addressId)}`, {
      method: "DELETE"
    }),

  checkout: (payload: {
    addressId: string;
    slotId: string;
    paymentMethodLabel: string;
    useWallet?: boolean;
    buyNowItem?: CartItem | null;
  }) =>
    apiRequest<{
      order: OrderRecord;
      orders: OrderRecord[];
      cartItems: CartItem[];
      userProfile: UserProfile;
    }>("/orders/checkout", {
      method: "POST",
      body: JSON.stringify(payload)
    }),

  adminUpsertProduct: (product: Product) =>
    apiRequest<Product>(`/admin/products/${encodeURIComponent(product.id)}`, {
      method: "PUT",
      body: JSON.stringify(product)
    }),

  adminUpdateOrderStatus: (orderId: string, status: OrderStatus) =>
    apiRequest<OrderRecord>(`/admin/orders/${encodeURIComponent(orderId)}/status`, {
      method: "PATCH",
      body: JSON.stringify({ status })
    }),

  adminUpdateStoreConfig: (config: Partial<StoreConfig>) =>
    apiRequest<StoreConfig>("/admin/config", {
      method: "PUT",
      body: JSON.stringify(config)
    }),

  adminUpsertSlot: (slot: DeliverySlot) =>
    apiRequest<DeliverySlot[]>(`/admin/slots/${encodeURIComponent(slot.id)}`, {
      method: "PUT",
      body: JSON.stringify(slot)
    })
};
