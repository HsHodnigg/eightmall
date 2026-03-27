import type { ApiResponse } from "../types/api";
import { clearSession, getStoredToken, redirectToLogin } from "./auth";

// 扩展 method 类型支持 PATCH
type HttpMethod = "OPTIONS" | "GET" | "HEAD" | "POST" | "PUT" | "DELETE" | "TRACE" | "CONNECT" | "PATCH";

interface RequestOptions extends Omit<WechatMiniprogram.RequestOption, "method"> {
  method?: HttpMethod;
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

    // 处理 PATCH 方法：小程序不直接支持，使用 POST + X-HTTP-Method-Override
    let actualMethod = options.method as WechatMiniprogram.RequestOption["method"];
    if (options.method?.toUpperCase() === "PATCH") {
      actualMethod = "POST";
      headers["X-HTTP-Method-Override"] = "PATCH";
    }

    wx.request<ApiResponse<T>>({
      ...options,
      method: actualMethod,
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
