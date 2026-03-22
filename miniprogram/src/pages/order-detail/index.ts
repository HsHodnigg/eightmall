import { fetchOrderDetail, mockPayOrder } from "../../services/order";
import type { OrderDetail } from "../../types/order";
import { requireLogin } from "../../utils/auth";

interface OrderDetailPageData {
  loading: boolean;
  paying: boolean;
  error: string;
  order: OrderDetail | null;
}

interface OrderDetailPageInstance {
  data: OrderDetailPageData;
  setData(data: Partial<OrderDetailPageData>): void;
  loadOrder(orderId: number): Promise<void>;
}

Page({
  data: {
    loading: true,
    paying: false,
    error: "",
    order: null,
  },

  onLoad(this: OrderDetailPageInstance, options: Record<string, string>) {
    const orderId = options.id ? Number(options.id) : 0;
    if (!orderId) {
      this.setData({
        loading: false,
        error: "订单参数缺失",
      });
      return;
    }
    if (!requireLogin()) {
      return;
    }
    void this.loadOrder(orderId);
  },

  onShow(this: OrderDetailPageInstance) {
    const orderId = this.data.order?.id;
    if (!orderId) {
      return;
    }
    if (!requireLogin()) {
      return;
    }
    void this.loadOrder(orderId);
  },

  async loadOrder(this: OrderDetailPageInstance, orderId: number) {
    this.setData({
      loading: true,
      error: "",
    });
    try {
      const order = await fetchOrderDetail(orderId);
      this.setData({
        loading: false,
        order,
      });
    } catch (error) {
      this.setData({
        loading: false,
        error: error instanceof Error ? error.message : "订单详情加载失败",
      });
    }
  },

  async payOrder(this: OrderDetailPageInstance) {
    if (!this.data.order || this.data.order.status !== "pending_payment" || this.data.paying) {
      return;
    }
    this.setData({ paying: true });
    try {
      const order = await mockPayOrder(this.data.order.id);
      this.setData({
        order,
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

  contactMerchant(this: OrderDetailPageInstance) {
    const order = this.data.order;
    if (!order) {
      return;
    }
    const firstProduct = order.items[0]?.name || "当前订单";
    wx.showModal({
      title: "联系商家",
      content: `可先围绕“${firstProduct}”咨询发货、安装、售后和订单进度。`,
      showCancel: false,
    });
  },
});
