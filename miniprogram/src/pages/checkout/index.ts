import { fetchAddresses, fetchDefaultAddress } from "../../services/address";
import { createOrder, mockPayOrder, previewOrder } from "../../services/order";
import type { AddressItem } from "../../types/address";
import type { AppUserProfile } from "../../types/auth";
import type { OrderDetail, OrderSettlement } from "../../types/order";
import { getStoredUser, requireLogin } from "../../utils/auth";
import { clearSelectedAddressId, getSelectedAddressId } from "../../utils/address";

interface CheckoutPageData {
  user: AppUserProfile | null;
  address: AddressItem | null;
  settlement: OrderSettlement | null;
  currentOrder: OrderDetail | null;
  loading: boolean;
  submitting: boolean;
  paying: boolean;
  source: "cart" | "buy_now";
  productId?: number;
  quantity: number;
}

interface CheckoutPageInstance {
  data: CheckoutPageData;
  setData(data: Partial<CheckoutPageData>): void;
  loadSummary(): Promise<void>;
  loadAddress(): Promise<void>;
  buildOrderPayload(): { source: "cart" | "buy_now"; productId?: number; quantity?: number; addressId?: number };
  submitOrder(): Promise<void>;
  payOrder(): Promise<void>;
}

Page({
  data: {
    user: null,
    address: null,
    settlement: null,
    currentOrder: null,
    loading: true,
    submitting: false,
    paying: false,
    source: "buy_now",
    productId: undefined,
    quantity: 1,
  },

  onLoad(this: CheckoutPageInstance, options: Record<string, string>) {
    const quantity = options.quantity ? Number(options.quantity) : 1;
    const productId = options.productId ? Number(options.productId) : undefined;
    const source = options.source === "cart" ? "cart" : "buy_now";
    this.setData({
      source,
      productId,
      quantity,
    });
  },

  onShow(this: CheckoutPageInstance) {
    if (!requireLogin()) {
      return;
    }
    this.setData({
      user: getStoredUser(),
    });
    void this.loadAddress();
  },

  buildOrderPayload(this: CheckoutPageInstance) {
    const { source, productId, quantity, address } = this.data;
    return {
      source,
      productId,
      quantity,
      addressId: address?.id,
    };
  },

  async loadSummary(this: CheckoutPageInstance) {
    this.setData({
      loading: true,
    });
    try {
      const settlement = await previewOrder(this.buildOrderPayload());
      this.setData({
        settlement,
        loading: false,
      });
    } catch (error) {
      this.setData({
        loading: false,
      });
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
        await this.loadSummary();
        return;
      }
      const address = await fetchDefaultAddress();
      this.setData({ address });
      await this.loadSummary();
    } catch (error) {
      this.setData({
        loading: false,
      });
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

  async submitOrder(this: CheckoutPageInstance) {
    if (!this.data.address) {
      wx.showToast({
        title: "请先选择收货地址",
        icon: "none",
      });
      return;
    }
    if (this.data.submitting) {
      return;
    }
    this.setData({ submitting: true });
    try {
      const currentOrder = await createOrder({
        ...this.buildOrderPayload(),
        addressId: this.data.address.id,
      });
      this.setData({
        currentOrder,
        submitting: false,
      });
      wx.showToast({
        title: "订单已创建",
        icon: "success",
      });
    } catch (error) {
      this.setData({ submitting: false });
      wx.showToast({
        title: error instanceof Error ? error.message : "下单失败",
        icon: "none",
      });
    }
  },

  async payOrder(this: CheckoutPageInstance) {
    if (!this.data.currentOrder || this.data.currentOrder.status !== "pending_payment" || this.data.paying) {
      return;
    }
    this.setData({ paying: true });
    try {
      const currentOrder = await mockPayOrder(this.data.currentOrder.id);
      this.setData({
        currentOrder,
        paying: false,
      });
      wx.showToast({
        title: "支付成功",
        icon: "success",
      });
    } catch (error) {
      this.setData({ paying: false });
      wx.showToast({
        title: error instanceof Error ? error.message : "支付失败",
        icon: "none",
      });
    }
  },
});
