import { request } from "@/services/request";
import type {
  MeasureAppointment,
  MeasureAppointmentCreateRequest,
  MeasureAppointmentListParams,
  MeasureAppointmentStatusUpdateRequest,
  MeasureAppointmentUpdateRequest,
  PageResponse,
} from "@/types/api";

/**
 * 获取预约列表
 */
export function getAppointmentList(params: MeasureAppointmentListParams = {}) {
  return request.get<any, PageResponse<MeasureAppointment>>("/admin/measure-appointments", { params });
}

/**
 * 获取预约详情
 */
export function getAppointmentDetail(id: number) {
  return request.get<any, MeasureAppointment>(`/admin/measure-appointments/${id}`);
}

/**
 * 创建预约
 */
export function createAppointment(data: MeasureAppointmentCreateRequest) {
  return request.post<any, MeasureAppointment>("/admin/measure-appointments", data);
}

/**
 * 更新预约信息
 */
export function updateAppointment(id: number, data: MeasureAppointmentUpdateRequest) {
  return request.patch<any, MeasureAppointment>(`/admin/measure-appointments/${id}`, data);
}

/**
 * 更新预约状态
 */
export function updateAppointmentStatus(id: number, data: MeasureAppointmentStatusUpdateRequest) {
  return request.patch<any, MeasureAppointment>(`/admin/measure-appointments/${id}/status`, data);
}
