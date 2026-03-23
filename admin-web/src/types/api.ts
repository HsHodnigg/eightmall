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
