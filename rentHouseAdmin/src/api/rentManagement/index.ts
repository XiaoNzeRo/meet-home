import http from '@/utils/http'
import {
  AgreementInfoInterface,
  AgreementInfoListQueryInterface,
  AgreementInterface,
  AppointmentInfoInterface,
  AppointmentInfoListQueryInterface,
  RepairAuditParams,
  RepairCategoryManageTree,
  RepairCategoryTree,
  RepairOrderDetailInterface,
  RepairOrderInterface,
  RepairOrderListQueryInterface,
  RepairScheduleParams,
  RepairCategorySaveOrUpdateParams,
  RepairStatusOption,
  RoomAgreementOptionsInterface,
  RoomInfoInterface,
} from '@/api/rentManagement/types'
import { PageRes } from '@/api/types'
import { AgreementStatus, AppointmentStatus } from '@/enums/constEnums'
//#region <预约看房>
/**
 * @description 分页查询预约信息
 * @param params
 */
export function getAppointmentInfoList(
  params: AppointmentInfoListQueryInterface,
) {
  return http.get<PageRes<AppointmentInfoInterface[]>>(
    `/admin/appointment/page`,
    {
      current: params.pageNum,
      size: params.pageSize,
      provinceId: params.provinceId,
      cityId: params.cityId,
      districtId: params.districtId,
      apartmentId: params.apartmentId,
      name: params.name,
      phone: params.phone,
    },
  )
}
/**
 * @description 根据id更新预约状态
 * @param id
 * @param status
 */
export function updateAppointmentStatusById(
  id: number | string,
  status: AppointmentStatus,
) {
  return http.post(
    `/admin/appointment/updateStatusById?id=${id}&status=${status}`,
  )
}
//#endregion
//#region <报修管理>
/**
 * @description 分页查询报修工单
 * @param params
 */
export function getRepairOrderList(params: RepairOrderListQueryInterface) {
  return http.get<PageRes<RepairOrderInterface[]>>(`/admin/repair/page`, {
    current: params.pageNum,
    size: params.pageSize,
    provinceId: params.provinceId,
    cityId: params.cityId,
    districtId: params.districtId,
    apartmentId: params.apartmentId,
    roomNumber: params.roomNumber,
    contactName: params.contactName,
    contactPhone: params.contactPhone,
    status: params.status,
  })
}

/**
 * @description 获取报修详情
 * @param id
 */
export function getRepairDetail(id: number | string) {
  return http.get<RepairOrderDetailInterface>(`/admin/repair/detail?id=${id}`)
}

/**
 * @description 审核报修工单
 * @param data
 */
export function auditRepairOrder(data: RepairAuditParams) {
  return http.post(`/admin/repair/audit`, data)
}

/**
 * @description 预约上门时间
 * @param data
 */
export function scheduleRepairOrder(data: RepairScheduleParams) {
  return http.post(`/admin/repair/schedule`, data)
}

/**
 * @description 标记维修完成
 * @param id
 */
export function finishRepairOrder(id: number | string) {
  return http.post(`/admin/repair/finish?id=${id}`)
}

/**
 * @description 获取报修状态选项
 */
export function getRepairStatusOptions() {
  return http.get<RepairStatusOption[]>(`/admin/repair/status/options`)
}

/**
 * @description 获取报修类别树
 */
export function getRepairCategoryTree() {
  return http.get<RepairCategoryTree[]>(`/admin/repair/category/tree`)
}

/**
 * @description 获取报修类别管理树（包含禁用项）
 */
export function getRepairCategoryManageTree() {
  return http.get<RepairCategoryManageTree[]>(`/admin/repair/category/treeAll`)
}

/**
 * @description 新增/编辑报修类别
 * @param data
 */
export function saveOrUpdateRepairCategory(
  data: RepairCategorySaveOrUpdateParams,
) {
  return http.post(`/admin/repair/category/saveOrUpdate`, data)
}

/**
 * @description 删除报修类别
 * @param id
 */
export function removeRepairCategoryById(id: number | string) {
  return http.delete(`/admin/repair/category/removeById?id=${id}`)
}
//#endregion
//#region <租赁管理>
/**
 * @description 分页查询租约信息
 * @param params
 */
export function getAgreementInfoList(params: AgreementInfoListQueryInterface) {
  return http.get<PageRes<AgreementInfoInterface[]>>(`/admin/agreement/page`, {
    current: params.pageNum,
    size: params.pageSize,
    provinceId: params.provinceId,
    cityId: params.cityId,
    districtId: params.districtId,
    apartmentId: params.apartmentId,
    roomNumber: params.roomNumber,
    name: params.name,
    phone: params.phone,
  })
}
/**
 * @description 根据公寓id查询房间列表
 * @param apartmentId
 */
export function getRoomListByApartmentId(apartmentId: number | string) {
  return http.get<RoomInfoInterface[]>(
    `/admin/room/listBasicByApartmentId?id=${apartmentId}`,
  )
}

/**
 * @description 根据房间id查询租约可选项（支付方式、可选租期）
 * @param roomId
 */
export function getAgreementOptionsByRoomId(roomId: number | string) {
  return http.get<RoomAgreementOptionsInterface>(
    `/admin/room/agreementOptionsByRoomId?id=${roomId}`,
  )
}
/**
 * @description 根据id查询租约信息
 * @param id
 */
export function getAgreementInfoById(id: number | string) {
  return http.get<AgreementInfoInterface>(`/admin/agreement?id=${id}`)
}
/**
 * @description 保存或修改租约信息
 * @param data
 */
export function saveOrUpdateAgreementInfo(data: AgreementInterface) {
  return http.post(`/admin/agreement/saveOrUpdate`, data)
}
/**
 * @description 根据id删除租约信息
 * @param id
 */
export function deleteAgreementInfoById(id: number | string) {
  return http.delete(`/admin/agreement/removeById?id=${id}`)
}
/**
 * @description 根据id更新租约状态
 * @param id
 * @param status
 */
export function updateAgreementStatusById({
  id,
  status,
}: {
  id: number | string
  status: AgreementStatus
}) {
  return http.post(
    `/admin/agreement/updateStatusById?id=${id}&status=${status}`,
  )
}

/**
 * @description 根据 id 确认续约（生成续约账单并置为待付款）
 * @param id
 */
export function confirmRenewal({
  id,
}: {
  id: number | string
}) {
  return http.post(
    `/admin/agreement/confirmRenewal?id=${id}`,
  )
}

//#endregion
