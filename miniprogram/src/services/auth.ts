import type { AppLoginResponse, AppUserProfile, WechatLoginPayload } from "../types/auth";
import { request } from "../utils/request";

export function wechatLogin(payload: WechatLoginPayload) {
  return request<AppLoginResponse>({
    url: "/api/app/auth/wechat-login",
    method: "POST",
    data: payload,
    auth: false,
    skipAuthRedirect: true,
  });
}

export function fetchCurrentUser() {
  return request<AppUserProfile>({
    url: "/api/app/auth/me",
    method: "GET",
  });
}
