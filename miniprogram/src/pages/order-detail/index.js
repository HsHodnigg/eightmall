"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const order_1 = require("../../services/order");
const auth_1 = require("../../utils/auth");
Page({
    data: {
        loading: true,
        paying: false,
        error: "",
        order: null,
    },
    onLoad(options) {
        const orderId = options.id ? Number(options.id) : 0;
        if (!orderId) {
            this.setData({
                loading: false,
                error: "订单参数缺失",
            });
            return;
        }
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        void this.loadOrder(orderId);
    },
    onShow() {
        var _a;
        const orderId = (_a = this.data.order) === null || _a === void 0 ? void 0 : _a.id;
        if (!orderId) {
            return;
        }
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        void this.loadOrder(orderId);
    },
    async loadOrder(orderId) {
        this.setData({
            loading: true,
            error: "",
        });
        try {
            const order = await (0, order_1.fetchOrderDetail)(orderId);
            this.setData({
                loading: false,
                order,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
                error: error instanceof Error ? error.message : "订单详情加载失败",
            });
        }
    },
    async payOrder() {
        if (!this.data.order || this.data.order.status !== "pending_payment" || this.data.paying) {
            return;
        }
        this.setData({ paying: true });
        try {
            const order = await (0, order_1.mockPayOrder)(this.data.order.id);
            this.setData({
                order,
                paying: false,
            });
            wx.showToast({
                title: "支付成功",
                icon: "success",
            });
        }
        catch (error) {
            this.setData({ paying: false });
            wx.showToast({
                title: error instanceof Error ? error.message : "支付失败",
                icon: "none",
            });
        }
    },
    contactMerchant() {
        var _a;
        const order = this.data.order;
        if (!order) {
            return;
        }
        const firstProduct = ((_a = order.items[0]) === null || _a === void 0 ? void 0 : _a.name) || "当前订单";
        wx.showModal({
            title: "联系商家",
            content: `可先围绕“${firstProduct}”咨询发货、安装、售后和订单进度。`,
            showCancel: false,
        });
    },
});
