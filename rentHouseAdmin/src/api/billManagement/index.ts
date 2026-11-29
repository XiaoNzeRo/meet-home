import http from '@/utils/http'
import { PageRes } from '@/api/types'
import {
  BillCreateRequest,
  BillDetail,
  BillItem,
  BillQuery,
  BillTenantOption,
  BillUpdateRequest,
  EnumOption,
} from '@/api/billManagement/types'

/**
 * @description 获取支付业务类型枚举
 */
export function getPayBizTypeOptions() {
  return http.get<EnumOption[]>(`/admin/payment/bizType/options`)
}

/**
 * @description 获取支付订单状态枚举
 */
export function getPayOrderStatusOptions() {
  return http.get<EnumOption[]>(`/admin/payment/orderStatus/options`)
}

/**
 * @description 获取支付渠道枚举
 */
export function getPayChannelOptions() {
  return http.get<EnumOption[]>(`/admin/payment/payChannel/options`)
}

/**
 * @description 分页查询账单列表
 */
export function getBillPage(params: BillQuery) {
  return http.get<PageRes<BillItem[]>>(`/admin/bill/page`, {
    current: params.pageNum,
    size: params.pageSize,
    orderNo: params.orderNo,
    userPhone: params.userPhone,
    userNickname: params.userNickname,
    bizType: params.bizType,
    status: params.status,
    payChannel: params.payChannel,
    leaseAgreementId: params.leaseAgreementId,
    apartmentId: params.apartmentId,
    roomNumber: params.roomNumber,
    startTime: params.startTime,
    endTime: params.endTime,
  })
}

/**
 * @description 查询账单详情
 */
export function getBillDetail(id: number | string) {
  return http.get<BillDetail>(`/admin/bill/detail?id=${id}`)
}

/**
 * @description 更新待支付账单
 */
export function updatePendingBill(params: BillUpdateRequest) {
  return http.post(`/admin/bill/updatePending`, params)
}

/**
 * @description 新增待支付账单
 */
export function createPendingBill(params: BillCreateRequest) {
  return http.post(`/admin/bill/createPending`, params)
}

/**
 * @description 查询房间下可选租客（租约）
 */
export function getBillTenantOptionsByRoomId(roomId: number | string) {
  return http.get<BillTenantOption[]>(`/admin/bill/tenantOptionsByRoomId?roomId=${roomId}`)
}
