import http from "@/utils/http";
import { getToken } from "@/utils/token";
import type {
  AiChatRequestVo,
  AiRoomCard,
  RepairCategorySuggestion,
  RepairImageSuggestRequest
} from "./types";

/**
 * @description 获取对话的memoryId
 */
export function getMemoryId() {
  return http.get<string>("/app/ai/memoryId");
}

/**
 * @description AI智能助手聊天 - 流式响应
 * @param params 聊天请求参数
 * @param onMessage 接收消息的回调函数，每次接收到新文本片段时调用
 * @returns 返回一个对象，包含取消函数和完成Promise
 */
export function aiChatStream(
  params: AiChatRequestVo,
  onMessage: (text: string) => void
): Promise<{ abort: () => void; complete: Promise<void> }> {
  return new Promise((resolve, reject) => {
    // 在开发环境下使用相对路径，通过 Vite 代理转发
    // 在生产环境下使用完整的 baseURL
    const baseURL = import.meta.env.PROD
      ? import.meta.env.VITE_APP_BASE_URL
      : "";
    // 确保 URL 正确拼接
    const url = baseURL ? `${baseURL}/app/ai/chat` : "/app/ai/chat";
    const token = getToken();

    const controller = new AbortController();
    let completeResolver: (() => void) | null = null;
    const completePromise = new Promise<void>((resolveComplete) => {
      completeResolver = resolveComplete;
    });

    fetch(url, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "access-token": token || ""
      },
      body: JSON.stringify(params),
      signal: controller.signal
    })
      .then(async (response) => {
        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }

        const reader = response.body?.getReader();
        if (!reader) {
          throw new Error("无法读取响应流");
        }

        const decoder = new TextDecoder("utf-8");

        // 提供一个取消函数和完成Promise
        resolve({
          abort: () => {
            controller.abort();
            reader.cancel();
          },
          complete: completePromise
        });

        try {
          while (true) {
            const { done, value } = await reader.read();

            if (done) {
              break;
            }

            // 解码接收到的数据
            const chunk = decoder.decode(value, { stream: true });

            // 直接传递接收到的文本片段，不累积到 buffer
            // 这样可以避免重复发送
            if (chunk) {
              onMessage(chunk);
            }
          }
        } finally {
          // 流式接收完成
          if (completeResolver) {
            completeResolver();
          }
        }
      })
      .catch((error) => {
        if (error.name !== "AbortError") {
          if (completeResolver) {
            completeResolver();
          }
          reject(error);
        }
      });
  });
}

export interface AiChatStreamV2Handlers {
  onDelta: (text: string) => void;
  onRoomCards?: (rooms: AiRoomCard[]) => void;
  onRepairCategorySuggestion?: (data: RepairCategorySuggestion) => void;
  onDone?: () => void;
}

/**
 * @description 报修图片识别类别（仅图像模型）
 * @param params 图片识别参数
 */
export function aiRepairImageSuggest(params: RepairImageSuggestRequest) {
  return http.post<RepairCategorySuggestion>(`/app/ai/repair/imageSuggest`, params);
}

/**
 * @description AI智能助手聊天 - NDJSON 事件流
 * @param params 聊天请求参数
 * @param handlers 事件处理器
 * @returns 返回一个对象，包含取消函数和完成Promise
 */
export function aiChatStreamV2(
  params: AiChatRequestVo,
  handlers: AiChatStreamV2Handlers
): Promise<{ abort: () => void; complete: Promise<void> }> {
  return new Promise((resolve, reject) => {
    const baseURL = import.meta.env.PROD
      ? import.meta.env.VITE_APP_BASE_URL
      : "";
    const url = baseURL ? `${baseURL}/app/ai/chatV2` : "/app/ai/chatV2";
    const token = getToken();

    const controller = new AbortController();
    let completeResolver: (() => void) | null = null;
    const completePromise = new Promise<void>((resolveComplete) => {
      completeResolver = resolveComplete;
    });

    fetch(url, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "access-token": token || ""
      },
      body: JSON.stringify(params),
      signal: controller.signal
    })
      .then(async (response) => {
        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }

        const reader = response.body?.getReader();
        if (!reader) {
          throw new Error("无法读取响应流");
        }

        const decoder = new TextDecoder("utf-8");
        let buffer = "";

        resolve({
          abort: () => {
            controller.abort();
            reader.cancel();
          },
          complete: completePromise
        });

        try {
          while (true) {
            const { done, value } = await reader.read();
            if (done) break;

            buffer += decoder.decode(value, { stream: true });
            const lines = buffer.split("\n");
            buffer = lines.pop() || "";

            for (const line of lines) {
              const trimmed = line.trim();
              if (!trimmed) continue;
              try {
                const event = JSON.parse(trimmed) as {
                  type?: string;
                  content?: string;
                  rooms?: AiRoomCard[];
                  data?: RepairCategorySuggestion;
                };
                if (event.type === "delta" && event.content) {
                  handlers.onDelta(event.content);
                } else if (event.type === "room_cards" && event.rooms) {
                  handlers.onRoomCards?.(event.rooms);
                } else if (
                  event.type === "repair_category_suggestion" &&
                  event.data
                ) {
                  handlers.onRepairCategorySuggestion?.(event.data);
                } else if (event.type === "done") {
                  handlers.onDone?.();
                }
              } catch (e) {
                console.error("解析AI流事件失败", e);
              }
            }
          }
        } finally {
          if (buffer.trim()) {
            try {
              const event = JSON.parse(buffer) as {
                type?: string;
                content?: string;
                rooms?: AiRoomCard[];
                data?: RepairCategorySuggestion;
              };
              if (event.type === "delta" && event.content) {
                handlers.onDelta(event.content);
              } else if (event.type === "room_cards" && event.rooms) {
                handlers.onRoomCards?.(event.rooms);
              } else if (
                event.type === "repair_category_suggestion" &&
                event.data
              ) {
                handlers.onRepairCategorySuggestion?.(event.data);
              } else if (event.type === "done") {
                handlers.onDone?.();
              }
            } catch (e) {
              console.error("解析AI流事件失败", e);
            }
          }
          if (completeResolver) {
            completeResolver();
          }
        }
      })
      .catch((error) => {
        if (error.name !== "AbortError") {
          if (completeResolver) {
            completeResolver();
          }
          reject(error);
        }
      });
  });
}
