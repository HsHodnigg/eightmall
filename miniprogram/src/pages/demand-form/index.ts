import { fetchAddresses, fetchDefaultAddress } from "../../services/address";
import { createDemand, uploadImage } from "../../services/demand";
import type { AddressItem } from "../../types/address";
import type { CustomDemandCreateRequest, CustomDemandFileRequest } from "../../types/demand";
import { requireLogin } from "../../utils/auth";
import {
  buildAddressSummary,
  buildDemandContactPayload,
  clearSelectedAddressId,
  getSelectedAddressId,
} from "../../utils/address";

interface UploadedFile {
  localPath: string;
  remotePath: string;
}

interface DemandFormPageData {
  productId: number;
  productName: string;
  selectedAddress: AddressItem | null;
  addressContactLine: string;
  addressLine: string;
  // 需求偏好
  stylePreference: string;
  materialPreference: string;
  colorPreference: string;
  installRequired: boolean;
  // 量尺安排
  preferredMeasureDate: string;
  measureTimeSlot: string;
  measureTimeSlotIndex: number;
  today: string;
  // 尺寸与预算
  sizeText: string;
  budgetMin: string;
  budgetMax: string;
  remark: string;
  localImages: string[];
  uploadedFiles: UploadedFile[];
  submitting: boolean;
  // 选项数据
  timeSlotOptions: string[];
}

interface DemandFormPageInstance {
  data: DemandFormPageData;
  setData(data: Partial<DemandFormPageData>): void;
  loadSelectedAddress(): Promise<void>;
  validateForm(): boolean;
  submitDemand(): Promise<void>;
}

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

  onLoad(this: DemandFormPageInstance, options: Record<string, string>) {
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

  onShow(this: DemandFormPageInstance) {
    if (!requireLogin()) {
      return;
    }
    void this.loadSelectedAddress();
  },

  async loadSelectedAddress(this: DemandFormPageInstance) {
    try {
      const selectedAddressId = getSelectedAddressId();
      let selectedAddress: AddressItem | null = null;

      if (selectedAddressId) {
        const addresses = await fetchAddresses();
        selectedAddress = addresses.find((item) => item.id === selectedAddressId) || null;
        if (!selectedAddress) {
          clearSelectedAddressId();
        }
      }

      if (!selectedAddress) {
        selectedAddress = await fetchDefaultAddress();
      }

      const summary = buildAddressSummary(selectedAddress);
      this.setData({
        selectedAddress,
        addressContactLine: summary.contactLine,
        addressLine: summary.addressLine,
      });
    } catch (error) {
      wx.showToast({
        title: error instanceof Error ? error.message : "地址加载失败",
        icon: "none",
      });
    }
  },

  handleInputChange(this: DemandFormPageInstance, event: WechatMiniprogram.Input) {
    const { field } = event.currentTarget.dataset as { field: string };
    const value = event.detail.value;
    this.setData({
      [field]: value,
    } as Partial<DemandFormPageData>);
  },

  handleDateChange(this: DemandFormPageInstance, event: WechatMiniprogram.PickerChange) {
    const preferredMeasureDate = event.detail.value as string;
    this.setData({ preferredMeasureDate });
  },

  handleTimeSlotChange(this: DemandFormPageInstance, event: WechatMiniprogram.PickerChange) {
    const index = Number(event.detail.value);
    // 直接使用选项文字作为值（如 "09:00-10:00"），后端 VARCHAR(30) 可存储
    this.setData({
      measureTimeSlotIndex: index,
      measureTimeSlot: this.data.timeSlotOptions[index],
    });
  },

  handleSwitchChange(this: DemandFormPageInstance, event: WechatMiniprogram.SwitchChange) {
    this.setData({ installRequired: event.detail.value });
  },

  async chooseImage(this: DemandFormPageInstance) {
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
      const validFiles: string[] = [];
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
    } catch (error) {
      // 用户取消选择
    }
  },

  removeImage(this: DemandFormPageInstance, event: WechatMiniprogram.BaseEvent<{ index: number }>) {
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

  previewImage(this: DemandFormPageInstance, event: WechatMiniprogram.BaseEvent<{ url: string }>) {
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

  validateForm(this: DemandFormPageInstance) {
    if (!this.data.selectedAddress) {
      wx.showToast({
        title: "请先选择服务地址",
        icon: "none",
      });
      return false;
    }
    return true;
  },

  async submitDemand(this: DemandFormPageInstance) {
    if (!this.validateForm()) {
      return;
    }
    if (this.data.submitting) {
      return;
    }
    this.setData({ submitting: true });

    try {
      // 上传图片
      const files: CustomDemandFileRequest[] = [];
      for (const localPath of this.data.localImages) {
        const existing = this.data.uploadedFiles.find((f) => f.localPath === localPath);
        if (existing) {
          files.push({ fileUrl: existing.remotePath, fileType: "image" });
        } else {
          wx.showLoading({ title: "正在上传图片..." });
          const remotePath = await uploadImage(localPath);
          wx.hideLoading();
          files.push({ fileUrl: remotePath, fileType: "image" });
          this.setData({
            uploadedFiles: [...this.data.uploadedFiles, { localPath, remotePath }],
          });
        }
      }

      // 构建请求数据
      const requestData: CustomDemandCreateRequest = {
        ...buildDemandContactPayload(this.data.selectedAddress!),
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
      await createDemand(requestData);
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
    } catch (error) {
      wx.hideLoading();
      this.setData({ submitting: false });
      wx.showToast({
        title: error instanceof Error ? error.message : "提交失败",
        icon: "none",
      });
    }
  },
});
