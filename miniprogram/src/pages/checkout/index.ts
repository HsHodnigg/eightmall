import { fetchAddresses, fetchDefaultAddress } from "../../services/address";
import { buildBuyNowCartState, fetchCart } from "../../services/cart";
import type { AddressItem } from "../../types/address";
import type { AppUserProfile } from "../../types/auth";
import type { CartState } from "../../types/cart";
import { getStoredUser, requireLogin } from "../../utils/auth";
import { clearSelectedAddressId, getSelectedAddressId } from "../../utils/address";

interface CheckoutPageData {
  user: AppUserProfile | null;
  cart: CartState | null;
  address: AddressItem | null;
}

interface CheckoutPageInstance {
  data: CheckoutPageData;
  setData(data: Partial<CheckoutPageData>): void;
  loadSummary(source: "cart" | "buy_now", productId?: number, quantity?: number): Promise<void>;
  loadAddress(): Promise<void>;
}

Page({
  data: {
    user: null,
    cart: null,
    address: null,
  },

  onLoad(this: CheckoutPageInstance, options: Record<string, string>) {
    const quantity = options.quantity ? Number(options.quantity) : 1;
    const productId = options.productId ? Number(options.productId) : undefined;
    const source = options.source === "cart" ? "cart" : "buy_now";
    void this.loadSummary(source, productId, quantity);
  },

  onShow(this: CheckoutPageInstance) {
    if (!requireLogin("/pages/checkout/index")) {
      return;
    }
    this.setData({
      user: getStoredUser(),
    });
    void this.loadAddress();
  },

  async loadSummary(this: CheckoutPageInstance, source: "cart" | "buy_now", productId?: number, quantity?: number) {
    try {
      const cart = source === "cart"
        ? await fetchCart()
        : await buildBuyNowCartState(productId || 0, quantity || 1);
      this.setData({ cart });
    } catch (error) {
      wx.showToast({
        title: error instanceof Error ? error.message : "结算信息加载失败",
        icon: "none",
      });
    }
  },

  async loadAddress(this: CheckoutPageInstance) {
    try {
      const selectedAddressId = getSelectedAddressId();
      if (selectedAddressId) {
        const addresses = await fetchAddresses();
        const selected = addresses.find((item) => item.id === selectedAddressId) || null;
        this.setData({
          address: selected,
        });
        if (!selected) {
          clearSelectedAddressId();
        }
        return;
      }
      const address = await fetchDefaultAddress();
      this.setData({ address });
    } catch (error) {
      wx.showToast({
        title: error instanceof Error ? error.message : "地址加载失败",
        icon: "none",
      });
    }
  },

  chooseAddress() {
    wx.navigateTo({
      url: "/pages/address/index?mode=select",
    });
  },

  submitOrder() {
    if (!this.data.address) {
      wx.showToast({
        title: "请先选择收货地址",
        icon: "none",
      });
      return;
    }
    wx.showToast({
      title: "已通过登录校验，可继续接真实下单逻辑",
      icon: "none",
      duration: 2200,
    });
  },
});
