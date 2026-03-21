"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const auth_1 = require("./utils/auth");
App({
    globalData: {
        appName: "EightMall",
        token: "",
        user: null,
    },
    onLaunch() {
        this.globalData.token = (0, auth_1.getStoredToken)();
        this.globalData.user = (0, auth_1.getStoredUser)();
        console.log("EightMall miniprogram bootstrapped");
    },
});
