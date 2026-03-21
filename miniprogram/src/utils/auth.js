"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.getStoredToken = getStoredToken;
exports.getStoredUser = getStoredUser;
exports.saveSession = saveSession;
exports.clearSession = clearSession;
exports.isLoggedIn = isLoggedIn;
exports.redirectToLogin = redirectToLogin;
exports.requireLogin = requireLogin;
const TOKEN_KEY = "eightmall.app.token";
const USER_KEY = "eightmall.app.user";
function getAppGlobalData() {
    try {
        const app = getApp();
        return app.globalData;
    }
    catch (error) {
        return null;
    }
}
function buildRedirectUrl(path) {
    return `/pages/login/index?redirect=${encodeURIComponent(path)}`;
}
function buildCurrentPath() {
    const pages = getCurrentPages();
    const currentPage = pages[pages.length - 1];
    if (!currentPage) {
        return "/pages/home/index";
    }
    const query = Object.entries(currentPage.options || {})
        .filter((entry) => typeof entry[1] === "string")
        .map(([key, value]) => `${encodeURIComponent(key)}=${encodeURIComponent(value)}`)
        .join("&");
    const route = currentPage.route.startsWith("/") ? currentPage.route : `/${currentPage.route}`;
    return query ? `${route}?${query}` : route;
}
function syncGlobalData(token, user) {
    const globalData = getAppGlobalData();
    if (!globalData) {
        return;
    }
    globalData.token = token;
    globalData.user = user;
}
function getStoredToken() {
    return wx.getStorageSync(TOKEN_KEY) || "";
}
function getStoredUser() {
    return wx.getStorageSync(USER_KEY) || null;
}
function saveSession(token, user) {
    wx.setStorageSync(TOKEN_KEY, token);
    wx.setStorageSync(USER_KEY, user);
    syncGlobalData(token, user);
}
function clearSession() {
    wx.removeStorageSync(TOKEN_KEY);
    wx.removeStorageSync(USER_KEY);
    syncGlobalData("", null);
}
function isLoggedIn() {
    return Boolean(getStoredToken());
}
function redirectToLogin(redirect) {
    const target = redirect || buildCurrentPath();
    wx.redirectTo({
        url: buildRedirectUrl(target),
    });
}
function requireLogin(redirect) {
    if (isLoggedIn()) {
        return true;
    }
    redirectToLogin(redirect);
    return false;
}
