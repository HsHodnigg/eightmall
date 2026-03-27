"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.createEmptyAddressForm = createEmptyAddressForm;
exports.toAddressFormData = toAddressFormData;
exports.buildDemandContactPayload = buildDemandContactPayload;
exports.buildAddressSummary = buildAddressSummary;
exports.validateAddressForm = validateAddressForm;
exports.setSelectedAddressId = setSelectedAddressId;
exports.getSelectedAddressId = getSelectedAddressId;
exports.clearSelectedAddressId = clearSelectedAddressId;
const SELECTED_ADDRESS_KEY = "eightmall.checkout.selectedAddressId";
function createEmptyAddressForm() {
    return {
        receiverName: "",
        phone: "",
        province: "",
        city: "",
        district: "",
        detailAddress: "",
        isDefault: false,
    };
}
function toAddressFormData(address) {
    if (!address) {
        return createEmptyAddressForm();
    }
    return {
        receiverName: address.receiverName,
        phone: address.phone,
        province: address.province,
        city: address.city,
        district: address.district,
        detailAddress: address.detailAddress,
        isDefault: address.isDefault,
    };
}
function buildDemandContactPayload(address) {
    return {
        contactName: address.receiverName,
        contactPhone: address.phone,
        province: address.province,
        city: address.city,
        district: address.district,
        detailAddress: address.detailAddress,
    };
}
function buildAddressSummary(address) {
    if (!address) {
        return {
            contactLine: "",
            addressLine: "",
        };
    }
    return {
        contactLine: `${address.receiverName} ${address.phone}`,
        addressLine: address.fullAddress,
    };
}
function validateAddressForm(form) {
    if (!form.receiverName.trim()) {
        return "请填写收货人";
    }
    if (!/^1\d{10}$/.test(form.phone.trim())) {
        return "请输入正确的手机号";
    }
    if (!form.province.trim()) {
        return "请填写省份";
    }
    if (!form.city.trim()) {
        return "请填写城市";
    }
    if (!form.district.trim()) {
        return "请填写区县";
    }
    if (!form.detailAddress.trim()) {
        return "请填写详细地址";
    }
    return "";
}
function setSelectedAddressId(addressId) {
    wx.setStorageSync(SELECTED_ADDRESS_KEY, addressId);
}
function getSelectedAddressId() {
    const value = wx.getStorageSync(SELECTED_ADDRESS_KEY);
    return typeof value === "number" ? value : 0;
}
function clearSelectedAddressId() {
    wx.removeStorageSync(SELECTED_ADDRESS_KEY);
}
