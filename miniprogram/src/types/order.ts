import type { AddressItem } from "./address";

export interface OrderItemSnapshot {
  productId: number;
  name: string;
  subtitle: string | null;
  coverImage: string;
  categoryName: string;
  displayPrice: number;
  originalPrice: number | null;
  priceMode: string;
  supportsCustom?: boolean;
  customMode?: string | null;
  needManualConfirm?: boolean;
  customInfoSnapshot?: string | null;
  quantity: number;
  subtotalAmount: number;
  displayPriceText?: string;
  subtotalAmountText?: string;
}

export interface OrderAddressSnapshot extends Omit<AddressItem, "isDefault"> {
  addressId: number;
}

export interface OrderSettlement {
  source: "cart" | "buy_now";
  remark: string | null;
  items: OrderItemSnapshot[];
  itemCount: number;
  totalQuantity: number;
  totalAmount: number;
  freightAmount: number;
  payAmount: number;
  finalAmount: number;
  address: OrderAddressSnapshot | null;
  totalAmountText?: string;
  freightAmountText?: string;
  payAmountText?: string;
  finalAmountText?: string;
}

export interface OrderDetail extends OrderSettlement {
  id: number;
  orderNo: string;
  status: string;
  createdAt: string;
  paidAt: string | null;
  statusText?: string;
  sourceText?: string;
  createdAtText?: string;
  paidAtText?: string;
}

export interface OrderPreviewPayload {
  source: "cart" | "buy_now";
  addressId?: number;
  productId?: number;
  quantity?: number;
  remark?: string;
}

export interface OrderCreatePayload extends OrderPreviewPayload {
  addressId: number;
}

export interface OrderListParams {
  status?: string;
}
