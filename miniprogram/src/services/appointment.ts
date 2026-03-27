import type {
  MeasureAppointment,
  CreateAppointmentParams,
  AppointmentListParams,
  AppointmentStatus,
  TimeSlot,
  UpdateAppointmentParams,
} from "../types/appointment";
import type { PageResponse } from "../types/api";
import { request } from "../utils/request";
import {
  APPOINTMENT_STATUS_MAP,
  TIME_SLOT_SHORT_MAP,
} from "../types/appointment";

/**
 * 格式化时间字符串。
 */
function formatTime(value?: string | null) {
  if (!value) {
    return "";
  }
  return value.replace("T", " ").slice(0, 16);
}

/**
 * 格式化日期字符串。
 */
function formatDate(value?: string | null) {
  if (!value) {
    return "";
  }
  // 处理 LocalDate 格式 "2024-03-20" 或 LocalDateTime 格式
  return value.slice(0, 10);
}

/**
 * 构建完整地址。
 */
function buildFullAddress(appointment: MeasureAppointment) {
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
function normalizeAppointment(appointment: MeasureAppointment): MeasureAppointment {
  return {
    ...appointment,
    statusText: APPOINTMENT_STATUS_MAP[appointment.status as AppointmentStatus] || appointment.status,
    timeSlotText: TIME_SLOT_SHORT_MAP[appointment.timeSlot as TimeSlot] || appointment.timeSlot,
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
export async function createAppointment(data: CreateAppointmentParams) {
  const appointment = await request<MeasureAppointment>({
    url: "/api/app/measure-appointments",
    method: "POST",
    data,
  });
  return normalizeAppointment(appointment);
}

/**
 * 获取我的预约列表。
 */
export async function getAppointmentList(params: AppointmentListParams = {}) {
  const query: string[] = [];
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
  const response = await request<PageResponse<MeasureAppointment>>({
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
export async function getAppointmentDetail(id: number) {
  const appointment = await request<MeasureAppointment>({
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
export async function updateAppointment(id: number, data: UpdateAppointmentParams) {
  const appointment = await request<MeasureAppointment>({
    url: `/api/app/measure-appointments/${id}`,
    method: "PATCH",
    data,
  });
  return normalizeAppointment(appointment);
}
