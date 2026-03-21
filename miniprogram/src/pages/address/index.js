"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const address_1 = require("../../services/address");
const auth_1 = require("../../utils/auth");
const address_2 = require("../../utils/address");
Page({
    data: {
        loading: true,
        deletingId: 0,
        error: "",
        mode: "manage",
        addresses: [],
    },
    onLoad(options) {
        this.setData({
            mode: options.mode === "select" ? "select" : "manage",
        });
    },
    onShow() {
        if (!(0, auth_1.requireLogin)("/pages/address/index")) {
            return;
        }
        void this.loadAddresses();
    },
    async loadAddresses() {
        this.setData({
            loading: true,
            error: "",
        });
        try {
            const addresses = await (0, address_1.fetchAddresses)();
            this.setData({
                loading: false,
                addresses,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
                error: error instanceof Error ? error.message : "地址加载失败",
            });
        }
    },
    goCreate() {
        wx.navigateTo({
            url: "/pages/address-form/index",
        });
    },
    goEdit(event) {
        const { id } = event.currentTarget.dataset;
        wx.navigateTo({
            url: `/pages/address-form/index?id=${id}`,
        });
    },
    selectAddress(event) {
        const { id } = event.currentTarget.dataset;
        (0, address_2.setSelectedAddressId)(id);
        wx.navigateBack();
    },
    async handleDelete(event) {
        const { id } = event.currentTarget.dataset;
        if (this.data.deletingId) {
            return;
        }
        this.setData({ deletingId: id });
        try {
            await (0, address_1.deleteAddress)(id);
            this.setData({ deletingId: 0 });
            wx.showToast({
                title: "地址已删除",
                icon: "success",
            });
            void this.loadAddresses();
        }
        catch (error) {
            this.setData({ deletingId: 0 });
            wx.showToast({
                title: error instanceof Error ? error.message : "删除失败",
                icon: "none",
            });
        }
    },
});
