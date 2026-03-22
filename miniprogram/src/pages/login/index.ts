import { wechatLogin } from "../../services/auth";
import { isLoggedIn, saveSession } from "../../utils/auth";

interface LoginPageData {
  title: string;
  description: string;
  loading: boolean;
  redirect: string;
}

interface LoginPageInstance {
  data: LoginPageData;
  setData(data: Partial<LoginPageData>): void;
  navigateAfterLogin(): void;
  obtainUserProfile(): Promise<{ nickname: string; avatar: string }>;
}

function normalizeTarget(redirect: string) {
  if (!redirect || redirect.includes("/pages/login/index")) {
    return "/pages/home/index";
  }
  return redirect;
}

Page({
  data: {
    title: "微信授权登录",
    description: "登录后即可浏览首页，并进入下单流程。",
    loading: false,
    redirect: "",
  },

  onLoad(this: LoginPageInstance, options: Record<string, string>) {
    this.setData({
      redirect: typeof options.redirect === "string" ? decodeURIComponent(options.redirect) : "",
    });
  },

  onShow(this: LoginPageInstance) {
    if (isLoggedIn()) {
      this.navigateAfterLogin();
    }
  },

  async handleWechatLogin(this: LoginPageInstance) {
    if (this.data.loading) {
      return;
    }
    this.setData({ loading: true });
    try {
      const profile = await this.obtainUserProfile();
      const loginResult = await wx.login();
      const response = await wechatLogin({
        code: loginResult.code,
        nickname: profile.nickname,
        avatar: profile.avatar,
      });
      saveSession(response.token, response.user);
      wx.showToast({
        title: "登录成功",
        icon: "success",
      });
      this.navigateAfterLogin();
    } catch (error) {
      const message = error instanceof Error ? error.message : "登录失败，请稍后再试";
      wx.showToast({
        title: message,
        icon: "none",
      });
    } finally {
      this.setData({ loading: false });
    }
  },

  obtainUserProfile() {
    return new Promise<{ nickname: string; avatar: string }>((resolve, reject) => {
      wx.getUserProfile({
        desc: "用于完善会员资料",
        success: (res) => {
          resolve({
            nickname: res.userInfo.nickName,
            avatar: res.userInfo.avatarUrl,
          });
        },
        fail: () => {
          reject(new Error("需要授权才能使用完整功能"));
        },
      });
    });
  },

  navigateAfterLogin(this: LoginPageInstance) {
    const target = normalizeTarget(this.data.redirect);
    if (target === "/pages/home/index") {
      wx.reLaunch({ url: target });
      return;
    }
    wx.redirectTo({ url: target });
  },
});
