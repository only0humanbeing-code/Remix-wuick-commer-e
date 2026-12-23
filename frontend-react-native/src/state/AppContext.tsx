import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { quickKartApi } from "../api/quickKartApi";
import {
  Brand,
  CartItem,
  CartItemDetailed,
  CartSummary,
  Category,
  DeliverySlot,
  OrderRecord,
  OrderStatus,
  Product,
  ProductFilterState,
  SavedAddress,
  ShopCategoryGroup,
  StoreConfig,
  SubBrandInfo,
  UserProfile
} from "../types/models";
import { defaultVariant, discountPercent } from "../utils/format";

const DEFAULT_FILTER: ProductFilterState = {
  query: "",
  categoryId: null,
  brandId: null,
  subBrand: null,
  shopCategory: null,
  subCategory: null,
  minDiscountPercent: 0,
  inStockOnly: false,
  sortOption: "RELEVANCE"
};

const DEFAULT_CONFIG: StoreConfig = {
  baseDeliveryFee: 25,
  freeDeliveryThreshold: 199,
  etaMinutes: 10,
  promoBannerText: "Free delivery on orders Rs. 199+"
};

const DEFAULT_USER: UserProfile = {
  phone: "9876543210",
  name: "Ankit",
  email: "ankit@example.in",
  walletBalance: 450,
  notificationsEnabled: true,
  isLoggedIn: false
};

interface AppContextValue {
  isReady: boolean;
  error: string | null;
  categories: Category[];
  brands: Brand[];
  subBrandCatalog: Record<string, SubBrandInfo[]>;
  taxonomy: ShopCategoryGroup[];
  products: Product[];
  cartItems: CartItem[];
  cartSummary: CartSummary;
  addresses: SavedAddress[];
  activeAddress: SavedAddress | null;
  orders: OrderRecord[];
  deliverySlots: DeliverySlot[];
  storeConfig: StoreConfig;
  userProfile: UserProfile;
  savedProductIds: string[];
  notifyProductIds: string[];
  filterState: ProductFilterState;
  filteredProducts: Product[];
  toastMessage: string | null;
  clearToast: () => void;
  refreshBootstrap: () => Promise<void>;
  setFilterState: React.Dispatch<React.SetStateAction<ProductFilterState>>;
  clearFilters: () => void;
  getCartQty: (productId: string, variantId: string) => number;
  incrementCart: (product: Product, variantId?: string) => Promise<void>;
  decrementCart: (product: Product, variantId?: string) => Promise<void>;
  toggleSaved: (productId: string) => Promise<void>;
  toggleNotify: (productId: string) => Promise<void>;
  loginWithOtp: (phone: string, otp: string) => Promise<boolean>;
  logout: () => Promise<void>;
  topUpWallet: (amount: number) => Promise<void>;
  saveAddress: (address: Partial<SavedAddress>) => Promise<void>;
  setDefaultAddress: (addressId: string) => Promise<void>;
  placeOrder: (params: {
    addressId: string;
    slotId: string;
    paymentMethodLabel: string;
    useWallet?: boolean;
  }) => Promise<OrderRecord | null>;
  reorderOrder: (order: OrderRecord) => Promise<void>;
  adminUpsertProduct: (product: Product) => Promise<void>;
  adminUpdateOrderStatus: (orderId: string, status: OrderStatus) => Promise<void>;
  adminUpdateConfig: (config: Partial<StoreConfig>) => Promise<void>;
}

const AppContext = createContext<AppContextValue | undefined>(undefined);

function computeSummary(items: CartItem[], products: Product[], config: StoreConfig): CartSummary {
  const prodMap = new Map(products.map((p) => [p.id, p]));
  const detailed: CartItemDetailed[] = [];

  for (const ci of items) {
    const product = prodMap.get(ci.productId);
    if (!product) continue;
    const variant = product.variants.find((v) => v.id === ci.variantId);
    if (!variant) continue;
    detailed.push({
      ...ci,
      product,
      variant,
      lineMrpTotal: variant.mrp * ci.quantity,
      lineSellingTotal: variant.sellingPrice * ci.quantity,
      lineSavings: Math.max(0, variant.mrp - variant.sellingPrice) * ci.quantity
    });
  }

  const totalCount = detailed.reduce((s, i) => s + i.quantity, 0);
  const mrpTotal = detailed.reduce((s, i) => s + i.lineMrpTotal, 0);
  const itemTotal = detailed.reduce((s, i) => s + i.lineSellingTotal, 0);
  const itemSavings = detailed.reduce((s, i) => s + i.lineSavings, 0);
  const deliveryFee =
    detailed.length === 0 ? 0 : itemTotal >= config.freeDeliveryThreshold ? 0 : config.baseDeliveryFee;

  return {
    items: detailed,
    totalCount,
    mrpTotal,
    itemTotal,
    itemSavings,
    deliveryFee,
    freeDeliveryThreshold: config.freeDeliveryThreshold,
    amountForFreeDelivery: Math.max(0, config.freeDeliveryThreshold - itemTotal),
    grandTotal: itemTotal + deliveryFee
  };
}

export const AppProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [isReady, setIsReady] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [categories, setCategories] = useState<Category[]>([]);
  const [brands, setBrands] = useState<Brand[]>([]);
  const [subBrandCatalog, setSubBrandCatalog] = useState<Record<string, SubBrandInfo[]>>({});
  const [taxonomy, setTaxonomy] = useState<ShopCategoryGroup[]>([]);
  const [products, setProducts] = useState<Product[]>([]);
  const [cartItems, setCartItems] = useState<CartItem[]>([]);
  const [addresses, setAddresses] = useState<SavedAddress[]>([]);
  const [orders, setOrders] = useState<OrderRecord[]>([]);
  const [deliverySlots, setDeliverySlots] = useState<DeliverySlot[]>([]);
  const [storeConfig, setStoreConfig] = useState<StoreConfig>(DEFAULT_CONFIG);
  const [userProfile, setUserProfile] = useState<UserProfile>(DEFAULT_USER);
  const [savedProductIds, setSavedProductIds] = useState<string[]>([]);
  const [notifyProductIds, setNotifyProductIds] = useState<string[]>([]);
  const [filterState, setFilterState] = useState<ProductFilterState>(DEFAULT_FILTER);
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  const showToast = useCallback((msg: string) => {
    setToastMessage(msg);
  }, []);

  const clearToast = useCallback(() => setToastMessage(null), []);

  const refreshBootstrap = useCallback(async () => {
    try {
      setError(null);
      const [boot, cart] = await Promise.all([
        quickKartApi.bootstrap(),
        quickKartApi.getCart()
      ]);
      setCategories(boot.categories);
      setBrands(boot.brands);
      setSubBrandCatalog(boot.subBrandCatalog || {});
      setTaxonomy(boot.taxonomy);
      setProducts(boot.products);
      setStoreConfig(boot.storeConfig);
      setDeliverySlots(boot.deliverySlots);
      setUserProfile(boot.userProfile);
      setAddresses(boot.addresses);
      setOrders(boot.orders);
      setSavedProductIds(boot.savedProductIds);
      setNotifyProductIds(boot.notifyProductIds);
      setCartItems(cart.cartItems);
      setIsReady(true);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Failed to connect to Node.js backend.");
      setIsReady(true);
    }
  }, []);

  useEffect(() => {
    refreshBootstrap();
  }, [refreshBootstrap]);

  const cartSummary = useMemo(
    () => computeSummary(cartItems, products, storeConfig),
    [cartItems, products, storeConfig]
  );

  const activeAddress = useMemo(
    () => addresses.find((a) => a.isDefault) || addresses[0] || null,
    [addresses]
  );

  const filteredProducts = useMemo(() => {
    const q = filterState.query.trim().toLowerCase();
    const list = products.filter((p) => {
      const def = defaultVariant(p);
      if (filterState.categoryId && p.categoryId !== filterState.categoryId) return false;
      if (filterState.brandId && p.brandId !== filterState.brandId) return false;
      if (filterState.subBrand && p.subBrand.toLowerCase() !== filterState.subBrand.toLowerCase()) {
        return false;
      }
      if (filterState.shopCategory && p.shopCategory !== filterState.shopCategory) return false;
      if (filterState.subCategory && p.subCategory !== filterState.subCategory) return false;
      if (filterState.minDiscountPercent > 0 && discountPercent(def) < filterState.minDiscountPercent) {
        return false;
      }
      if (filterState.inStockOnly && !p.variants.some((v) => v.stock > 0)) return false;
      if (q) {
        const hay = `${p.name} ${p.description} ${p.subBrand} ${p.shopCategory} ${p.subCategory}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });

    switch (filterState.sortOption) {
      case "PRICE_LOW_HIGH":
        return [...list].sort((a, b) => defaultVariant(a).sellingPrice - defaultVariant(b).sellingPrice);
      case "PRICE_HIGH_LOW":
        return [...list].sort((a, b) => defaultVariant(b).sellingPrice - defaultVariant(a).sellingPrice);
      case "SAVINGS_HIGH":
        return [...list].sort(
          (a, b) =>
            defaultVariant(b).mrp -
            defaultVariant(b).sellingPrice -
            (defaultVariant(a).mrp - defaultVariant(a).sellingPrice)
        );
      case "DISCOUNT_HIGH":
        return [...list].sort((a, b) => discountPercent(defaultVariant(b)) - discountPercent(defaultVariant(a)));
      default:
        return [...list].sort((a, b) => Number(b.isFeatured) - Number(a.isFeatured));
    }
  }, [products, filterState]);

  const getCartQty = useCallback(
    (productId: string, variantId: string) =>
      cartItems.find((c) => c.productId === productId && c.variantId === variantId)?.quantity || 0,
    [cartItems]
  );

  const incrementCart = useCallback(
    async (product: Product, variantId?: string) => {
      const targetVar = variantId
        ? product.variants.find((v) => v.id === variantId) || defaultVariant(product)
        : defaultVariant(product);
      const current = getCartQty(product.id, targetVar.id);
      if (current >= targetVar.stock) {
        showToast("Maximum available stock reached");
        return;
      }
      const res = await quickKartApi.setCartQuantity(product.id, targetVar.id, current + 1);
      setCartItems(res.cartItems);
    },
    [getCartQty, showToast]
  );

  const decrementCart = useCallback(
    async (product: Product, variantId?: string) => {
      const targetVar = variantId
        ? product.variants.find((v) => v.id === variantId) || defaultVariant(product)
        : defaultVariant(product);
      const current = getCartQty(product.id, targetVar.id);
      const next = Math.max(0, current - 1);
      const res = await quickKartApi.setCartQuantity(product.id, targetVar.id, next);
      setCartItems(res.cartItems);
    },
    [getCartQty]
  );

  const toggleSaved = useCallback(
    async (productId: string) => {
      const res = await quickKartApi.toggleSaved(productId);
      setSavedProductIds(res.savedProductIds);
      showToast(res.isSaved ? "Saved for later" : "Removed from saved list");
    },
    [showToast]
  );

  const toggleNotify = useCallback(
    async (productId: string) => {
      const res = await quickKartApi.toggleNotify(productId);
      setNotifyProductIds(res.notifyProductIds);
      showToast(res.isSubscribed ? "We will notify you when back in stock" : "Notification cancelled");
    },
    [showToast]
  );

  const loginWithOtp = useCallback(
    async (phone: string, otp: string) => {
      try {
        const res = await quickKartApi.login(phone, otp);
        setUserProfile(res.userProfile);
        return true;
      } catch (e) {
        showToast(e instanceof Error ? e.message : "Login failed");
        return false;
      }
    },
    [showToast]
  );

  const logout = useCallback(async () => {
    const res = await quickKartApi.logout();
    setUserProfile(res.userProfile);
  }, []);

  const topUpWallet = useCallback(
    async (amount: number) => {
      const updated = await quickKartApi.topUpWallet(amount);
      setUserProfile(updated);
      showToast(`Added ₹${amount} to QuickKart Wallet`);
    },
    [showToast]
  );

  const saveAddress = useCallback(
    async (address: Partial<SavedAddress>) => {
      const updated = await quickKartApi.saveAddress(address);
      setAddresses(updated);
      showToast("Address saved");
    },
    [showToast]
  );

  const setDefaultAddress = useCallback(async (addressId: string) => {
    const updated = await quickKartApi.setDefaultAddress(addressId);
    setAddresses(updated);
  }, []);

  const placeOrder = useCallback(
    async (params: {
      addressId: string;
      slotId: string;
      paymentMethodLabel: string;
      useWallet?: boolean;
    }) => {
      try {
        const res = await quickKartApi.checkout(params);
        setOrders(res.orders);
        setCartItems(res.cartItems);
        setUserProfile(res.userProfile);
        await refreshBootstrap();
        showToast(`Order ${res.order.id} placed!`);
        return res.order;
      } catch (e) {
        showToast(e instanceof Error ? e.message : "Checkout failed");
        return null;
      }
    },
    [refreshBootstrap, showToast]
  );

  const reorderOrder = useCallback(
    async (order: OrderRecord) => {
      for (const item of order.items) {
        const prod = products.find((p) => p.id === item.productId);
        if (!prod) continue;
        const currentQty = getCartQty(item.productId, item.variantId);
        await quickKartApi.setCartQuantity(item.productId, item.variantId, currentQty + item.quantity);
      }
      const cart = await quickKartApi.getCart();
      setCartItems(cart.cartItems);
      showToast("Items added back to cart");
    },
    [getCartQty, products, showToast]
  );

  const adminUpsertProduct = useCallback(
    async (product: Product) => {
      await quickKartApi.adminUpsertProduct(product);
      await refreshBootstrap();
      showToast(`Updated ${product.name}`);
    },
    [refreshBootstrap, showToast]
  );

  const adminUpdateOrderStatus = useCallback(
    async (orderId: string, status: OrderStatus) => {
      await quickKartApi.adminUpdateOrderStatus(orderId, status);
      await refreshBootstrap();
      showToast(`Order ${orderId} marked ${status}`);
    },
    [refreshBootstrap, showToast]
  );

  const adminUpdateConfig = useCallback(
    async (cfg: Partial<StoreConfig>) => {
      const updated = await quickKartApi.adminUpdateStoreConfig(cfg);
      setStoreConfig(updated);
      showToast("Store settings updated");
    },
    [showToast]
  );

  const clearFilters = useCallback(() => setFilterState(DEFAULT_FILTER), []);

  const value: AppContextValue = {
    isReady,
    error,
    categories,
    brands,
    subBrandCatalog,
    taxonomy,
    products,
    cartItems,
    cartSummary,
    addresses,
    activeAddress,
    orders,
    deliverySlots,
    storeConfig,
    userProfile,
    savedProductIds,
    notifyProductIds,
    filterState,
    filteredProducts,
    toastMessage,
    clearToast,
    refreshBootstrap,
    setFilterState,
    clearFilters,
    getCartQty,
    incrementCart,
    decrementCart,
    toggleSaved,
    toggleNotify,
    loginWithOtp,
    logout,
    topUpWallet,
    saveAddress,
    setDefaultAddress,
    placeOrder,
    reorderOrder,
    adminUpsertProduct,
    adminUpdateOrderStatus,
    adminUpdateConfig
  };

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
};

export function useApp(): AppContextValue {
  const ctx = useContext(AppContext);
  if (!ctx) throw new Error("useApp must be used inside AppProvider");
  return ctx;
}
