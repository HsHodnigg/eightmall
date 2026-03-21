import type { ProductPageResponse } from "../types/catalog";
import type { CategoryItem, ProductItem, ProductListParams } from "../types/catalog";
import { request, resolveAssetUrl } from "../utils/request";
import { buildProductSubtitle, formatPrice } from "../utils/product";

function normalizeProduct(product: ProductItem): ProductItem {
  const subtitleText = buildProductSubtitle(product);
  const descriptionText = product.description || product.summary || subtitleText;
  const customSummary = product.supportsCustom
    ? product.needManualConfirm
      ? "该商品支持定制，方案需与商家确认后报价。"
      : "该商品支持定制，可继续补充定制参数能力。"
    : "当前商品为标准款，后续可按业务扩展个性化能力。";
  return {
    ...product,
    coverImage: resolveAssetUrl(product.coverImage),
    images: product.images.map(resolveAssetUrl),
    displayPriceText: formatPrice(product.displayPrice, product.priceMode),
    subtitleText,
    descriptionText,
    customSummary,
  };
}

export function fetchCategories() {
  return request<CategoryItem[]>({
    url: "/api/app/categories",
    method: "GET",
    auth: false,
    skipAuthRedirect: true,
  });
}

export async function fetchProducts(params: ProductListParams = {}) {
  const result = await request<ProductPageResponse>({
    url: "/api/app/products",
    method: "GET",
    data: params,
    auth: false,
    skipAuthRedirect: true,
  });
  return {
    ...result,
    list: result.list.map(normalizeProduct),
  };
}

export async function fetchProductDetail(id: number) {
  const result = await request<ProductItem>({
    url: `/api/app/products/${id}`,
    method: "GET",
    auth: false,
    skipAuthRedirect: true,
  });
  return normalizeProduct(result);
}
