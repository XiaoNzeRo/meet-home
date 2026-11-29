import http from '@/utils/http'
import { PageRes } from '@/api/types'
import {
  RoomVectorItem,
  RoomVectorQuery,
  VectorDocumentDetail,
  VectorDocumentItem,
  VectorDocumentQuery,
  VectorEnumOption,
} from '@/api/vectorManagement/types'

// * 上传基础路径
export const BASE_URL = import.meta.env.PROD
  ? import.meta.env.VITE_APP_BASE_URL
  : ''

// * 文档上传地址
export const UPLOAD_VECTOR_DOCUMENT_URL = `${BASE_URL}/admin/vector/document/upload`

// * 文档替换地址
export const getReplaceVectorDocumentUrl = (id: number | string) =>
  `${BASE_URL}/admin/vector/document/replaceFile?id=${id}`

/**
 * @description 获取向量类型枚举
 */
export function getVectorTypeOptions() {
  return http.get<VectorEnumOption[]>(`/admin/vector/type/list`)
}

/**
 * @description 获取向量索引状态枚举
 */
export function getVectorStatusOptions() {
  return http.get<VectorEnumOption[]>(`/admin/vector/status/list`)
}

/**
 * @description 分页查询房间向量管理列表
 */
export function getRoomVectorPage(params: RoomVectorQuery) {
  return http.get<PageRes<RoomVectorItem[]>>(`/admin/vector/room/page`, {
    current: params.pageNum,
    size: params.pageSize,
    provinceId: params.provinceId,
    cityId: params.cityId,
    districtId: params.districtId,
    apartmentId: params.apartmentId,
    roomNumber: params.roomNumber,
    status: params.status,
  })
}

/**
 * @description 重建房间向量
 */
export function rebuildRoomVectorById(id: number | string) {
  return http.post(`/admin/vector/room/rebuildByRoomId?id=${id}`)
}

/**
 * @description 删除房间向量
 */
export function removeRoomVectorById(id: number | string) {
  return http.delete(`/admin/vector/room/removeByRoomId?id=${id}`)
}

/**
 * @description 重建全部房间向量
 */
export function rebuildAllRoomVectors() {
  return http.post(`/admin/vector/room/rebuildAll`)
}

/**
 * @description 删除所有房间向量
 */
export function removeAllRoomVectors() {
  return http.delete(`/admin/vector/room/removeAll`)
}

/**
 * @description 分页查询文档向量列表
 */
export function getVectorDocumentPage(params: VectorDocumentQuery) {
  return http.get<PageRes<VectorDocumentItem[]>>(`/admin/vector/document/page`, {
    current: params.pageNum,
    size: params.pageSize,
    documentName: params.documentName,
    status: params.status,
  })
}

/**
 * @description 获取文档向量详情
 */
export function getVectorDocumentDetail(id: number | string) {
  return http.get<VectorDocumentDetail>(`/admin/vector/document/detail?id=${id}`)
}

/**
 * @description 重建文档向量
 */
export function rebuildVectorDocumentById(id: number | string) {
  return http.post(`/admin/vector/document/rebuildById?id=${id}`)
}

/**
 * @description 删除文档向量
 */
export function removeVectorDocumentById(id: number | string) {
  return http.delete(`/admin/vector/document/removeById?id=${id}`)
}
