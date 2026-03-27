import type { MeasureAppointmentStatus } from "@/types/api";

export const MEASURE_APPOINTMENT_STATUS_META: Record<MeasureAppointmentStatus, { label: string; color: string }> = {
  pending: { label: "待确认", color: "gold" },
  confirmed: { label: "已确认", color: "blue" },
  visited: { label: "已上门", color: "cyan" },
  completed: { label: "已完成", color: "green" },
  cancelled: { label: "已取消", color: "default" },
};

/**
 * 时间段映射（旧格式 morning/afternoon/evening）。
 * 新格式如 "09:00-10:00" 直接显示，不需映射。
 */
export const TIME_SLOT_META: Record<string, { label: string }> = {
  morning: { label: "上午 (8:00-12:00)" },
  afternoon: { label: "下午 (14:00-18:00)" },
  evening: { label: "晚间 (18:00-21:00)" },
};

export const MEASURE_APPOINTMENT_STATUS_FILTER_OPTIONS = [
  { label: "全部状态", value: "" },
  { label: "待确认", value: "pending" },
  { label: "已确认", value: "confirmed" },
  { label: "已上门", value: "visited" },
  { label: "已完成", value: "completed" },
  { label: "已取消", value: "cancelled" },
] as const satisfies ReadonlyArray<{ label: string; value: MeasureAppointmentStatus | "" }>;

/**
 * 时间段选项（1小时粒度，用于新建预约）。
 */
export const TIME_SLOT_OPTIONS = [
  { label: "09:00-10:00", value: "09:00-10:00" },
  { label: "10:00-11:00", value: "10:00-11:00" },
  { label: "11:00-12:00", value: "11:00-12:00" },
  { label: "13:00-14:00", value: "13:00-14:00" },
  { label: "14:00-15:00", value: "14:00-15:00" },
  { label: "15:00-16:00", value: "15:00-16:00" },
  { label: "16:00-17:00", value: "16:00-17:00" },
  { label: "18:00-19:00", value: "18:00-19:00" },
  { label: "19:00-20:00", value: "19:00-20:00" },
  { label: "20:00-21:00", value: "20:00-21:00" },
] as const;
