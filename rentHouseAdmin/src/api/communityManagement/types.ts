import { ReqPage } from '@/api/types'

export interface EnumOption {
  value: number
  label: string
}

export interface CommunityPostItem {
  id: number
  userId: number
  userNickname: string
  userAvatar: string
  title: string
  content: string
  likeCount: number
  commentCount: number
  viewCount: number
  status: number
  createTime: string
}

export interface CommunityPostDetail {
  id: number
  userId: number
  userNickname: string
  userAvatar: string
  title: string
  content: string
  imageUrls: string[]
  likeCount: number
  commentCount: number
  viewCount: number
  status: number
  createTime: string
}

export interface CommunityPostQuery extends ReqPage {
  title?: string
  userNickname?: string
  status?: number
  startTime?: string
  endTime?: string
}

export interface PostStatusUpdateRequest {
  postId: number
  status: number
}

export interface PostReportItem {
  id: number
  postId: number
  postTitle: string
  reporterId: number
  reporterNickname: string
  reporterAvatar: string
  reportedUserId: number
  reportedUserNickname: string
  reportedUserAvatar: string
  reason: string
  status: number
  createTime: string
}

export interface PostReportDetail {
  id: number
  postId: number
  postTitle: string
  postContent: string
  postImageUrls: string[]
  postStatus: number
  reporterId: number
  reporterNickname: string
  reporterAvatar: string
  reportedUserId: number
  reportedUserNickname: string
  reportedUserAvatar: string
  reason: string
  status: number
  handleUserId?: number
  handleRemark?: string
  handleTime?: string
  createTime: string
}

export interface PostReportQuery extends ReqPage {
  status?: number
  postId?: number
  postTitle?: string
  reporterNickname?: string
  reportedUserNickname?: string
  startTime?: string
  endTime?: string
}

export interface PostReportHandleRequest {
  id: number
  approved: boolean
  handleRemark: string
}
