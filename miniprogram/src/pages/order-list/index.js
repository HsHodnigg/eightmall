"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const order_1 = require("../../services/order");
const auth_1 = require("../../utils/auth");
const FILTERS = [
    { label: "全部", value: "" },
    { label: "待支付", value: "pending_payment" },
    { label: "已支付", value: "paid" },
    { label: "已发货", value: "shipped" },
    { label: "已完成", value: "completed" },
    { label: "已取消", value: "cancelled" },
];
Page({
    data: {
        loading: true,
        error: "",
        activeStatus: "",
        orders: [],
        filters: FILTERS,
    },
    onLoad(options) {
        if (options.status) {
            this.setData({
                activeStatus: options.status,
            });
        }
    },
    onShow() {
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        void this.loadOrders();
    },
    async loadOrders() {
        this.setData({
            loading: true,
            error: "",
        });
        try {
            const orders = await (0, order_1.fetchOrders)({
                status: this.data.activeStatus || undefined,
            });
            this.setData({
                loading: false,
                orders,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
                error: error instanceof Error ? error.message : "订单加载失败",
            });
        }
    },
    switchFilter(event) {
        const { status } = event.currentTarget.dataset;
        this.setData({
            activeStatus: status,
        });
        void this.loadOrders();
    },
    goDetail(event) {
        const { id } = event.currentTarget.dataset;
        wx.navigateTo({
            url: `/pages/order-detail/index?id=${id}`,
        });
    },
    payOrder(event) {
        const { id } = event.currentTarget.dataset;
        wx.navigateTo({
            url: `/pages/order-detail/index?id=${id}`,
        });
    },
});
