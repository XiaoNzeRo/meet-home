import http from "@/utils/http";
import type {
  RepairApplyParams,
  RepairCategoryTree,
  RepairLeaseOption,
  RepairOrderDetail,
  RepairOrderItem,
  RepairStatusOption
} from "@/api/repair/types";

/**
 * @description 获取报修类别树
 */
export function getRepairCategoryTree() {
  return http.get<RepairCategoryTree[]>(`/app/repair/category/tree`);
}

/**
 * @description 获取报修可选租约
 */
export function getRepairLeaseOptions() {
  return http.get<RepairLeaseOption[]>(`/app/repair/leaseOptions`);
}

/**
 * @description 获取报修状态选项
 */
export function getRepairStatusOptions() {
  return http.get<RepairStatusOption[]>(`/app/repair/status/options`);
}

/**
 * @description 提交报修申请
 * @param data 报修参数
 */
export function applyRepair(data: RepairApplyParams) {
  return http.post(`/app/repair/apply`, data);
}

/**
 * @description 获取我的报修列表
 */
export function getRepairList() {
  return http.get<RepairOrderItem[]>(`/app/repair/listItem`);
}

/**
 * @description 获取报修详情
 * @param id 工单id
 */
export function getRepairDetail(id: number | string) {
  return http.get<RepairOrderDetail>(`/app/repair/detail?id=${id}`);
}

/**
 * @description 取消报修
 * @param id 工单id
 */
export function cancelRepair(id: number | string) {
  return http.post(`/app/repair/cancel?id=${id}`);
}

/**
 * @description 确认验收
 * @param id 工单id
 */
export function acceptRepair(id: number | string) {
  return http.post(`/app/repair/accept?id=${id}`);
}
