"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.DEMAND_STATUS_COLOR_MAP = exports.DEMAND_STATUS_MAP = exports.CUSTOM_DEMAND_STATUS_FLOW = exports.CUSTOM_DEMAND_STATUS_VALUES = void 0;
exports.CUSTOM_DEMAND_STATUS_VALUES = [
    "new",
    "contacted",
    "measuring_scheduled",
    "measuring_done",
    "quoted",
    "converted",
    "closed",
];
exports.CUSTOM_DEMAND_STATUS_FLOW = [...exports.CUSTOM_DEMAND_STATUS_VALUES];
/**
 * 需求单状态枚举。
 */
exports.DEMAND_STATUS_MAP = {
    new: "待跟进",
    contacted: "已联系",
    measuring_scheduled: "量尺安排中",
    measuring_done: "量尺完成",
    quoted: "已报价",
    converted: "已转化",
    closed: "已关闭",
};
/**
 * 需求单状态对应颜色。
 */
exports.DEMAND_STATUS_COLOR_MAP = {
    new: "#f0ad4e",
    contacted: "#5bc0de",
    measuring_scheduled: "#0275d8",
    measuring_done: "#9966cc",
    quoted: "#5cb85c",
    converted: "#ff9900",
    closed: "#999999",
};
