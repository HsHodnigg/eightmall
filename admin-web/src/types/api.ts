export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

export interface PageResponse<T> {
  list: T[];
  total: number;
  page: number;
  pageSize: number;
}

// 需求单状态枚举
export const CUSTOM_DEMAND_STATUS_VALUES = [
  "new",
  "contacted",
  "measuring_scheduled",
  "measuring_done",
  "quoted",
  "converted",
  "closed",
] as const;

export type CustomDemandStatus = (typeof CUSTOM_DEMAND_STATUS_VALUES)[number];

// 需求单关联商品
export interface CustomDemandProduct {
  id: number;
  name: string;
  coverImage: string;
  productType: string;
  priceDisplayMode: string;
  displayPrice: number;
}

// 需求单附件
export interface CustomDemandFile {
  id: number;
  fileUrl: string;
  fileType: string;
  sort: number;
}

// 预约摘要（用于需求单详情中展示当前有效预约）
export interface AppointmentSummary {
  id: number;
  appointmentNo: string;
  status: MeasureAppointmentStatus;
  scheduledDate: string;
  timeSlot: string;
  measureStaffName?: string | null;
  measureResult?: string | null;
}

// 需求单响应
export interface CustomDemand {
  id: number;
  demandNo: string;
  userId: number;
  productId: number;
  status: CustomDemandStatus;
  demandType: string;
  contactName: string;
  contactPhone: string;
  province: string;
  city: string;
  district: string;
  communityName?: string;
  detailAddress?: string;
  preferredMeasureDate?: string;
  measureTimeSlot?: string;
  sizeText?: string;
  stylePreference?: string;
  materialPreference?: string;
  colorPreference?: string;
  budgetMin?: number;
  budgetMax?: number;
  installRequired?: boolean;
  remark?: string;
  latestFollowRecord?: string;
  convertedQuotationId?: number;
  convertedOrderId?: number;
  closedReason?: string;
  createdAt: string;
  updatedAt: string;
  product?: CustomDemandProduct;
  files?: CustomDemandFile[];
  currentAppointment?: AppointmentSummary | null;
}

// 需求单列表查询参数
export interface CustomDemandListParams {
  status?: CustomDemandStatus | "";
  keyword?: string;
  page?: number;
  pageSize?: number;
}

// 更新需求单状态请求
export interface UpdateDemandStatusRequest {
  status: CustomDemandStatus;
  remark?: string;
  closedReason?: string;
}

// 添加跟进记录请求
export interface AddFollowRecordRequest {
  content: string;
}

// ============ 量尺预约相关类型 ============

// 量尺预约状态枚举
export const MEASURE_APPOINTMENT_STATUS_VALUES = [
  "pending",
  "confirmed",
  "visited",
  "completed",
  "cancelled",
] as const;

export type MeasureAppointmentStatus = (typeof MEASURE_APPOINTMENT_STATUS_VALUES)[number];

// 量尺预约响应
export interface MeasureAppointment {
  id: number;
  appointmentNo: string;
  demandId?: number;
  userId: number;
  orderId?: number;
  status: MeasureAppointmentStatus;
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
  measureStaffName?: string;
  measureResult?: string;
  merchantRemark?: string;
  confirmedAt?: string;
  completedAt?: string;
  cancelledAt?: string;
  createdAt: string;
  updatedAt: string;
}

// 量尺预约列表查询参数
export interface MeasureAppointmentListParams {
  status?: MeasureAppointmentStatus | "";
  demandId?: number;
  keyword?: string;
  page?: number;
  pageSize?: number;
}

// 创建量尺预约请求
export interface MeasureAppointmentCreateRequest {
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

// 更新量尺预约请求
export interface MeasureAppointmentUpdateRequest {
  contactName?: string;
  contactPhone?: string;
  province?: string;
  city?: string;
  district?: string;
  communityName?: string;
  detailAddress?: string;
  scheduledDate?: string;
  timeSlot?: string;
  customerRemark?: string;
  measureStaffName?: string;
  merchantRemark?: string;
}

// 更新量尺预约状态请求
export interface MeasureAppointmentStatusUpdateRequest {
  status: MeasureAppointmentStatus;
  measureStaffName?: string;
  measureResult?: string;
  merchantRemark?: string;
}
