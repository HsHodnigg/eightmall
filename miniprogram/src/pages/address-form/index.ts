import {
  createAddress,
  fetchAddressDetail,
  updateAddress,
} from "../../services/address";
import type { AddressFormData } from "../../types/address";
import { requireLogin } from "../../utils/auth";
import {
  createEmptyAddressForm,
  toAddressFormData,
  validateAddressForm,
} from "../../utils/address";

interface AddressFormPageData {
  loading: boolean;
  saving: boolean;
  addressId: number;
  form: AddressFormData;
}

interface AddressFormPageInstance {
  data: AddressFormPageData;
  setData(data: Partial<AddressFormPageData>): void;
  loadDetail(addressId: number): Promise<void>;
  updateForm(field: keyof AddressFormData, value: string | boolean): void;
}

Page({
  data: {
    loading: false,
    saving: false,
    addressId: 0,
    form: createEmptyAddressForm(),
  },

  onLoad(this: AddressFormPageInstance, options: Record<string, string>) {
    if (!requireLogin("/pages/address-form/index")) {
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

  async loadDetail(this: AddressFormPageInstance, addressId: number) {
    this.setData({ loading: true });
    try {
      const address = await fetchAddressDetail(addressId);
      this.setData({
        loading: false,
        form: toAddressFormData(address),
      });
    } catch (error) {
      this.setData({ loading: false });
      wx.showToast({
        title: error instanceof Error ? error.message : "地址加载失败",
        icon: "none",
      });
    }
  },

  updateForm(this: AddressFormPageInstance, field: keyof AddressFormData, value: string | boolean) {
    this.setData({
      form: {
        ...this.data.form,
        [field]: value,
      },
    });
  },

  handleInput(
    this: AddressFormPageInstance,
    event: WechatMiniprogram.CustomEvent<{ value: string }, { field: keyof AddressFormData }>
  ) {
    const { field } = event.currentTarget.dataset;
    const value = event.detail.value;
    this.updateForm(field, value);
  },

  handleSwitch(this: AddressFormPageInstance, event: WechatMiniprogram.SwitchChange) {
    this.updateForm("isDefault", event.detail.value);
  },

  async handleSubmit(this: AddressFormPageInstance) {
    if (this.data.saving) {
      return;
    }
    const message = validateAddressForm(this.data.form);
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
        await updateAddress(this.data.addressId, this.data.form);
      } else {
        await createAddress(this.data.form);
      }
      this.setData({ saving: false });
      wx.showToast({
        title: "地址已保存",
        icon: "success",
      });
      wx.navigateBack();
    } catch (error) {
      this.setData({ saving: false });
      wx.showToast({
        title: error instanceof Error ? error.message : "地址保存失败",
        icon: "none",
      });
    }
  },
});
