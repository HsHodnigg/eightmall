"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.wechatLogin = wechatLogin;
exports.fetchCurrentUser = fetchCurrentUser;
const request_1 = require("../utils/request");
function wechatLogin(payload) {
    return (0, request_1.request)({
        url: "/api/app/auth/wechat-login",
        method: "POST",
        data: payload,
        auth: false,
        skipAuthRedirect: true,
    });
}
function fetchCurrentUser() {
    return (0, request_1.request)({
        url: "/api/app/auth/me",
        method: "GET",
    });
}
