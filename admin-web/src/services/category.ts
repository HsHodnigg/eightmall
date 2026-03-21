import { request } from "@/services/request";

export type CategoryStatus = "enabled" | "disabled";

export interface CategoryItem {
  id: number;
  name: string;
  code: string;
  sort: number;
  status: CategoryStatus;
  fixed: boolean;
}

export interface UpdateCategoryPayload {
  name: string;
  sort: number;
  status: CategoryStatus;
}

export function fetchAdminCategories() {
  return request.get<any, CategoryItem[]>("/admin/categories");
}

export function updateCategory(id: number, payload: UpdateCategoryPayload) {
  return request.patch<any, CategoryItem>(`/admin/categories/${id}`, payload);
}
