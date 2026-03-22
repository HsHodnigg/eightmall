import type { PageResponse } from "./api";

export interface CategoryItem {
  id: number;
  name: string;
  code: string;
  sort: number;
  status: string;
  fixed: boolean;
}

export interface ProductCategory {
  id: number;
  name: string;
  code: string;
  sort: number;
  status: string;
  fixed: boolean;
}

export interface ProductItem {
  id: number;
  categoryId: number;
  category: ProductCategory | null;
  name: string;
  subtitle: string | null;
  coverImage: string;
  images: string[];
  summary: string | null;
  description: string | null;
  detailHtml: string | null;
  baseSpecs: string[];
  displayPrice: number;
  originalPrice: number | null;
  priceMode: string;
  status: string;
  sort: number;
  supportsCustom: boolean;
  customMode: string;
  needManualConfirm: boolean;
  productType: string;          // "standard" | "custom"
  priceDisplayMode: string;     // "fixed" | "starting_from" | "quote"
  measureRequired: boolean;
  installRequired: boolean;
  consultationEnabled: boolean;
  customFormConfig: string | null;
  allowedActions: string[];
  displayPriceText?: string;
  subtitleText?: string;
  descriptionText?: string;
  customSummary?: string;
}

export interface CartItem {
  productId: number;
  quantity: number;
  name: string;
  coverImage: string;
  priceText: string;
  categoryName: string;
}

export interface ProductListParams {
  page?: number;
  pageSize?: number;
  categoryId?: number;
  keyword?: string;
}

export type ProductPageResponse = PageResponse<ProductItem>;
