import type { AddressFormData, AddressItem } from "../types/address";

const SELECTED_ADDRESS_KEY = "eightmall.checkout.selectedAddressId";

export function createEmptyAddressForm(): AddressFormData {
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

export function toAddressFormData(address?: AddressItem | null): AddressFormData {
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

export function buildDemandContactPayload(address: AddressItem) {
  return {
    contactName: address.receiverName,
    contactPhone: address.phone,
    province: address.province,
    city: address.city,
    district: address.district,
    detailAddress: address.detailAddress,
  };
}

export function buildAddressSummary(address?: AddressItem | null) {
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

export function validateAddressForm(form: AddressFormData) {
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

export function setSelectedAddressId(addressId: number) {
  wx.setStorageSync(SELECTED_ADDRESS_KEY, addressId);
}

export function getSelectedAddressId() {
  const value = wx.getStorageSync(SELECTED_ADDRESS_KEY);
  return typeof value === "number" ? value : 0;
}

export function clearSelectedAddressId() {
  wx.removeStorageSync(SELECTED_ADDRESS_KEY);
}
