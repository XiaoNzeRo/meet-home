// 帖子相关类型定义

/**
 * 帖子列表项
 */
export interface PostItemInterface {
  id: number;
  userId: number;
  userNickname: string;
  userAvatar: string;
  title: string;
  content: string;
  imageUrls: string[];
  likeCount: number;
  commentCount: number;
  viewCount: number;
  status: number;
  isLiked: boolean;
  createTime: string;
}

/**
 * 帖子详情
 */
export interface PostDetailInterface {
  id: number;
  userId: number;
  userNickname: string;
  userAvatar: string;
  title: string;
  content: string;
  imageUrls: string[];
  likeCount: number;
  commentCount: number;
  viewCount: number;
  status: number;
  isLiked: boolean;
  isOwner: boolean;
  createTime: string;
}

/**
 * 发布帖子请求
 */
export interface PostPublishRequest {
  title?: string;
  content: string;
  imageUrls?: string[];
}

/**
 * 帖子查询条件
 */
export interface PostQueryParams {
  sortType?: 'time' | 'hot'; // 排序类型：time-按时间，hot-按热度
  userId?: number;
}

/**
 * 评论
 */
export interface CommentInterface {
  id: number;
  postId: number;
  userId: number;
  userNickname: string;
  userAvatar: string;
  parentId: number | null;
  replyToUserId: number | null;
  replyToUserNickname: string | null;
  content: string;
  likeCount: number;
  isLiked: boolean;
  isOwner: boolean;
  replies: CommentInterface[];
  createTime: string;
}

/**
 * 发布评论请求
 */
export interface CommentPublishRequest {
  postId: number;
  parentId?: number;
  replyToUserId?: number;
  content: string;
}

/**
 * 帖子状态选项
 */
export interface PostStatusOption {
  value: number;
  label: string;
}

/**
 * 举报记录查询条件
 */
export interface PostReportQueryParams {
  status?: number;
}

/**
 * 举报记录列表项
 */
export interface PostReportRecordItemInterface {
  id: number;
  postId: number;
  postTitle: string;
  reason: string;
  status: number;
  statusName: string;
  postStatus: number;
  postStatusName: string;
  handleRemark?: string;
  handleTime?: string;
  createTime: string;
}

/**
 * 举报记录详情
 */
export interface PostReportRecordDetailInterface {
  id: number;
  postId: number;
  postTitle: string;
  postContent: string;
  postImageUrls: string[];
  postStatus: number;
  postStatusName: string;
  reason: string;
  status: number;
  statusName: string;
  handleRemark?: string;
  handleTime?: string;
  createTime: string;
}

