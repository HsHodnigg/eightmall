import { request } from "@/services/request";
import type { CategoryItem } from "@/services/category";

export type ProductStatus = "draft" | "published" | "unpublished";
export type PriceMode = "fixed" | "quote";
export type CustomMode = "none" | "optional" | "required";
export type ProductType = "standard" | "custom";
export type PriceDisplayMode = "fixed" | "starting_from" | "quote";

export interface ProductItem {
  id: number;
  categoryId: number;
  category: CategoryItem | null;
  name: string;
  subtitle?: string | null;
  coverImage: string;
  images: string[];
  summary?: string | null;
  description?: string | null;
  detailHtml?: string | null;
  baseSpecs: string[];
  displayPrice: number;
  originalPrice?: number | null;
  priceMode: PriceMode;
  status: ProductStatus;
  sort: number;
  supportsCustom: boolean;
  customMode: CustomMode;
  needManualConfirm: boolean;
  productType: ProductType;
  priceDisplayMode: PriceDisplayMode;
  measureRequired: boolean;
  installRequired: boolean;
  consultationEnabled: boolean;
  customFormConfig: string | null;
  allowedActions: string[];
  createdAt: string;
  updatedAt: string;
}

export interface ProductListParams {
  keyword?: string;
  categoryId?: number;
  status?: ProductStatus;
  productType?: ProductType;
  page?: number;
  pageSize?: number;
}

export interface ProductListResult {
  list: ProductItem[];
  total: number;
  page: number;
  pageSize: number;
}

export interface ProductPayload {
  categoryId: number;
  name: string;
  subtitle?: string;
  coverImage: string;
  images: string[];
  summary?: string;
  description?: string;
  detailHtml?: string;
  baseSpecs: string[];
  displayPrice: number;
  originalPrice?: number;
  priceMode: PriceMode;
  status: ProductStatus;
  sort: number;
  supportsCustom: boolean;
  customMode: CustomMode;
  needManualConfirm: boolean;
  productType?: ProductType;
  priceDisplayMode?: PriceDisplayMode;
  measureRequired?: boolean;
  installRequired?: boolean;
  consultationEnabled?: boolean;
  customFormConfig?: string;
}

export interface FileUploadResult {
  fileName: string;
  url: string;
  size: number;
}

export function fetchAdminProducts(params: ProductListParams) {
  return request.get<any, ProductListResult>("/admin/products", { params });
}

export function fetchAdminProductDetail(id: number) {
  return request.get<any, ProductItem>(`/admin/products/${id}`);
}

export function createProduct(payload: ProductPayload) {
  return request.post<any, ProductItem>("/admin/products", payload);
}

export function updateProduct(id: number, payload: ProductPayload) {
  return request.patch<any, ProductItem>(`/admin/products/${id}`, payload);
}

export function publishProduct(id: number) {
  return request.post<any, ProductItem>(`/admin/products/${id}/publish`);
}

export function unpublishProduct(id: number) {
  return request.post<any, ProductItem>(`/admin/products/${id}/unpublish`);
}

export function deleteProduct(id: number) {
  return request.delete<any, boolean>(`/admin/products/${id}`);
}

export function uploadProductImage(file: File) {
  const formData = new FormData();
  formData.append("file", file);
  return request.post<any, FileUploadResult>("/admin/upload/image", formData, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });
}
