"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const address_1 = require("../../services/address");
const order_1 = require("../../services/order");
const auth_1 = require("../../utils/auth");
const address_2 = require("../../utils/address");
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
    onLoad(options) {
        const quantity = options.quantity ? Number(options.quantity) : 1;
        const productId = options.productId ? Number(options.productId) : undefined;
        const source = options.source === "cart" ? "cart" : "buy_now";
        this.setData({
            source,
            productId,
            quantity,
        });
    },
    onShow() {
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        this.setData({
            user: (0, auth_1.getStoredUser)(),
        });
        void this.loadAddress();
    },
    buildOrderPayload() {
        const { source, productId, quantity, address } = this.data;
        return {
            source,
            productId,
            quantity,
            addressId: address === null || address === void 0 ? void 0 : address.id,
        };
    },
    async loadSummary() {
        this.setData({
            loading: true,
        });
        try {
            const settlement = await (0, order_1.previewOrder)(this.buildOrderPayload());
            this.setData({
                settlement,
                loading: false,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
            });
            wx.showToast({
                title: error instanceof Error ? error.message : "结算信息加载失败",
                icon: "none",
            });
        }
    },
    async loadAddress() {
        try {
            const selectedAddressId = (0, address_2.getSelectedAddressId)();
            if (selectedAddressId) {
                const addresses = await (0, address_1.fetchAddresses)();
                const selected = addresses.find((item) => item.id === selectedAddressId) || null;
                this.setData({
                    address: selected,
                });
                if (!selected) {
                    (0, address_2.clearSelectedAddressId)();
                }
                await this.loadSummary();
                return;
            }
            const address = await (0, address_1.fetchDefaultAddress)();
            this.setData({ address });
            await this.loadSummary();
        }
        catch (error) {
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
    async submitOrder() {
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
            const currentOrder = await (0, order_1.createOrder)({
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
        }
        catch (error) {
            this.setData({ submitting: false });
            wx.showToast({
                title: error instanceof Error ? error.message : "下单失败",
                icon: "none",
            });
        }
    },
    async payOrder() {
        if (!this.data.currentOrder || this.data.currentOrder.status !== "pending_payment" || this.data.paying) {
            return;
        }
        this.setData({ paying: true });
        try {
            const currentOrder = await (0, order_1.mockPayOrder)(this.data.currentOrder.id);
            this.setData({
                currentOrder,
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
});
