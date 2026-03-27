/**
 * 量尺预约状态。
 */
export const APPOINTMENT_STATUS_VALUES = [
  "pending",
  "confirmed",
  "visited",
  "completed",
  "cancelled",
] as const;

export type AppointmentStatus = (typeof APPOINTMENT_STATUS_VALUES)[number];

/**
 * 量尺预约状态流程（用于状态进度条）。
 */
export const APPOINTMENT_STATUS_FLOW: AppointmentStatus[] = [
  "pending",
  "confirmed",
  "visited",
  "completed",
];

/**
 * 时间段枚举（旧格式，用于历史数据兼容）。
 */
export const TIME_SLOT_VALUES = ["morning", "afternoon", "evening"] as const;

export type TimeSlot = (typeof TIME_SLOT_VALUES)[number];

/**
 * 状态文案映射。
 */
export const APPOINTMENT_STATUS_MAP: Record<AppointmentStatus, string> = {
  pending: "待确认",
  confirmed: "已确认",
  visited: "已上门",
  completed: "已完成",
  cancelled: "已取消",
};

/**
 * 状态颜色映射。
 */
export const APPOINTMENT_STATUS_COLOR_MAP: Record<AppointmentStatus, string> = {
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
export const TIME_SLOT_MAP: Record<TimeSlot, string> = {
  morning: "上午 8:00-12:00",
  afternoon: "下午 14:00-18:00",
  evening: "晚间 18:00-21:00",
};

/**
 * 获取时间段显示文本（兼容新旧格式）。
 * - 旧格式（morning/afternoon/evening）：返回对应的中文文案
 * - 新格式（如 "09:00-10:00"）：直接返回原始值
 */
export function formatTimeSlot(slot: string | null | undefined): string {
  if (!slot) return "";
  return TIME_SLOT_MAP[slot as TimeSlot] ?? slot;
}

/**
 * 时间段简短文案映射（旧格式）。
 * 新格式如 "09:00-10:00" 直接显示，不需映射。
 */
export const TIME_SLOT_SHORT_MAP: Record<TimeSlot, string> = {
  morning: "上午",
  afternoon: "下午",
  evening: "晚间",
};

/**
 * 获取时间段简短显示文本（兼容新旧格式）。
 * - 旧格式（morning/afternoon/evening）：返回简短文案（上午/下午/晚间）
 * - 新格式（如 "09:00-10:00"）：直接返回原始值
 */
export function formatTimeSlotShort(slot: string | null | undefined): string {
  if (!slot) return "";
  return TIME_SLOT_SHORT_MAP[slot as TimeSlot] ?? slot;
}

/**
 * 量尺预约响应。
 */
export interface MeasureAppointment {
  id: number;
  appointmentNo: string;
  demandId: number;
  userId: number;
  orderId?: number;
  status: AppointmentStatus;
  contactName: string;
  contactPhone: string;
  province?: string;
  city?: string;
  district?: string;
  communityName?: string;
  detailAddress?: string;
  scheduledDate: string;
  timeSlot: string;  // 旧格式: morning/afternoon/evening，新格式: "09:00-10:00" 等
  customerRemark?: string;
  measureStaffName?: string;
  measureResult?: string;
  merchantRemark?: string;
  confirmedAt?: string;
  completedAt?: string;
  cancelledAt?: string;
  createdAt: string;
  updatedAt: string;
  // 格式化字段
  statusText?: string;
  timeSlotText?: string;
  scheduledDateText?: string;
  fullAddress?: string;
  createdAtText?: string;
  confirmedAtText?: string;
  completedAtText?: string;
  cancelledAtText?: string;
}

/**
 * 创建预约请求参数。
 */
export interface CreateAppointmentParams {
  demandId: number;
  contactName: string;
  contactPhone: string;
  province?: string;
  city?: string;
  district?: string;
  communityName?: string;
  detailAddress?: string;
  scheduledDate: string;
  timeSlot: string;
  customerRemark?: string;
}

/**
 * 预约列表查询参数。
 */
export interface AppointmentListParams {
  status?: AppointmentStatus;
  page?: number;
  pageSize?: number;
}

/**
 * 预约摘要信息（用于需求单详情中展示当前有效预约）。
 */
export interface AppointmentSummary {
  id: number;
  appointmentNo: string;
  status: AppointmentStatus;
  scheduledDate: string;
  timeSlot: string;  // 旧格式: morning/afternoon/evening，新格式: "09:00-10:00" 等
  measureStaffName?: string | null;
  measureResult?: string | null;
  // 格式化字段
  statusText?: string;
  scheduledDateText?: string;
  timeSlotText?: string;
}

/**
 * 用户端修改预约请求参数。
 * 仅允许修改 scheduledDate、timeSlot、customerRemark 三个字段。
 */
export interface UpdateAppointmentParams {
  scheduledDate: string;
  timeSlot: string;
  customerRemark?: string;
}
