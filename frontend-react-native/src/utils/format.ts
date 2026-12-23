import { Product, ProductVariant } from "../types/models";

export function inr(value: number): string {
  const rounded = Math.round(value);
  return `₹${rounded.toLocaleString("en-IN")}`;
}

export function inrExact(value: number): string {
  const isWhole = Math.abs(value - Math.round(value)) < 0.005;
  if (isWhole) return inr(value);
  return `₹${value.toFixed(2)}`;
}

export function discountPercent(variant: ProductVariant): number {
  if (variant.mrp <= 0 || variant.mrp <= variant.sellingPrice) return 0;
  return Math.round(((variant.mrp - variant.sellingPrice) / variant.mrp) * 100);
}

export function defaultVariant(product: Product): ProductVariant {
  return (
    product.variants.find((v) => v.stock > 0) ||
    product.variants[0] || {
      id: "default",
      label: "1 Unit",
      mrp: 0,
      sellingPrice: 0,
      marginPercent: 0,
      stock: 0
    }
  );
}

export function formatOrderDate(millis: number): string {
  try {
    return new Date(millis).toLocaleDateString("en-IN", {
      day: "numeric",
      month: "short",
      hour: "2-digit",
      minute: "2-digit"
    });
  } catch {
    return "Recent";
  }
}
