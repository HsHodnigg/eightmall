import type { ProductItem } from "./catalog";

export interface CartItem {
  productId: number;
  quantity: number;
  selected: boolean;
  subtotalAmount: number;
  subtotalAmountText?: string;
  product: ProductItem;
}

export interface CartState {
  items: CartItem[];
  totalQuantity: number;
  selectedQuantity: number;
  selectedItemCount: number;
  selectedAmount: number;
  selectedAmountText?: string;
  selectedQuoteItemCount: number;
  allSelected?: boolean;
}

export interface CartAddPayload {
  productId: number;
  quantity: number;
}

export interface CartUpdatePayload {
  quantity?: number;
  selected?: boolean;
}
