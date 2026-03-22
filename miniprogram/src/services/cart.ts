import type { CartAddPayload, CartState, CartUpdatePayload } from "../types/cart";
import { request, resolveAssetUrl } from "../utils/request";
import { formatAmount, formatPrice } from "../utils/product";
import { fetchProductDetail } from "./catalog";

function normalizeCartState(state: CartState): CartState {
  const items = state.items.map((item) => ({
    ...item,
    product: {
      ...item.product,
      coverImage: resolveAssetUrl(item.product.coverImage),
      images: item.product.images?.map(resolveAssetUrl) || [],
    },
    subtotalAmountText:
      item.product.priceMode === "quote" || item.product.displayPrice <= 0
        ? "待确认"
        : formatPrice(item.subtotalAmount),
  }));
  return {
    ...state,
    items,
    selectedAmountText: formatAmount(state.selectedAmount),
    allSelected: items.length > 0 && items.every((item) => item.selected),
  };
}

export async function fetchCart() {
  const state = await request<CartState>({
    url: "/api/app/cart",
    method: "GET",
  });
  return normalizeCartState(state);
}

export async function addToCart(payload: CartAddPayload) {
  const state = await request<CartState>({
    url: "/api/app/cart/items",
    method: "POST",
    data: payload,
  });
  return normalizeCartState(state);
}

export async function updateCartItem(productId: number, payload: CartUpdatePayload) {
  const state = await request<CartState>({
    url: `/api/app/cart/items/${productId}`,
    method: "PUT",
    data: payload,
  });
  return normalizeCartState(state);
}

export async function deleteCartItem(productId: number) {
  const state = await request<CartState>({
    url: `/api/app/cart/items/${productId}`,
    method: "DELETE",
  });
  return normalizeCartState(state);
}

export async function selectAllCartItems(selected: boolean) {
  const state = await request<CartState>({
    url: "/api/app/cart/select-all",
    method: "PUT",
    data: { selected },
  });
  return normalizeCartState(state);
}

export async function buildBuyNowCartState(productId: number, quantity: number) {
  const product = await fetchProductDetail(productId);
  return normalizeCartState({
    items: [
      {
        productId: product.id,
        quantity,
        selected: true,
        subtotalAmount:
          product.priceMode === "quote" || product.displayPrice <= 0 ? 0 : product.displayPrice * quantity,
        product,
      },
    ],
    totalQuantity: quantity,
    selectedQuantity: quantity,
    selectedItemCount: 1,
    selectedAmount:
      product.priceMode === "quote" || product.displayPrice <= 0 ? 0 : product.displayPrice * quantity,
    selectedQuoteItemCount: product.priceMode === "quote" || product.displayPrice <= 0 ? 1 : 0,
  });
}
