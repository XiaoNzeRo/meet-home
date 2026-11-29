import { ReqPage } from '@/api/types'

export interface EnumOption {
  value: number
  label: string
}

export interface BillItem {
  id: number
  orderNo: string
  userId: string
  userPhone: string
  userNickname: string
  leaseAgreementId: number
  apartmentId: number
  apartmentName: string
  roomId: number
  roomNumber: string
  bizType: number
  amount: number
  status: number
  payChannel: number
  payTime?: string
  periodStartDate?: string
  periodEndDate?: string
  remark?: string
  createTime: string
}

export interface BillDetail extends BillItem {
  mockTradeNo?: string
}

export interface BillQuery extends ReqPage {
  orderNo?: string
  userPhone?: string
  userNickname?: string
  bizType?: number
  status?: number
  payChannel?: number
  leaseAgreementId?: number
  apartmentId?: number
  roomNumber?: string
  startTime?: string
  endTime?: string
}

export interface BillUpdateRequest {
  id: number
  amount: number
  periodStartDate?: string
  periodEndDate?: string
  remark?: string
}

export interface BillCreateRequest {
  apartmentId: number | string
  roomId: number | string
  leaseAgreementId: number | string
  userId: string
  bizType: number
  amount: number
  periodStartDate?: string
  periodEndDate?: string
  remark?: string
}

export interface BillTenantOption {
  leaseAgreementId: number | string
  userId: string
  tenantName: string
  tenantPhone: string
  status: number
  statusName: string
}
