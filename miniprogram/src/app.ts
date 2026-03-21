import { getStoredToken, getStoredUser } from "./utils/auth";
import type { AppGlobalData } from "./types/auth";

App<IAppOption>({
  globalData: {
    appName: "EightMall",
    token: "",
    user: null,
  },
  onLaunch() {
    this.globalData.token = getStoredToken();
    this.globalData.user = getStoredUser();
    console.log("EightMall miniprogram bootstrapped");
  },
});

export interface IAppOption {
  globalData: AppGlobalData;
}
