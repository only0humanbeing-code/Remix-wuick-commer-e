export interface Category {
  id: string;
  name: string;
  subtitle: string;
  iconKey: string;
  colorHex: string;
  sortOrder: number;
}

export interface Brand {
  id: string;
  name: string;
  tagline: string;
  badgeText: string;
  colorHex: string;
  logoUrl: string;
}

export interface SubBrandInfo {
  name: string;
  tagline: string;
  colorHex: string;
}

export interface ShopCategoryGroup {
  id: string;
  title: string;
  iconKey: string;
  subcategories: string[];
}

export interface ProductVariant {
  id: string;
  label: string;
  mrp: number;
  sellingPrice: number;
  marginPercent: number;
  stock: number;
}

export interface ProductReview {
  id: string;
  authorName: string;
  rating: number;
  comment: string;
  dateLabel: string;
  isVerified: boolean;
}

export interface Product {
  id: string;
  articleNo: string;
  name: string;
  description: string;
  categoryId: string;
  brandId: string;
  subBrand: string;
  shopCategory: string;
  subCategory: string;
  isVeg: boolean;
  imageKey: string;
  imageUrl: string;
  colorHex: string;
  rating: number;
  reviewCount: number;
  isFeatured: boolean;
  hsnCode: string;
  gstPercent: number;
  cessPercent: number;
  uom: string;
  variants: ProductVariant[];
  reviews: ProductReview[];
}

export interface CartItem {
  productId: string;
  variantId: string;
  quantity: number;
}

export interface CartItemDetailed extends CartItem {
  product: Product;
  variant: ProductVariant;
  lineMrpTotal: number;
  lineSellingTotal: number;
  lineSavings: number;
}

export interface CartSummary {
  items: CartItemDetailed[];
  totalCount: number;
  mrpTotal: number;
  itemTotal: number;
  itemSavings: number;
  deliveryFee: number;
  freeDeliveryThreshold: number;
  amountForFreeDelivery: number;
  grandTotal: number;
}

export interface SavedAddress {
  id: string;
  label: string;
  recipientName: string;
  phone: string;
  houseFlat: string;
  streetArea: string;
  landmark: string;
  city: string;
  pincode: string;
  isDefault: boolean;
}

export interface DeliverySlot {
  id: string;
  label: string;
  timeRange: string;
  fee: number;
  isExpress: boolean;
  isEnabled: boolean;
}

export type OrderStatus =
  | "PLACED"
  | "PACKING"
  | "OUT_FOR_DELIVERY"
  | "DELIVERED"
  | "CANCELLED";

export interface OrderLineItem {
  productId: string;
  productName: string;
  variantId: string;
  variantLabel: string;
  mrp: number;
  unitPrice: number;
  quantity: number;
  imageKey: string;
  colorHex: string;
}

export interface OrderRecord {
  id: string;
  createdAtMillis: number;
  status: OrderStatus;
  addressSnapshot: string;
  deliverySlotLabel: string;
  paymentMethodLabel: string;
  paymentRef: string;
  items: OrderLineItem[];
  itemTotal: number;
  deliveryFee: number;
  totalSavings: number;
  grandTotal: number;
  walletDeducted?: number;
}

export interface StoreConfig {
  baseDeliveryFee: number;
  freeDeliveryThreshold: number;
  etaMinutes: number;
  promoBannerText: string;
}

export interface UserProfile {
  phone: string;
  name: string;
  email: string;
  walletBalance: number;
  notificationsEnabled: boolean;
  isLoggedIn: boolean;
}

export type SortOption =
  | "RELEVANCE"
  | "PRICE_LOW_HIGH"
  | "PRICE_HIGH_LOW"
  | "SAVINGS_HIGH"
  | "DISCOUNT_HIGH";

export interface ProductFilterState {
  query: string;
  categoryId: string | null;
  brandId: string | null;
  subBrand: string | null;
  shopCategory: string | null;
  subCategory: string | null;
  minDiscountPercent: number;
  inStockOnly: boolean;
  sortOption: SortOption;
}

export interface BootstrapResponse {
  categories: Category[];
  brands: Brand[];
  subBrandCatalog: Record<string, SubBrandInfo[]>;
  taxonomy: ShopCategoryGroup[];
  products: Product[];
  storeConfig: StoreConfig;
  deliverySlots: DeliverySlot[];
  userProfile: UserProfile;
  addresses: SavedAddress[];
  orders: OrderRecord[];
  savedProductIds: string[];
  notifyProductIds: string[];
}
