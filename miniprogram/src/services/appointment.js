"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.createAppointment = createAppointment;
exports.getAppointmentList = getAppointmentList;
exports.getAppointmentDetail = getAppointmentDetail;
exports.updateAppointment = updateAppointment;
const request_1 = require("../utils/request");
const appointment_1 = require("../types/appointment");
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
 * 格式化日期字符串。
 */
function formatDate(value) {
    if (!value) {
        return "";
    }
    // 处理 LocalDate 格式 "2024-03-20" 或 LocalDateTime 格式
    return value.slice(0, 10);
}
/**
 * 构建完整地址。
 */
function buildFullAddress(appointment) {
    const parts = [
        appointment.province,
        appointment.city,
        appointment.district,
        appointment.communityName,
        appointment.detailAddress,
    ].filter(Boolean);
    return parts.join("");
}
/**
 * 规范化预约数据。
 */
function normalizeAppointment(appointment) {
    return {
        ...appointment,
        statusText: appointment_1.APPOINTMENT_STATUS_MAP[appointment.status] || appointment.status,
        timeSlotText: appointment_1.TIME_SLOT_SHORT_MAP[appointment.timeSlot] || appointment.timeSlot,
        scheduledDateText: formatDate(appointment.scheduledDate),
        fullAddress: buildFullAddress(appointment),
        createdAtText: formatTime(appointment.createdAt),
        confirmedAtText: formatTime(appointment.confirmedAt),
        completedAtText: formatTime(appointment.completedAt),
        cancelledAtText: formatTime(appointment.cancelledAt),
    };
}
/**
 * 创建量尺预约。
 */
async function createAppointment(data) {
    const appointment = await (0, request_1.request)({
        url: "/api/app/measure-appointments",
        method: "POST",
        data,
    });
    return normalizeAppointment(appointment);
}
/**
 * 获取我的预约列表。
 */
async function getAppointmentList(params = {}) {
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
        url: `/api/app/measure-appointments${queryStr}`,
        method: "GET",
    });
    return {
        ...response,
        list: response.list.map(normalizeAppointment),
    };
}
/**
 * 获取预约详情。
 */
async function getAppointmentDetail(id) {
    const appointment = await (0, request_1.request)({
        url: `/api/app/measure-appointments/${id}`,
        method: "GET",
    });
    return normalizeAppointment(appointment);
}
/**
 * 用户端修改预约。
 * 仅允许修改自己的预约，且状态必须为 pending 或 confirmed。
 * 可修改字段：scheduledDate、timeSlot、customerRemark
 */
async function updateAppointment(id, data) {
    const appointment = await (0, request_1.request)({
        url: `/api/app/measure-appointments/${id}`,
        method: "PATCH",
        data,
    });
    return normalizeAppointment(appointment);
}
