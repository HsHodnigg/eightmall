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
});
