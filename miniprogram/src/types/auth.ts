export interface AppUserProfile {
  id: number;
  openId: string;
  nickname: string;
  avatar: string;
  phone: string;
}

export interface WechatLoginPayload {
  code: string;
  nickname: string;
  avatar: string;
}

export interface AppLoginResponse {
  token: string;
  user: AppUserProfile;
}

export interface AppGlobalData {
  appName: string;
  token: string;
  user: AppUserProfile | null;
}
