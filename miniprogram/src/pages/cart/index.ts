import {
  deleteCartItem,
  fetchCart,
  selectAllCartItems,
  updateCartItem,
} from "../../services/cart";
import type { CartItem, CartState } from "../../types/cart";
import { requireLogin } from "../../utils/auth";

interface CartPageData {
  loading: boolean;
  actionLoading: boolean;
  error: string;
  cart: CartState | null;
}

interface CartPageInstance {
  data: CartPageData;
  setData(data: Partial<CartPageData>): void;
  loadCart(): Promise<void>;
  applyCartAction(action: () => Promise<CartState>): Promise<void>;
}

function clampQuantity(quantity: number) {
  if (!Number.isFinite(quantity) || quantity < 1) {
    return 1;
  }
  return Math.min(quantity, 99);
}

Page({
  data: {
    loading: true,
    actionLoading: false,
    error: "",
    cart: null,
  },

  onShow(this: CartPageInstance) {
    if (!requireLogin("/pages/cart/index")) {
      return;
    }
    void this.loadCart();
  },

  async loadCart(this: CartPageInstance) {
    this.setData({
      loading: true,
      error: "",
    });
    try {
      const cart = await fetchCart();
      this.setData({
        loading: false,
        cart,
      });
    } catch (error) {
      this.setData({
        loading: false,
        error: error instanceof Error ? error.message : "购物车加载失败",
      });
    }
  },

  async applyCartAction(this: CartPageInstance, action: () => Promise<CartState>) {
    if (this.data.actionLoading) {
      return;
    }
    this.setData({ actionLoading: true });
    try {
      const cart = await action();
      this.setData({
        cart,
        actionLoading: false,
      });
    } catch (error) {
      this.setData({ actionLoading: false });
      wx.showToast({
        title: error instanceof Error ? error.message : "购物车操作失败",
        icon: "none",
      });
    }
  },

  handleToggleItem(this: CartPageInstance, event: WechatMiniprogram.BaseEvent<{ productId: number; selected: boolean }>) {
    const { productId, selected } = event.currentTarget.dataset;
    void this.applyCartAction(() =>
      updateCartItem(productId, { selected: !selected }));
  },

  handleSelectAll(this: CartPageInstance) {
    const nextSelected = !(this.data.cart?.allSelected || false);
    void this.applyCartAction(() => selectAllCartItems(nextSelected));
  },

  handleDecrease(this: CartPageInstance, event: WechatMiniprogram.BaseEvent<{ productId: number; quantity: number }>) {
    const { productId, quantity } = event.currentTarget.dataset;
    void this.applyCartAction(() =>
      updateCartItem(productId, { quantity: clampQuantity(quantity - 1) }));
  },

  handleIncrease(this: CartPageInstance, event: WechatMiniprogram.BaseEvent<{ productId: number; quantity: number }>) {
    const { productId, quantity } = event.currentTarget.dataset;
    void this.applyCartAction(() =>
      updateCartItem(productId, { quantity: clampQuantity(quantity + 1) }));
  },

  handleDelete(this: CartPageInstance, event: WechatMiniprogram.BaseEvent<{ productId: number }>) {
    const { productId } = event.currentTarget.dataset;
    void this.applyCartAction(() => deleteCartItem(productId));
  },

  goDetail(event: WechatMiniprogram.BaseEvent<{ productId: number }>) {
    const { productId } = event.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/product-detail/index?id=${productId}`,
    });
  },

  handleCheckout(this: CartPageInstance) {
    const cart = this.data.cart;
    if (!cart || !cart.selectedItemCount) {
      wx.showToast({
        title: "请先勾选结算商品",
        icon: "none",
      });
      return;
    }
    wx.navigateTo({
      url: "/pages/checkout/index?source=cart",
    });
  },
});
