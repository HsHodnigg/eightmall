"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.createDemand = createDemand;
exports.getMyDemands = getMyDemands;
exports.getDemandDetail = getDemandDetail;
exports.uploadImage = uploadImage;
const request_1 = require("../utils/request");
const demand_1 = require("../types/demand");
/**
 * 格式化时间字符串。
 */
function formatTime(value) {
    if (!value) {
        return "";
    }
    return value.replace("T", " ").slice(0, 16);
}
/**
 * 格式化预算范围。
 */
function formatBudget(min, max) {
    if (!min && !max) {
        return "";
    }
    const minText = min ? `¥${(min / 100).toFixed(0)}` : "";
    const maxText = max ? `¥${(max / 100).toFixed(0)}` : "";
    if (minText && maxText) {
        return `${minText} - ${maxText}`;
    }
    if (minText) {
        return `${minText} 起`;
    }
    return `不超过 ${maxText}`;
}
/**
 * 规范化需求单数据。
 */
function normalizeDemand(demand) {
    return {
        ...demand,
        statusText: demand_1.DEMAND_STATUS_MAP[demand.status] || demand.status,
        createdAtText: formatTime(demand.createdAt),
        budgetText: formatBudget(demand.budgetMin, demand.budgetMax),
        files: (demand.files || []).map((file) => ({
            ...file,
            fileUrl: (0, request_1.resolveAssetUrl)(file.fileUrl),
        })),
        product: demand.product
            ? {
                ...demand.product,
                coverImage: (0, request_1.resolveAssetUrl)(demand.product.coverImage),
            }
            : null,
    };
}
/**
 * 创建定制需求单。
 */
async function createDemand(data) {
    const demand = await (0, request_1.request)({
        url: "/api/app/custom-demands",
        method: "POST",
        data,
    });
    return normalizeDemand(demand);
}
/**
 * 获取我的需求单列表。
 */
async function getMyDemands(params = {}) {
    const query = [];
    if (params.status) {
        query.push(`status=${encodeURIComponent(params.status)}`);
    }
    if (params.page) {
        query.push(`page=${params.page}`);
    }
    if (params.pageSize) {
        query.push(`pageSize=${params.pageSize}`);
    }
    const queryStr = query.length > 0 ? `?${query.join("&")}` : "";
    const response = await (0, request_1.request)({
        url: `/api/app/custom-demands${queryStr}`,
        method: "GET",
    });
    return {
        ...response,
        list: response.list.map(normalizeDemand),
    };
}
/**
 * 获取需求单详情。
 */
async function getDemandDetail(id) {
    const demand = await (0, request_1.request)({
        url: `/api/app/custom-demands/${id}`,
        method: "GET",
    });
    return normalizeDemand(demand);
}
/**
 * 上传图片。
 */
function uploadImage(filePath) {
    return new Promise((resolve, reject) => {
        wx.uploadFile({
            url: "http://127.0.0.1:8081/api/app/upload/image",
            filePath,
            name: "file",
            header: {
                Authorization: `Bearer ${wx.getStorageSync("eightmall.app.token") || ""}`,
            },
            success: (res) => {
                if (res.statusCode < 200 || res.statusCode >= 300) {
                    reject(new Error("图片上传失败"));
                    return;
                }
                try {
                    const data = JSON.parse(res.data);
                    if (data.code !== 0) {
                        reject(new Error(data.message || "图片上传失败"));
                        return;
                    }
                    resolve(data.data.url);
                }
                catch {
                    reject(new Error("图片上传失败"));
                }
            },
            fail: (error) => {
                reject(new Error(error.errMsg || "图片上传失败"));
            },
        });
    });
}
