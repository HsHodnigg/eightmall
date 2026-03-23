"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const auth_1 = require("../../services/auth");
const catalog_1 = require("../../services/catalog");
const auth_2 = require("../../utils/auth");
Page({
    data: {
        userReady: false,
        contentLoading: true,
        hasLogin: false,
        user: null,
        categories: [],
        recommendedProducts: [],
        productCount: 0,
        categoryError: "",
        productError: "",
    },
    async onShow() {
        const token = (0, auth_2.getStoredToken)();
        const user = (0, auth_2.getStoredUser)();
        if (!token || !user) {
            this.setData({
                userReady: true,
                hasLogin: false,
                user: null,
            });
        }
        else {
            this.setData({
                userReady: false,
                hasLogin: true,
                user,
            });
            try {
                const currentUser = await (0, auth_1.fetchCurrentUser)();
                this.setData({
                    userReady: true,
                    hasLogin: true,
                    user: currentUser,
                });
            }
            catch (error) {
                (0, auth_2.clearSession)();
                this.setData({
                    userReady: true,
                    hasLogin: false,
                    user: null,
                });
            }
        }
        await this.loadContent();
    },
    async loadContent() {
        this.setData({
            contentLoading: true,
            categoryError: "",
            productError: "",
        });
        try {
            const [categories, productPage] = await Promise.all([
                (0, catalog_1.fetchCategories)(),
                (0, catalog_1.fetchProducts)({ page: 1, pageSize: 4 }),
            ]);
            this.setData({
                contentLoading: false,
                categories,
                recommendedProducts: productPage.list,
                productCount: productPage.total,
            });
        }
        catch (error) {
            const message = error instanceof Error ? error.message : "加载失败，请稍后再试";
            this.setData({
                contentLoading: false,
                categoryError: message,
                productError: message,
            });
        }
    },
    goCategoryPage() {
        wx.navigateTo({
            url: "/pages/category/index",
        });
    },
    goProductListByCategory(event) {
        const { id, name } = event.currentTarget.dataset;
        wx.navigateTo({
            url: `/pages/product-list/index?categoryId=${id}&title=${encodeURIComponent(name)}`,
        });
    },
    goAllProducts() {
        wx.navigateTo({
            url: "/pages/product-list/index?title=全部商品",
        });
    },
    handleProductTap(event) {
        const { product } = event.detail;
        wx.navigateTo({
            url: `/pages/product-detail/index?id=${product.id}`,
        });
    },
    goLogin() {
        wx.navigateTo({
            url: "/pages/login/index",
        });
    },
    goCheckout() {
        wx.navigateTo({
            url: "/pages/checkout/index",
        });
    },
    goCart() {
        wx.navigateTo({
            url: "/pages/cart/index",
        });
    },
    goAddress() {
        wx.navigateTo({
            url: "/pages/address/index",
        });
    },
    goOrders() {
        wx.navigateTo({
            url: "/pages/order-list/index",
        });
    },
    goProfile() {
        wx.navigateTo({
            url: "/pages/profile/index",
        });
    },
    handleLogout() {
        (0, auth_2.clearSession)();
        this.setData({
            hasLogin: false,
            user: null,
        });
        wx.showToast({
            title: "已退出登录",
            icon: "success",
        });
    },
});
