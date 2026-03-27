import { clearSession, getStoredToken, getStoredUser, isLoggedIn } from "../../utils/auth";
import type { AppUserProfile } from "../../types/auth";

interface ProfilePageData {
  userReady: boolean;
  hasLogin: boolean;
  user: AppUserProfile | null;
}

interface ProfilePageInstance {
  data: ProfilePageData;
  setData(data: Partial<ProfilePageData>): void;
  checkLoginStatus(): void;
}

Page({
  data: {
    userReady: false,
    hasLogin: false,
    user: null,
  },

  onShow(this: ProfilePageInstance) {
    this.checkLoginStatus();
  },

  checkLoginStatus(this: ProfilePageInstance) {
    const token = getStoredToken();
    const user = getStoredUser();

    if (token && user) {
      this.setData({
        userReady: true,
        hasLogin: true,
        user,
      });
    } else {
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
    if (!isLoggedIn()) {
      this.goLogin();
      return;
    }
    wx.navigateTo({
      url: "/pages/my-demands/index",
    });
  },

  goMyAppointments() {
    if (!isLoggedIn()) {
      this.goLogin();
      return;
    }
    wx.navigateTo({
      url: "/pages/appointment-list/index",
    });
  },

  goOrders() {
    if (!isLoggedIn()) {
      this.goLogin();
      return;
    }
    wx.navigateTo({
      url: "/pages/order-list/index",
    });
  },

  goAddress() {
    if (!isLoggedIn()) {
      this.goLogin();
      return;
    }
    wx.navigateTo({
      url: "/pages/address/index",
    });
  },

  handleLogout(this: ProfilePageInstance) {
    wx.showModal({
      title: "提示",
      content: "确定要退出登录吗？",
      success: (res) => {
        if (res.confirm) {
          clearSession();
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
