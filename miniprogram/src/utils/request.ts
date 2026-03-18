export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

export function request<T>(options: WechatMiniprogram.RequestOption) {
  return new Promise<ApiResponse<T>>((resolve, reject) => {
    wx.request({
      ...options,
      success: (res) => resolve(res.data as ApiResponse<T>),
      fail: reject,
    });
  });
}
