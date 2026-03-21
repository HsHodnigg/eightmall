import { deleteAddress, fetchAddresses } from "../../services/address";
import type { AddressItem } from "../../types/address";
import { requireLogin } from "../../utils/auth";
import { setSelectedAddressId } from "../../utils/address";

interface AddressPageData {
  loading: boolean;
  deletingId: number;
  error: string;
  mode: "manage" | "select";
  addresses: AddressItem[];
}

interface AddressPageInstance {
  data: AddressPageData;
  setData(data: Partial<AddressPageData>): void;
  loadAddresses(): Promise<void>;
}

Page({
  data: {
    loading: true,
    deletingId: 0,
    error: "",
    mode: "manage",
    addresses: [],
  },

  onLoad(this: AddressPageInstance, options: Record<string, string>) {
    this.setData({
      mode: options.mode === "select" ? "select" : "manage",
    });
  },

  onShow(this: AddressPageInstance) {
    if (!requireLogin("/pages/address/index")) {
      return;
    }
    void this.loadAddresses();
  },

  async loadAddresses(this: AddressPageInstance) {
    this.setData({
      loading: true,
      error: "",
    });
    try {
      const addresses = await fetchAddresses();
      this.setData({
        loading: false,
        addresses,
      });
    } catch (error) {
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

  goEdit(event: WechatMiniprogram.BaseEvent<{ id: number }>) {
    const { id } = event.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/address-form/index?id=${id}`,
    });
  },

  selectAddress(event: WechatMiniprogram.BaseEvent<{ id: number }>) {
    const { id } = event.currentTarget.dataset;
    setSelectedAddressId(id);
    wx.navigateBack();
  },

  async handleDelete(this: AddressPageInstance, event: WechatMiniprogram.BaseEvent<{ id: number }>) {
    const { id } = event.currentTarget.dataset;
    if (this.data.deletingId) {
      return;
    }
    this.setData({ deletingId: id });
    try {
      await deleteAddress(id);
      this.setData({ deletingId: 0 });
      wx.showToast({
        title: "地址已删除",
        icon: "success",
      });
      void this.loadAddresses();
    } catch (error) {
      this.setData({ deletingId: 0 });
      wx.showToast({
        title: error instanceof Error ? error.message : "删除失败",
        icon: "none",
      });
    }
  },
});
