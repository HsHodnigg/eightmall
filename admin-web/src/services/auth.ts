import { request } from "@/services/request";

export type AdminLoginMethod = "password" | "sms_code";

export interface AdminProfile {
  id: number;
  name: string;
  account: string;
}

export interface AdminLoginPayload {
  account: string;
  password: string;
  loginMethod?: AdminLoginMethod;
}

export interface AdminLoginResult {
  token: string;
  admin: AdminProfile;
}

export function adminLogin(payload: AdminLoginPayload) {
  return request.post<any, AdminLoginResult>("/admin/auth/login", {
    account: payload.account,
    password: payload.password,
  });
}

export function fetchCurrentAdmin() {
  return request.get<any, AdminProfile>("/admin/auth/me");
}
