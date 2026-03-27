"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.TIME_SLOT_SHORT_MAP = exports.TIME_SLOT_MAP = exports.APPOINTMENT_STATUS_COLOR_MAP = exports.APPOINTMENT_STATUS_MAP = exports.TIME_SLOT_VALUES = exports.APPOINTMENT_STATUS_FLOW = exports.APPOINTMENT_STATUS_VALUES = void 0;
exports.formatTimeSlot = formatTimeSlot;
exports.formatTimeSlotShort = formatTimeSlotShort;
/**
 * 量尺预约状态。
 */
exports.APPOINTMENT_STATUS_VALUES = [
    "pending",
    "confirmed",
    "visited",
    "completed",
    "cancelled",
];
/**
 * 量尺预约状态流程（用于状态进度条）。
 */
exports.APPOINTMENT_STATUS_FLOW = [
    "pending",
    "confirmed",
    "visited",
    "completed",
];
/**
 * 时间段枚举（旧格式，用于历史数据兼容）。
 */
exports.TIME_SLOT_VALUES = ["morning", "afternoon", "evening"];
/**
 * 状态文案映射。
 */
exports.APPOINTMENT_STATUS_MAP = {
    pending: "待确认",
    confirmed: "已确认",
    visited: "已上门",
    completed: "已完成",
    cancelled: "已取消",
};
/**
 * 状态颜色映射。
 */
exports.APPOINTMENT_STATUS_COLOR_MAP = {
    pending: "#f0ad4e",
    confirmed: "#5bc0de",
    visited: "#17a2b8",
    completed: "#1f9d55",
    cancelled: "#999999",
};
/**
 * 时间段文案映射（旧格式 morning/afternoon/evening）。
 * 新格式如 "09:00-10:00" 直接显示，不需映射。
 */
exports.TIME_SLOT_MAP = {
    morning: "上午 8:00-12:00",
    afternoon: "下午 14:00-18:00",
    evening: "晚间 18:00-21:00",
};
/**
 * 获取时间段显示文本（兼容新旧格式）。
 * - 旧格式（morning/afternoon/evening）：返回对应的中文文案
 * - 新格式（如 "09:00-10:00"）：直接返回原始值
 */
function formatTimeSlot(slot) {
    var _a;
    if (!slot)
        return "";
    return (_a = exports.TIME_SLOT_MAP[slot]) !== null && _a !== void 0 ? _a : slot;
}
/**
 * 时间段简短文案映射（旧格式）。
 * 新格式如 "09:00-10:00" 直接显示，不需映射。
 */
exports.TIME_SLOT_SHORT_MAP = {
    morning: "上午",
    afternoon: "下午",
    evening: "晚间",
};
/**
 * 获取时间段简短显示文本（兼容新旧格式）。
 * - 旧格式（morning/afternoon/evening）：返回简短文案（上午/下午/晚间）
 * - 新格式（如 "09:00-10:00"）：直接返回原始值
 */
function formatTimeSlotShort(slot) {
    var _a;
    if (!slot)
        return "";
    return (_a = exports.TIME_SLOT_SHORT_MAP[slot]) !== null && _a !== void 0 ? _a : slot;
}
