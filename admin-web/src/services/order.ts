import { request } from "@/services/request";

export type OrderStatus = "pending_payment" | "paid" | "shipped" | "completed" | "cancelled";

export interface OrderItemSnapshot {
  productId: number;
  name: string;
  subtitle?: string | null;
  coverImage: string;
  categoryName: string;
  displayPrice: number;
  originalPrice?: number | null;
  priceMode: string;
  quantity: number;
  subtotalAmount: number;
}

export interface OrderAddressSnapshot {
  addressId: number;
  receiverName: string;
  phone: string;
  province: string;
  city: string;
  district: string;
  detailAddress: string;
  fullAddress: string;
}

export interface OrderItem {
  id: number;
  userId: number;
  orderNo: string;
  status: OrderStatus;
  source: "cart" | "buy_now";
  remark?: string | null;
  items: OrderItemSnapshot[];
  itemCount: number;
  totalQuantity: number;
  totalAmount: number;
  freightAmount: number;
  payAmount: number;
  finalAmount: number;
  address: OrderAddressSnapshot | null;
  createdAt: string;
  paidAt?: string | null;
}

export interface OrderListParams {
  status?: OrderStatus;
}

export function fetchAdminOrders(params: OrderListParams = {}) {
  return request.get<any, OrderItem[]>("/admin/orders", { params });
}

export function fetchAdminOrderDetail(id: number) {
  return request.get<any, OrderItem>(`/admin/orders/${id}`);
}

export function shipAdminOrder(id: number) {
  return request.post<any, OrderItem>(`/admin/orders/${id}/ship`);
}

export function completeAdminOrder(id: number) {
  return request.post<any, OrderItem>(`/admin/orders/${id}/complete`);
}
