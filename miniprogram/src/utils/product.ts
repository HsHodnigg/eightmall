import type { ProductItem } from "../types/catalog";

export function formatPrice(price: number, priceMode?: string) {
  if (priceMode === "quote" || price <= 0) {
    return "价格面议";
  }
  return `¥${(price / 100).toFixed(2)}`;
}

export function formatAmount(price: number) {
  return `¥${(price / 100).toFixed(2)}`;
}

export function buildProductSubtitle(product: ProductItem) {
  return product.subtitle || product.summary || "精选收纳方案";
}
