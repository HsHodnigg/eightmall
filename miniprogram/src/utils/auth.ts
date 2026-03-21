import type { AppGlobalData, AppUserProfile } from "../types/auth";

const TOKEN_KEY = "eightmall.app.token";
const USER_KEY = "eightmall.app.user";

function getAppGlobalData(): AppGlobalData | null {
  try {
    const app = getApp<{ globalData: AppGlobalData }>();
    return app.globalData;
  } catch (error) {
    return null;
  }
}

function buildRedirectUrl(path: string) {
  return `/pages/login/index?redirect=${encodeURIComponent(path)}`;
}

function buildCurrentPath() {
  const pages = getCurrentPages();
  const currentPage = pages[pages.length - 1];
  if (!currentPage) {
    return "/pages/home/index";
  }
  const query = Object.entries(currentPage.options || {})
    .filter((entry): entry is [string, string] => typeof entry[1] === "string")
    .map(([key, value]) => `${encodeURIComponent(key)}=${encodeURIComponent(value)}`)
    .join("&");
  const route = currentPage.route.startsWith("/") ? currentPage.route : `/${currentPage.route}`;
  return query ? `${route}?${query}` : route;
}

function syncGlobalData(token: string, user: AppUserProfile | null) {
  const globalData = getAppGlobalData();
  if (!globalData) {
    return;
  }
  globalData.token = token;
  globalData.user = user;
}

export function getStoredToken() {
  return wx.getStorageSync(TOKEN_KEY) || "";
}

export function getStoredUser() {
  return (wx.getStorageSync(USER_KEY) as AppUserProfile | undefined) || null;
}

export function saveSession(token: string, user: AppUserProfile) {
  wx.setStorageSync(TOKEN_KEY, token);
  wx.setStorageSync(USER_KEY, user);
  syncGlobalData(token, user);
}

export function clearSession() {
  wx.removeStorageSync(TOKEN_KEY);
  wx.removeStorageSync(USER_KEY);
  syncGlobalData("", null);
}

export function isLoggedIn() {
  return Boolean(getStoredToken());
}

export function redirectToLogin(redirect?: string) {
  const target = redirect || buildCurrentPath();
  wx.redirectTo({
    url: buildRedirectUrl(target),
  });
}

export function requireLogin(redirect?: string) {
  if (isLoggedIn()) {
    return true;
  }
  redirectToLogin(redirect);
  return false;
}
