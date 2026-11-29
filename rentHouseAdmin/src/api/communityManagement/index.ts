import http from '@/utils/http'
import { PageRes } from '@/api/types'
import {
  CommunityPostDetail,
  CommunityPostItem,
  CommunityPostQuery,
  EnumOption,
  PostReportDetail,
  PostReportHandleRequest,
  PostReportItem,
  PostReportQuery,
  PostStatusUpdateRequest,
} from '@/api/communityManagement/types'

/**
 * @description 获取帖子状态枚举
 */
export function getCommunityPostStatusOptions() {
  return http.get<EnumOption[]>(`/admin/community/post/status/options`)
}

/**
 * @description 获取举报状态枚举
 */
export function getCommunityReportStatusOptions() {
  return http.get<EnumOption[]>(`/admin/community/report/status/options`)
}

/**
 * @description 分页查询帖子列表
 */
export function getCommunityPostPage(params: CommunityPostQuery) {
  return http.get<PageRes<CommunityPostItem[]>>(`/admin/community/post/page`, {
    current: params.pageNum,
    size: params.pageSize,
    title: params.title,
    userNickname: params.userNickname,
    status: params.status,
    startTime: params.startTime,
    endTime: params.endTime,
  })
}

/**
 * @description 查询帖子详情
 */
export function getCommunityPostDetail(id: number | string) {
  return http.get<CommunityPostDetail>(`/admin/community/post/detail?id=${id}`)
}

/**
 * @description 更新帖子状态（封禁/启用）
 */
export function updateCommunityPostStatus(params: PostStatusUpdateRequest) {
  return http.post(`/admin/community/post/status/update`, params)
}

/**
 * @description 分页查询举报列表
 */
export function getCommunityPostReportPage(params: PostReportQuery) {
  return http.get<PageRes<PostReportItem[]>>(`/admin/community/report/page`, {
    current: params.pageNum,
    size: params.pageSize,
    status: params.status,
    postId: params.postId,
    postTitle: params.postTitle,
    reporterNickname: params.reporterNickname,
    reportedUserNickname: params.reportedUserNickname,
    startTime: params.startTime,
    endTime: params.endTime,
  })
}

/**
 * @description 查询举报详情
 */
export function getCommunityPostReportDetail(id: number | string) {
  return http.get<PostReportDetail>(`/admin/community/report/detail?id=${id}`)
}

/**
 * @description 处理举报
 */
export function handleCommunityPostReport(params: PostReportHandleRequest) {
  return http.post(`/admin/community/report/handle`, params)
}
