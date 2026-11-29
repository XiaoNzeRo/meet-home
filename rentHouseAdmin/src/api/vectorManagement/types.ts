import { ReqPage } from '@/api/types'

/**
 * 通用枚举选项
 */
export interface VectorEnumOption {
  value: number | string
  label: string
  tagType?: string
}

/**
 * 房间向量管理查询参数
 */
export interface RoomVectorQuery extends ReqPage {
  provinceId?: number | string
  cityId?: number | string
  districtId?: number | string
  apartmentId?: number | string
  roomNumber?: string
  status?: number | string
}

/**
 * 房间向量管理列表项
 */
export interface RoomVectorItem {
  roomId: number | string
  roomNumber: string
  rent: number | string
  apartmentId: number | string
  apartmentName: string
  provinceName: string
  cityName: string
  districtName: string
  isRelease: number | string
  status: number | string
  chunkCount: number
  lastIndexTime: string
  lastError?: string
}

/**
 * 文档向量管理查询参数
 */
export interface VectorDocumentQuery extends ReqPage {
  documentName?: string
  status?: number | string
}

/**
 * 文档向量管理列表项
 */
export interface VectorDocumentItem {
  id: number | string
  documentName: string
  fileName: string
  fileUrl: string
  fileType: string
  fileSize: number
  status: number | string
  chunkCount: number
  lastIndexTime: string
  lastError?: string
  createTime: string
}

/**
 * 文档向量详情
 */
export interface VectorDocumentDetail extends VectorDocumentItem {
  vectorType: number | string
  fileHash: string
  updateTime: string
}
