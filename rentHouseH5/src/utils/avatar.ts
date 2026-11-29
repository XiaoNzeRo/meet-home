import defaultAvatarImg from "@/assets/icon_default.png";
import robotAvatarImg from "@/assets/icon_robot.svg";

/**
 * 获取用户头像URL，如果不存在则返回默认头像
 * @param avatarUrl 用户头像URL
 * @returns 头像URL
 */
export function getAvatarUrl(avatarUrl?: string | null): string {
  if (avatarUrl && avatarUrl.trim()) {
    return avatarUrl;
  }
  // 使用默认头像
  return defaultAvatarImg;
}

/**
 * AI机器人头像URL
 */
export const AI_AVATAR_URL = robotAvatarImg;

