import type { ApiResponse } from "../types/api";
import { clearSession, getStoredToken, redirectToLogin } from "./auth";

interface RequestOptions extends WechatMiniprogram.RequestOption {
  auth?: boolean;
  skipAuthRedirect?: boolean;
}

const BASE_URL = "http://127.0.0.1:8081";

function buildUrl(url: string) {
  if (/^https?:\/\//.test(url)) {
    return url;
  }
  return `${BASE_URL}${url}`;
}

export function resolveAssetUrl(url: string) {
  if (!url) {
    return "";
  }
  return buildUrl(url);
}

export function request<T>(options: RequestOptions) {
  return new Promise<T>((resolve, reject) => {
    const token = getStoredToken();
    const headers: Record<string, string> = {
      ...(options.header as Record<string, string> | undefined),
    };
    if (options.auth !== false && token) {
      headers.Authorization = `Bearer ${token}`;
    }
    if (!headers["Content-Type"] && options.method && options.method.toUpperCase() !== "GET") {
      headers["Content-Type"] = "application/json";
    }

    wx.request<ApiResponse<T>>({
      ...options,
      url: buildUrl(options.url),
      header: headers,
      success: (res) => {
        const response = res.data;
        const unauthorized = res.statusCode === 401 || response?.code === 401;
        if (unauthorized) {
          clearSession();
          if (!options.skipAuthRedirect) {
            redirectToLogin();
          }
          reject(new Error(response?.message || "登录状态已失效"));
          return;
        }
        if (res.statusCode < 200 || res.statusCode >= 300 || !response) {
          reject(new Error(response?.message || "请求失败"));
          return;
        }
        if (response.code !== 0) {
          reject(new Error(response.message || "请求失败"));
          return;
        }
        resolve(response.data);
      },
      fail: (error) => {
        reject(new Error(error.errMsg || "网络请求失败"));
      },
    });
  });
}
