"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const address_1 = require("../../services/address");
const cart_1 = require("../../services/cart");
const auth_1 = require("../../utils/auth");
const address_2 = require("../../utils/address");
Page({
    data: {
        user: null,
        cart: null,
        address: null,
    },
    onLoad(options) {
        const quantity = options.quantity ? Number(options.quantity) : 1;
        const productId = options.productId ? Number(options.productId) : undefined;
        const source = options.source === "cart" ? "cart" : "buy_now";
        void this.loadSummary(source, productId, quantity);
    },
    onShow() {
        if (!(0, auth_1.requireLogin)("/pages/checkout/index")) {
            return;
        }
        this.setData({
            user: (0, auth_1.getStoredUser)(),
        });
        void this.loadAddress();
    },
    async loadSummary(source, productId, quantity) {
        try {
            const cart = source === "cart"
                ? await (0, cart_1.fetchCart)()
                : await (0, cart_1.buildBuyNowCartState)(productId || 0, quantity || 1);
            this.setData({ cart });
        }
        catch (error) {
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
                return;
            }
            const address = await (0, address_1.fetchDefaultAddress)();
            this.setData({ address });
        }
        catch (error) {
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
