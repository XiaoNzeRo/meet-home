export interface UserNoticeVo {
  id: number;
  type: string;
  title: string;
  content: string;
  targetId: number;
  postId?: number;
  isRead: boolean;
  createTime: string;
  senderId: number;
  senderNickname: string;
  senderAvatarUrl: string;
  /**
   * 系统通知展开状态（仅前端使用）
   */
  isExpanded?: boolean;
}

