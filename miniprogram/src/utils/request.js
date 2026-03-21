"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.resolveAssetUrl = resolveAssetUrl;
exports.request = request;
const auth_1 = require("./auth");
const BASE_URL = "http://127.0.0.1:8081";
function buildUrl(url) {
    if (/^https?:\/\//.test(url)) {
        return url;
    }
    return `${BASE_URL}${url}`;
}
function resolveAssetUrl(url) {
    if (!url) {
        return "";
    }
    return buildUrl(url);
}
function request(options) {
    return new Promise((resolve, reject) => {
        const token = (0, auth_1.getStoredToken)();
        const headers = {
            ...options.header,
        };
        if (options.auth !== false && token) {
            headers.Authorization = `Bearer ${token}`;
        }
        if (!headers["Content-Type"] && options.method && options.method.toUpperCase() !== "GET") {
            headers["Content-Type"] = "application/json";
        }
        wx.request({
            ...options,
            url: buildUrl(options.url),
            header: headers,
            success: (res) => {
                const response = res.data;
                const unauthorized = res.statusCode === 401 || (response === null || response === void 0 ? void 0 : response.code) === 401;
                if (unauthorized) {
                    (0, auth_1.clearSession)();
                    if (!options.skipAuthRedirect) {
                        (0, auth_1.redirectToLogin)();
                    }
                    reject(new Error((response === null || response === void 0 ? void 0 : response.message) || "登录状态已失效"));
                    return;
                }
                if (res.statusCode < 200 || res.statusCode >= 300 || !response) {
                    reject(new Error((response === null || response === void 0 ? void 0 : response.message) || "请求失败"));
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
