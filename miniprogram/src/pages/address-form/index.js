"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const address_1 = require("../../services/address");
const auth_1 = require("../../utils/auth");
const address_2 = require("../../utils/address");
Page({
    data: {
        loading: false,
        saving: false,
        addressId: 0,
        form: (0, address_2.createEmptyAddressForm)(),
    },
    onLoad(options) {
        if (!(0, auth_1.requireLogin)("/pages/address-form/index")) {
            return;
        }
        const addressId = options.id ? Number(options.id) : 0;
        if (addressId) {
            this.setData({ addressId });
            void this.loadDetail(addressId);
            wx.setNavigationBarTitle({
                title: "编辑地址",
            });
        }
    },
    async loadDetail(addressId) {
        this.setData({ loading: true });
        try {
            const address = await (0, address_1.fetchAddressDetail)(addressId);
            this.setData({
                loading: false,
                form: (0, address_2.toAddressFormData)(address),
            });
        }
        catch (error) {
            this.setData({ loading: false });
            wx.showToast({
                title: error instanceof Error ? error.message : "地址加载失败",
                icon: "none",
            });
        }
    },
    updateForm(field, value) {
        this.setData({
            form: {
                ...this.data.form,
                [field]: value,
            },
        });
    },
    handleInput(event) {
        const { field } = event.currentTarget.dataset;
        const value = event.detail.value;
        this.updateForm(field, value);
    },
    handleSwitch(event) {
        this.updateForm("isDefault", event.detail.value);
    },
    async handleSubmit() {
        if (this.data.saving) {
            return;
        }
        const message = (0, address_2.validateAddressForm)(this.data.form);
        if (message) {
            wx.showToast({
                title: message,
                icon: "none",
            });
            return;
        }
        this.setData({ saving: true });
        try {
            if (this.data.addressId) {
                await (0, address_1.updateAddress)(this.data.addressId, this.data.form);
            }
            else {
                await (0, address_1.createAddress)(this.data.form);
            }
            this.setData({ saving: false });
            wx.showToast({
                title: "地址已保存",
                icon: "success",
            });
            wx.navigateBack();
        }
        catch (error) {
            this.setData({ saving: false });
            wx.showToast({
                title: error instanceof Error ? error.message : "地址保存失败",
                icon: "none",
            });
        }
    },
});
