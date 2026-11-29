// AI聊天相关类型定义
import type { RoomInterface } from "@/api/search/types";

/**
 * AI聊天请求参数
 */
export interface AiChatRequestVo {
  memoryId?: string;
  message?: string;
  /**
   * 图片 Base64（可带 data:image/...;base64, 前缀）
   */
  imageBase64?: string;
  /**
   * 图片 MIME 类型（可选，默认 image/jpeg）
   */
  imageMimeType?: string;
  /**
   * 图片原始文件名（repair 场景必填）
   */
  imageFilename?: string;
  /**
   * 业务场景标识：rent/repair
   */
  scene?: string;
}

// AI 推荐房源卡片最小字段
export interface AiRoomCard
  extends Pick<RoomInterface, "id" | "roomNumber" | "rent" | "isRelease"> {
  graphVoList?: RoomInterface["graphVoList"];
  labelInfoList?: RoomInterface["labelInfoList"];
  apartmentInfo?: Pick<
    RoomInterface["apartmentInfo"],
    "name" | "provinceName" | "cityName" | "districtName"
  >;
}

/**
 * AI 报修类别建议
 */
export interface RepairCategorySuggestion {
  success: boolean;
  categoryId?: number;
  parentId?: number;
  parentName?: string;
  categoryName?: string;
  fullName?: string;
  reason?: string;
  confidence?: number;
  message?: string;
}

/**
 * 报修图片识别请求参数
 */
export interface RepairImageSuggestRequest {
  imageBase64: string;
  imageMimeType?: string;
}
