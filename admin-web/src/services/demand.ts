import { request } from "@/services/request";
import type {
  AddFollowRecordRequest,
  CustomDemand,
  CustomDemandListParams,
  PageResponse,
  UpdateDemandStatusRequest,
} from "@/types/api";

/**
 * 获取需求单列表
 */
export function getDemandList(params: CustomDemandListParams = {}) {
  return request.get<any, PageResponse<CustomDemand>>("/admin/custom-demands", { params });
}

/**
 * 获取需求单详情
 */
export function getDemandDetail(id: number) {
  return request.get<any, CustomDemand>(`/admin/custom-demands/${id}`);
}

/**
 * 更新需求单状态
 */
export function updateDemandStatus(id: number, data: UpdateDemandStatusRequest) {
  return request.patch<any, CustomDemand>(`/admin/custom-demands/${id}/status`, data);
}

/**
 * 添加跟进记录
 */
export function addFollowRecord(id: number, data: AddFollowRecordRequest) {
  return request.post<any, CustomDemand>(`/admin/custom-demands/${id}/follow-record`, data);
}
