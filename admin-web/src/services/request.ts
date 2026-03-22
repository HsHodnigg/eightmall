import axios from "axios";
import type { AxiosResponse } from "axios";
import { clearAdminSession, getAdminToken } from "@/utils/storage";

export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

export const request = axios.create({
  baseURL: "/api",
  timeout: 10000,
});

request.interceptors.request.use((config) => {
  const token = getAdminToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

request.interceptors.response.use((response: AxiosResponse<ApiResponse<unknown>>) => {
  const result = response.data as ApiResponse<unknown>;

  if (result.code !== 0) {
    if (result.code === 401) {
      clearAdminSession();
      if (window.location.pathname !== "/login") {
        window.location.href = "/login";
      }
    }
    return Promise.reject(new Error(result.message || "请求失败"));
  }

  return result.data as AxiosResponse["data"];
}, (error) => {
  const status = error?.response?.status as number | undefined;
  const code = error?.response?.data?.code as number | undefined;
  const message = error?.response?.data?.message as string | undefined;

  if (status === 401 || code === 401) {
    clearAdminSession();
    if (window.location.pathname !== "/login") {
      window.location.href = "/login";
    }
    return Promise.reject(new Error(message || "登录状态已失效"));
  }

  return Promise.reject(new Error(message || error?.message || "网络请求失败"));
});
