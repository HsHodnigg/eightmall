"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const cart_1 = require("../../services/cart");
const auth_1 = require("../../utils/auth");
function clampQuantity(quantity) {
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
    onShow() {
        if (!(0, auth_1.requireLogin)("/pages/cart/index")) {
            return;
        }
        void this.loadCart();
    },
    async loadCart() {
        this.setData({
            loading: true,
            error: "",
        });
        try {
            const cart = await (0, cart_1.fetchCart)();
            this.setData({
                loading: false,
                cart,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
                error: error instanceof Error ? error.message : "购物车加载失败",
            });
        }
    },
    async applyCartAction(action) {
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
        }
        catch (error) {
            this.setData({ actionLoading: false });
            wx.showToast({
                title: error instanceof Error ? error.message : "购物车操作失败",
                icon: "none",
            });
        }
    },
    handleToggleItem(event) {
        const { productId, selected } = event.currentTarget.dataset;
        void this.applyCartAction(() => (0, cart_1.updateCartItem)(productId, { selected: !selected }));
    },
    handleSelectAll() {
        var _a;
        const nextSelected = !(((_a = this.data.cart) === null || _a === void 0 ? void 0 : _a.allSelected) || false);
        void this.applyCartAction(() => (0, cart_1.selectAllCartItems)(nextSelected));
    },
    handleDecrease(event) {
        const { productId, quantity } = event.currentTarget.dataset;
        void this.applyCartAction(() => (0, cart_1.updateCartItem)(productId, { quantity: clampQuantity(quantity - 1) }));
    },
    handleIncrease(event) {
        const { productId, quantity } = event.currentTarget.dataset;
        void this.applyCartAction(() => (0, cart_1.updateCartItem)(productId, { quantity: clampQuantity(quantity + 1) }));
    },
    handleDelete(event) {
        const { productId } = event.currentTarget.dataset;
        void this.applyCartAction(() => (0, cart_1.deleteCartItem)(productId));
    },
    goDetail(event) {
        const { productId } = event.currentTarget.dataset;
        wx.navigateTo({
            url: `/pages/product-detail/index?id=${productId}`,
        });
    },
    handleCheckout() {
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
