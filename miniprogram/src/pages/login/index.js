"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const auth_1 = require("../../services/auth");
const auth_2 = require("../../utils/auth");
function normalizeTarget(redirect) {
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
    onLoad(options) {
        this.setData({
            redirect: typeof options.redirect === "string" ? decodeURIComponent(options.redirect) : "",
        });
    },
    onShow() {
        if ((0, auth_2.isLoggedIn)()) {
            this.navigateAfterLogin();
        }
    },
    async handleWechatLogin() {
        if (this.data.loading) {
            return;
        }
        this.setData({ loading: true });
        try {
            const profile = await this.obtainUserProfile();
            const loginResult = await wx.login();
            const response = await (0, auth_1.wechatLogin)({
                code: loginResult.code,
                nickname: profile.nickname,
                avatar: profile.avatar,
            });
            (0, auth_2.saveSession)(response.token, response.user);
            wx.showToast({
                title: "登录成功",
                icon: "success",
            });
            this.navigateAfterLogin();
        }
        catch (error) {
            const message = error instanceof Error ? error.message : "登录失败，请稍后再试";
            wx.showToast({
                title: message,
                icon: "none",
            });
        }
        finally {
            this.setData({ loading: false });
        }
    },
    obtainUserProfile() {
        return new Promise((resolve, reject) => {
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
    navigateAfterLogin() {
        const target = normalizeTarget(this.data.redirect);
        if (target === "/pages/home/index") {
            wx.reLaunch({ url: target });
            return;
        }
        wx.redirectTo({ url: target });
    },
});
