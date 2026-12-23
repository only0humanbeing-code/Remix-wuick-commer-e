import { SHOP_CATEGORY_TAXONOMY, SUB_BRAND_CATALOG } from "../data/seedCatalog.js";

function discountPercent(variant) {
  if (!variant || variant.mrp <= 0 || variant.mrp <= variant.sellingPrice) return 0;
  return Math.round(((variant.mrp - variant.sellingPrice) / variant.mrp) * 100);
}

function defaultVariant(product) {
  return product.variants.find((v) => v.stock > 0) || product.variants[0];
}

export function filterAndSortProducts(products, query = {}) {
  const q = String(query.q || "").trim().toLowerCase();
  const categoryId = query.categoryId || null;
  const brandId = query.brandId || null;
  const subBrand = query.subBrand || null;
  const shopCategory = query.shopCategory || null;
  const subCategory = query.subCategory || null;
  const minPrice = query.minPrice != null && query.minPrice !== "" ? Number(query.minPrice) : null;
  const maxPrice = query.maxPrice != null && query.maxPrice !== "" ? Number(query.maxPrice) : null;
  const minDiscount = Number(query.minDiscount || 0);
  const minRating = Number(query.minRating || 0);
  const inStockOnly = query.inStockOnly === true || query.inStockOnly === "true";
  const sort = String(query.sort || "RELEVANCE").toUpperCase();

  const filtered = products.filter((p) => {
    const def = defaultVariant(p);
    if (!def) return false;

    if (categoryId && p.categoryId !== categoryId) return false;
    if (brandId && p.brandId !== brandId) return false;
    if (subBrand && p.subBrand.toLowerCase() !== subBrand.toLowerCase()) return false;
    if (shopCategory && p.shopCategory !== shopCategory) return false;
    if (subCategory && p.subCategory !== subCategory) return false;

    if (q) {
      const hay = `${p.name} ${p.description} ${p.subBrand} ${p.shopCategory} ${p.subCategory} ${p.articleNo}`.toLowerCase();
      if (!hay.includes(q)) return false;
    }

    if (minPrice != null && def.sellingPrice < minPrice) return false;
    if (maxPrice != null && def.sellingPrice > maxPrice) return false;
    if (minDiscount > 0 && discountPercent(def) < minDiscount) return false;
    if (minRating > 0 && p.rating < minRating) return false;
    if (inStockOnly && !p.variants.some((v) => v.stock > 0)) return false;

    return true;
  });

  switch (sort) {
    case "PRICE_LOW_HIGH":
      return [...filtered].sort((a, b) => defaultVariant(a).sellingPrice - defaultVariant(b).sellingPrice);
    case "PRICE_HIGH_LOW":
      return [...filtered].sort((a, b) => defaultVariant(b).sellingPrice - defaultVariant(a).sellingPrice);
    case "SAVINGS_HIGH":
      return [...filtered].sort(
        (a, b) =>
          (defaultVariant(b).mrp - defaultVariant(b).sellingPrice) -
          (defaultVariant(a).mrp - defaultVariant(a).sellingPrice)
      );
    case "DISCOUNT_HIGH":
      return [...filtered].sort((a, b) => discountPercent(defaultVariant(b)) - discountPercent(defaultVariant(a)));
    default:
      return [...filtered].sort((a, b) => Number(b.isFeatured) - Number(a.isFeatured));
  }
}

export function getBootstrapPayload(state) {
  return {
    categories: [...state.categories].sort((a, b) => a.sortOrder - b.sortOrder),
    brands: state.brands,
    subBrandCatalog: SUB_BRAND_CATALOG,
    taxonomy: SHOP_CATEGORY_TAXONOMY,
    products: state.products,
    storeConfig: state.storeConfig,
    deliverySlots: state.deliverySlots,
    userProfile: state.userProfile,
    addresses: state.addresses,
    orders: [...state.orders].sort((a, b) => b.createdAtMillis - a.createdAtMillis),
    savedProductIds: state.savedProductIds,
    notifyProductIds: state.notifyProductIds
  };
}
