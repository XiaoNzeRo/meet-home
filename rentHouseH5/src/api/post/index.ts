import http from "@/utils/http";
import type {
  PostItemInterface,
  PostDetailInterface,
  PostPublishRequest,
  PostQueryParams,
  CommentInterface,
  CommentPublishRequest,
  PostStatusOption,
  PostReportQueryParams,
  PostReportRecordItemInterface,
  PostReportRecordDetailInterface
} from "./types";

/**
 * 分页查询帖子列表
 */
export function getPostList(
  current: number,
  size: number,
  params?: PostQueryParams
) {
  return http.get<{
    records: PostItemInterface[];
    total: number;
    size: number;
    current: number;
    pages: number;
  }>("/app/post/page", {
    current,
    size,
    ...params
  });
}

/**
 * 获取帖子详情
 */
export function getPostDetail(id: number) {
  return http.get<PostDetailInterface>(`/app/post/detail/${id}`);
}

/**
 * 发布帖子
 */
export function publishPost(data: PostPublishRequest) {
  return http.post<number>("/app/post/publish", data);
}

/**
 * 删除帖子
 */
export function deletePost(id: number) {
  return http.delete<void>(`/app/post/delete/${id}`);
}

/**
 * 点赞/取消点赞帖子
 */
export function toggleLikePost(id: number) {
  return http.post<boolean>(`/app/post/like/${id}`);
}

/**
 * 获取评论列表
 */
export function getCommentList(postId: number) {
  return http.get<CommentInterface[]>(`/app/comment/list/${postId}`);
}

/**
 * 发布评论
 */
export function publishComment(data: CommentPublishRequest) {
  return http.post<number>("/app/comment/publish", data);
}

/**
 * 删除评论
 */
export function deleteComment(id: number) {
  return http.delete<void>(`/app/comment/delete/${id}`);
}

/**
 * 点赞/取消点赞评论
 */
export function toggleLikeComment(id: number) {
  return http.post<boolean>(`/app/comment/like/${id}`);
}

/**
 * 举报帖子
 */
export function reportPost(id: number, reason: string) {
  return http.post<void>(`/app/post/report/${id}`, { reason });
}

/**
 * 获取帖子状态选项
 */
export function getPostStatusOptions() {
  return http.get<PostStatusOption[]>(`/app/post/status/options`);
}

/**
 * 分页查询我的举报记录
 */
export function getMyPostReportPage(
  current: number,
  size: number,
  params?: PostReportQueryParams
) {
  return http.get<{
    records: PostReportRecordItemInterface[];
    total: number;
    size: number;
    current: number;
    pages: number;
  }>(`/app/post/report/page`, {
    current,
    size,
    ...params
  });
}

/**
 * 查询我的举报记录详情
 */
export function getMyPostReportDetail(id: number) {
  return http.get<PostReportRecordDetailInterface>(`/app/post/report/detail/${id}`);
}

