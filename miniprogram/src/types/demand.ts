import type { AppointmentSummary } from "./appointment";

/**
 * 定制需求附件信息。
 */
export interface CustomDemandFile {
  id: number;
  fileUrl: string;
  fileType: string;
  sort: number;
}

/**
 * 定制需求关联商品信息。
 */
export interface CustomDemandProduct {
  id: number;
  name: string;
  coverImage: string;
  productType: string;
}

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

export const CUSTOM_DEMAND_STATUS_FLOW = [...CUSTOM_DEMAND_STATUS_VALUES] as const;

/**
 * 定制需求单响应。
 */
export interface CustomDemand {
  id: number;
  demandNo: string;
  userId: number;
  productId: number;
  status: CustomDemandStatus;
  demandType: string | null;
  contactName: string;
  contactPhone: string;
  province: string | null;
  city: string | null;
  district: string | null;
  communityName: string | null;
  detailAddress: string | null;
  preferredMeasureDate: string | null;
  measureTimeSlot: string | null;
  sizeText: string | null;
  stylePreference: string | null;
  materialPreference: string | null;
  colorPreference: string | null;
  budgetMin: number | null;
  budgetMax: number | null;
  installRequired: boolean | null;
  remark: string | null;
  latestFollowRecord: string | null;
  convertedQuotationId: number | null;
  convertedOrderId: number | null;
  closedReason: string | null;
  createdAt: string;
  updatedAt: string;
  product: CustomDemandProduct | null;
  files: CustomDemandFile[];
  // 当前有效预约（新增字段）
  currentAppointment?: AppointmentSummary | null;
  // 格式化字段
  statusText?: string;
  createdAtText?: string;
  budgetText?: string;
}

/**
 * 创建定制需求的附件请求。
 */
export interface CustomDemandFileRequest {
  fileUrl: string;
  fileType: string;
}

/**
 * 创建定制需求请求参数。
 */
export interface CustomDemandCreateRequest {
  productId?: number;
  demandType?: string;
  contactName: string;
  contactPhone: string;
  province?: string;
  city?: string;
  district?: string;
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
  files?: CustomDemandFileRequest[];
}

/**
 * 需求列表查询参数。
 */
export interface CustomDemandListParams {
  status?: CustomDemandStatus;
  page?: number;
  pageSize?: number;
}

/**
 * 需求单状态枚举。
 */
export const DEMAND_STATUS_MAP: Record<CustomDemandStatus, string> = {
  new: "待跟进",
  contacted: "已联系",
  measuring_scheduled: "已安排量尺",
  measuring_done: "量尺完成",
  quoted: "已报价",
  converted: "已转化",
  closed: "已关闭",
};

/**
 * 需求单状态对应颜色。
 */
export const DEMAND_STATUS_COLOR_MAP: Record<CustomDemandStatus, string> = {
  new: "#f0ad4e",
  contacted: "#5bc0de",
  measuring_scheduled: "#0275d8",
  measuring_done: "#9966cc",
  quoted: "#5cb85c",
  converted: "#ff9900",
  closed: "#999999",
};
