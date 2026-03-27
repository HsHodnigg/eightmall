"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const auth_1 = require("../../utils/auth");
Page({
    data: {
        userReady: false,
        hasLogin: false,
        user: null,
    },
    onShow() {
        this.checkLoginStatus();
    },
    checkLoginStatus() {
        const token = (0, auth_1.getStoredToken)();
        const user = (0, auth_1.getStoredUser)();
        if (token && user) {
            this.setData({
                userReady: true,
                hasLogin: true,
                user,
            });
        }
        else {
            this.setData({
                userReady: true,
                hasLogin: false,
                user: null,
            });
        }
    },
    goLogin() {
        wx.navigateTo({
            url: "/pages/login/index",
        });
    },
    goMyDemands() {
        if (!(0, auth_1.isLoggedIn)()) {
            this.goLogin();
            return;
        }
        wx.navigateTo({
            url: "/pages/my-demands/index",
        });
    },
    goMyAppointments() {
        if (!(0, auth_1.isLoggedIn)()) {
            this.goLogin();
            return;
        }
        wx.navigateTo({
            url: "/pages/appointment-list/index",
        });
    },
    goOrders() {
        if (!(0, auth_1.isLoggedIn)()) {
            this.goLogin();
            return;
        }
        wx.navigateTo({
            url: "/pages/order-list/index",
        });
    },
    goAddress() {
        if (!(0, auth_1.isLoggedIn)()) {
            this.goLogin();
            return;
        }
        wx.navigateTo({
            url: "/pages/address/index",
        });
    },
    handleLogout() {
        wx.showModal({
            title: "提示",
            content: "确定要退出登录吗？",
            success: (res) => {
                if (res.confirm) {
                    (0, auth_1.clearSession)();
                    this.setData({
                        hasLogin: false,
                        user: null,
                    });
                    wx.showToast({
                        title: "已退出登录",
                        icon: "success",
                    });
                }
            },
        });
    },
});
