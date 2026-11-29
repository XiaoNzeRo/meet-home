import {
  AgreementSource,
  AgreementStatus,
  AppointmentStatus,
  RoomReleaseStatus,
} from '@/enums/constEnums'
import {
  ApartmentInterface,
  TermInfoInterface,
} from '@/api/apartmentManagement/types'
import { ReqPage } from '@/api/types'
//#region <预约看房>
// 预约信息
export interface AppointmentInfoInterface {
  id: number | string
  userId: number | string
  name: string
  phone: string
  apartmentId: number | string
  appointmentTime: string
  additionalInfo: string
  appointmentStatus: AppointmentStatus
  apartmentInfo: Omit<ApartmentInterface, 'totalRoomCount' | 'freeRoomCount'>
}
export interface AppointmentInfoListQueryInterface extends ReqPage {
  // 省份id
  provinceId?: number | string
  // 城市id
  cityId?: number | string
  // 区域id
  districtId?: number | string
  // 公寓id
  apartmentId?: number | string
  // 预约用户姓名
  name?: string
  // 预约用户手机号码
  phone?: string
}
//#endregion
//#region <报修管理>
export interface RepairOrderListQueryInterface extends ReqPage {
  // 省份id
  provinceId?: number | string
  // 城市id
  cityId?: number | string
  // 区域id
  districtId?: number | string
  // 公寓id
  apartmentId?: number | string
  // 房间号
  roomNumber?: number | string
  // 联系人姓名
  contactName?: string
  // 联系人电话
  contactPhone?: string
  // 工单状态
  status?: number | string
}

export interface RepairOrderInterface {
  id: number | string
  userId: number | string
  leaseAgreementId: number | string
  apartmentId: number | string
  apartmentName: string
  roomId: number | string
  roomNumber: string
  contactName: string
  contactPhone: string
  categoryId: number | string
  categoryName: string
  description: string
  preferredVisitTime?: string
  scheduledTime?: string
  status: number
  statusName?: string
  auditRemark?: string
  maintainerName?: string
  maintainerPhone?: string
  finishTime?: string
  acceptTime?: string
  createTime?: string
}

export interface RepairOrderDetailInterface extends RepairOrderInterface {
  imageUrls: string[]
}

export interface RepairStatusOption {
  value: number
  label: string
}

export interface RepairCategoryTree {
  id: number
  name: string
  children?: RepairCategoryTree[]
}

// 报修类别管理端树结构（包含父级、排序、启用状态）
export interface RepairCategoryManageTree {
  id: number | string
  parentId: number | string
  name: string
  sort: number
  isEnabled: number
  children?: RepairCategoryManageTree[]
}

// 报修类别新增/编辑参数
export interface RepairCategorySaveOrUpdateParams {
  id?: number | string
  parentId: number | string
  name: string
  sort: number
  isEnabled: number
}

export interface RepairAuditParams {
  id: number | string
  approved: boolean
  auditRemark?: string
}

export interface RepairScheduleParams {
  id: number | string
  scheduledTime: string
  maintainerName: string
  maintainerPhone: string
}
//#endregion
//#region <租约管理>
export interface AgreementInfoListQueryInterface extends ReqPage {
  // 省份id
  provinceId?: number | string
  // 城市id
  cityId?: number | string
  // 区域id
  districtId?: number | string
  // 公寓id
  apartmentId?: number | string
  // 房间 号
  roomNumber?: number | string
  // 预约用户姓名
  name?: string
  // 预约用户手机号码
  phone?: string
}
// 租约信息
export interface AgreementInfoInterface extends AgreementInterface {
  apartmentInfo: Omit<ApartmentInterface, 'totalRoomCount' | 'freeRoomCount'>
  roomInfo: RoomInfoInterface
  paymentTypeInfo: PaymentTypeInterface
  leaseTerm: LeaseTermInterface
}
export interface AgreementInterface {
  id: number | string
  phone: string
  name: string
  identificationNumber: string
  apartmentId: number | string
  roomId: number | string
  leaseStartDate: string
  leaseEndDate: string
  leaseTermId: number | string
  rent: number
  deposit: number
  paymentTypeId: number | string
  status: AgreementStatus
  sourceType: AgreementSource
  additionalInfo: string
}
export interface RoomInfoInterface {
  id: number | string
  roomNumber: number | string
  rent: number | string
  apartmentId: number | string
  isRelease: RoomReleaseStatus
}
export interface PaymentTypeInterface {
  id: number | string
  name: string
  payMonthCount: number | string
  additionalInfo: string
}
export type LeaseTermInterface = TermInfoInterface

/**
 * 新增/编辑租约时，房间对应的可选项
 * - 支付方式、租期必须来自房间的配置
 */
export interface RoomAgreementOptionsInterface {
  paymentTypeList: PaymentTypeInterface[]
  leaseTermList: LeaseTermInterface[]
}
//#endregion
