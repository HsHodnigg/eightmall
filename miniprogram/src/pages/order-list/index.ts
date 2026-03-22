import { fetchOrders } from "../../services/order";
import type { OrderDetail } from "../../types/order";
import { requireLogin } from "../../utils/auth";

const FILTERS = [
  { label: "全部", value: "" },
  { label: "待支付", value: "pending_payment" },
  { label: "已支付", value: "paid" },
  { label: "已发货", value: "shipped" },
  { label: "已完成", value: "completed" },
  { label: "已取消", value: "cancelled" },
];

interface OrderListPageData {
  loading: boolean;
  error: string;
  activeStatus: string;
  orders: OrderDetail[];
  filters: typeof FILTERS;
}

interface OrderListPageInstance {
  data: OrderListPageData;
  setData(data: Partial<OrderListPageData>): void;
  loadOrders(): Promise<void>;
}

Page({
  data: {
    loading: true,
    error: "",
    activeStatus: "",
    orders: [],
    filters: FILTERS,
  },

  onLoad(this: OrderListPageInstance, options: Record<string, string>) {
    if (options.status) {
      this.setData({
        activeStatus: options.status,
      });
    }
  },

  onShow(this: OrderListPageInstance) {
    if (!requireLogin()) {
      return;
    }
    void this.loadOrders();
  },

  async loadOrders(this: OrderListPageInstance) {
    this.setData({
      loading: true,
      error: "",
    });
    try {
      const orders = await fetchOrders({
        status: this.data.activeStatus || undefined,
      });
      this.setData({
        loading: false,
        orders,
      });
    } catch (error) {
      this.setData({
        loading: false,
        error: error instanceof Error ? error.message : "订单加载失败",
      });
    }
  },

  switchFilter(this: OrderListPageInstance, event: WechatMiniprogram.BaseEvent<{ status: string }>) {
    const { status } = event.currentTarget.dataset;
    this.setData({
      activeStatus: status,
    });
    void this.loadOrders();
  },

  goDetail(event: WechatMiniprogram.BaseEvent<{ id: number }>) {
    const { id } = event.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/order-detail/index?id=${id}`,
    });
  },

  payOrder(event: WechatMiniprogram.BaseEvent<{ id: number }>) {
    const { id } = event.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/order-detail/index?id=${id}`,
    });
  },
});
