"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const address_1 = require("../../services/address");
const demand_1 = require("../../services/demand");
const auth_1 = require("../../utils/auth");
const address_2 = require("../../utils/address");
const MAX_IMAGE_COUNT = 2;
const MAX_IMAGE_SIZE = 5 * 1024 * 1024;
/**
 * 获取今日日期字符串。
 */
function getTodayDateString() {
    const today = new Date();
    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, "0");
    const day = String(today.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
}
Page({
    data: {
        productId: 0,
        productName: "",
        selectedAddress: null,
        addressContactLine: "",
        addressLine: "",
        // 需求偏好
        stylePreference: "",
        materialPreference: "",
        colorPreference: "",
        installRequired: true,
        // 量尺安排
        preferredMeasureDate: "",
        measureTimeSlot: "",
        measureTimeSlotIndex: -1,
        today: getTodayDateString(),
        // 尺寸与预算
        sizeText: "",
        budgetMin: "",
        budgetMax: "",
        remark: "",
        localImages: [],
        uploadedFiles: [],
        submitting: false,
        // 选项数据
        timeSlotOptions: [
            "09:00-10:00",
            "10:00-11:00",
            "11:00-12:00",
            "13:00-14:00",
            "14:00-15:00",
            "15:00-16:00",
            "16:00-17:00",
            "18:00-19:00",
            "19:00-20:00",
            "20:00-21:00",
        ],
    },
    onLoad(options) {
        const productId = options.productId ? Number(options.productId) : 0;
        const productName = options.productName ? decodeURIComponent(options.productName) : "";
        this.setData({
            productId,
            productName,
        });
        wx.setNavigationBarTitle({
            title: productName ? `${productName} - 定制需求` : "发起定制需求",
        });
    },
    onShow() {
        if (!(0, auth_1.requireLogin)()) {
            return;
        }
        void this.loadSelectedAddress();
    },
    async loadSelectedAddress() {
        try {
            const selectedAddressId = (0, address_2.getSelectedAddressId)();
            let selectedAddress = null;
            if (selectedAddressId) {
                const addresses = await (0, address_1.fetchAddresses)();
                selectedAddress = addresses.find((item) => item.id === selectedAddressId) || null;
                if (!selectedAddress) {
                    (0, address_2.clearSelectedAddressId)();
                }
            }
            if (!selectedAddress) {
                selectedAddress = await (0, address_1.fetchDefaultAddress)();
            }
            const summary = (0, address_2.buildAddressSummary)(selectedAddress);
            this.setData({
                selectedAddress,
                addressContactLine: summary.contactLine,
                addressLine: summary.addressLine,
            });
        }
        catch (error) {
            wx.showToast({
                title: error instanceof Error ? error.message : "地址加载失败",
                icon: "none",
            });
        }
    },
    handleInputChange(event) {
        const { field } = event.currentTarget.dataset;
        const value = event.detail.value;
        this.setData({
            [field]: value,
        });
    },
    handleDateChange(event) {
        const preferredMeasureDate = event.detail.value;
        this.setData({ preferredMeasureDate });
    },
    handleTimeSlotChange(event) {
        const index = Number(event.detail.value);
        // 直接使用选项文字作为值（如 "09:00-10:00"），后端 VARCHAR(30) 可存储
        this.setData({
            measureTimeSlotIndex: index,
            measureTimeSlot: this.data.timeSlotOptions[index],
        });
    },
    handleSwitchChange(event) {
        this.setData({ installRequired: event.detail.value });
    },
    async chooseImage() {
        const currentCount = this.data.localImages.length;
        if (currentCount >= MAX_IMAGE_COUNT) {
            wx.showToast({
                title: `最多上传${MAX_IMAGE_COUNT}张图片`,
                icon: "none",
            });
            return;
        }
        try {
            const res = await wx.chooseMedia({
                count: MAX_IMAGE_COUNT - currentCount,
                mediaType: ["image"],
                sourceType: ["album", "camera"],
                sizeType: ["compressed"],
            });
            const validFiles = [];
            for (const file of res.tempFiles) {
                if (file.size > MAX_IMAGE_SIZE) {
                    wx.showToast({
                        title: "图片大小不能超过5MB",
                        icon: "none",
                    });
                    continue;
                }
                validFiles.push(file.tempFilePath);
            }
            if (validFiles.length > 0) {
                this.setData({
                    localImages: [...this.data.localImages, ...validFiles],
                });
            }
        }
        catch (error) {
            // 用户取消选择
        }
    },
    removeImage(event) {
        const { index } = event.currentTarget.dataset;
        const localImages = [...this.data.localImages];
        const uploadedFiles = [...this.data.uploadedFiles];
        localImages.splice(index, 1);
        // 同步移除已上传文件
        const removed = uploadedFiles.filter((_, i) => i !== index);
        this.setData({
            localImages,
            uploadedFiles: removed,
        });
    },
    previewImage(event) {
        const { url } = event.currentTarget.dataset;
        wx.previewImage({
            current: url,
            urls: this.data.localImages,
        });
    },
    chooseAddress() {
        wx.navigateTo({
            url: "/pages/address/index?mode=select",
        });
    },
    validateForm() {
        if (!this.data.selectedAddress) {
            wx.showToast({
                title: "请先选择服务地址",
                icon: "none",
            });
            return false;
        }
        return true;
    },
    async submitDemand() {
        if (!this.validateForm()) {
            return;
        }
        if (this.data.submitting) {
            return;
        }
        this.setData({ submitting: true });
        try {
            // 上传图片
            const files = [];
            for (const localPath of this.data.localImages) {
                const existing = this.data.uploadedFiles.find((f) => f.localPath === localPath);
                if (existing) {
                    files.push({ fileUrl: existing.remotePath, fileType: "image" });
                }
                else {
                    wx.showLoading({ title: "正在上传图片..." });
                    const remotePath = await (0, demand_1.uploadImage)(localPath);
                    wx.hideLoading();
                    files.push({ fileUrl: remotePath, fileType: "image" });
                    this.setData({
                        uploadedFiles: [...this.data.uploadedFiles, { localPath, remotePath }],
                    });
                }
            }
            // 构建请求数据
            const requestData = {
                ...(0, address_2.buildDemandContactPayload)(this.data.selectedAddress),
            };
            if (this.data.productId) {
                requestData.productId = this.data.productId;
            }
            // 需求偏好
            if (this.data.stylePreference.trim()) {
                requestData.stylePreference = this.data.stylePreference.trim();
            }
            if (this.data.materialPreference.trim()) {
                requestData.materialPreference = this.data.materialPreference.trim();
            }
            if (this.data.colorPreference.trim()) {
                requestData.colorPreference = this.data.colorPreference.trim();
            }
            requestData.installRequired = this.data.installRequired;
            // 量尺安排
            if (this.data.preferredMeasureDate) {
                requestData.preferredMeasureDate = this.data.preferredMeasureDate;
            }
            if (this.data.measureTimeSlot) {
                requestData.measureTimeSlot = this.data.measureTimeSlot;
            }
            // 尺寸与预算
            if (this.data.sizeText.trim()) {
                requestData.sizeText = this.data.sizeText.trim();
            }
            if (this.data.budgetMin.trim()) {
                const min = Math.round(parseFloat(this.data.budgetMin.trim()) * 100);
                if (min > 0) {
                    requestData.budgetMin = min;
                }
            }
            if (this.data.budgetMax.trim()) {
                const max = Math.round(parseFloat(this.data.budgetMax.trim()) * 100);
                if (max > 0) {
                    requestData.budgetMax = max;
                }
            }
            if (this.data.remark.trim()) {
                requestData.remark = this.data.remark.trim();
            }
            if (files.length > 0) {
                requestData.files = files;
            }
            wx.showLoading({ title: "正在提交..." });
            await (0, demand_1.createDemand)(requestData);
            wx.hideLoading();
            wx.showModal({
                title: "提交成功",
                content: "您的定制需求已提交，商家会尽快联系您。",
                showCancel: false,
                success: () => {
                    wx.redirectTo({
                        url: "/pages/my-demands/index",
                    });
                },
            });
        }
        catch (error) {
            wx.hideLoading();
            this.setData({ submitting: false });
            wx.showToast({
                title: error instanceof Error ? error.message : "提交失败",
                icon: "none",
            });
        }
    },
});
