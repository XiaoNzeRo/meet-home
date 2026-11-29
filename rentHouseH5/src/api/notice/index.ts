import http from "@/utils/http";
import type { UserNoticeVo } from "./types";

export function getNoticeList(current: number, size: number) {
  return http.get<{
    records: UserNoticeVo[];
    total: number;
    size: number;
    current: number;
    pages: number;
  }>("/app/notice/page", {
    current,
    size
  });
}

/**
 * 标记指定通知为已读
 */
export function markNoticeRead(id: number) {
  return http.post(`/app/notice/read?id=${id}`);
}

