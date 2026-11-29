<template>
  <div class="main-container bg-gray-50 min-h-screen">
    <!-- 搜索栏区域 -->
    <div class="sticky top-0 z-50 bg-white/80 backdrop-blur-md border-b border-gray-100">
      <SearchBar :confirm-callback="confirmCallback"></SearchBar>
    </div>

    <PullDownRefreshContainer
      :request="getRoomListHandler"
      ref="pullDownRefreshContainerRef"
      class="refresh-container"
    >
      <div class="p-4 space-y-4">
        <!-- 房源列表 -->
        <template v-if="roomList?.length">
          <transition-group name="list" tag="div" class="space-y-4">
            <RoomCard
              v-for="item in roomList"
              :key="item.id"
              :data="item"
              class="transform transition-all duration-300 hover:-translate-y-1 hover:shadow-lg"
            ></RoomCard>
          </transition-group>
        </template>
        <!-- 空状态 -->
        <div v-else class="flex flex-col items-center justify-center py-20 text-gray-400">
          <div class="w-32 h-32 bg-gray-100 rounded-full flex items-center justify-center mb-6">
            <van-icon name="search" size="48" class="text-gray-300" />
          </div>
          <span class="text-base font-medium text-gray-500">暂无符合条件的房源</span>
          <p class="text-xs text-gray-400 mt-2">试试调整搜索条件或问问 AI 助手</p>
        </div>
      </div>
    </PullDownRefreshContainer>

    <!-- AI智能助手悬浮按钮 -->
    <div class="fixed right-5 bottom-24 z-40 group cursor-pointer" @click="showChatWindow = true">
      <!-- 脉冲动画背景 -->
      <div class="absolute inset-0 bg-blue-500 rounded-full opacity-20 group-hover:scale-125 transition-transform duration-700 animate-ping"></div>
      <div class="absolute inset-0 bg-blue-500 rounded-full opacity-20 group-hover:scale-110 transition-transform duration-500"></div>
      
      <!-- 主按钮 -->
      <div class="relative w-14 h-14 bg-gradient-to-br from-blue-500 to-blue-600 rounded-full flex items-center justify-center shadow-lg shadow-blue-500/40 transition-transform duration-200 group-active:scale-95">
        <van-icon name="smile-comment-o" size="28px" color="#fff" />
        <!-- 状态点 -->
        <span class="absolute top-0 right-0 w-3 h-3 bg-green-400 border-2 border-white rounded-full"></span>
      </div>
      
      <!-- 提示气泡 -->
      <div class="absolute right-full mr-3 top-1/2 -translate-y-1/2 bg-white px-3 py-1.5 rounded-xl shadow-md whitespace-nowrap opacity-0 group-hover:opacity-100 transition-opacity duration-300 pointer-events-none">
        <span class="text-xs font-medium text-gray-700">AI 帮您找房</span>
        <!-- 三角箭头 -->
        <div class="absolute right-[-4px] top-1/2 -translate-y-1/2 w-2 h-2 bg-white rotate-45"></div>
      </div>
    </div>

    <!-- AI聊天窗口 -->
    <van-popup
      v-model:show="showChatWindow"
      position="bottom"
      :style="{ height: '85%' }"
      round
      closeable
      close-icon-position="top-right"
      @close="handleCloseChat"
      class="!bg-gray-50 !rounded-t-3xl overflow-hidden"
    >
      <div class="flex flex-col h-full bg-gray-50">
        <!-- 聊天头部 -->
        <div class="flex items-center px-5 py-4 bg-white/80 backdrop-blur-md border-b border-gray-100 sticky top-0 z-10">
          <div class="relative">
            <van-image :src="AI_AVATAR_URL" round width="40px" height="40px" class="border border-gray-100" />
            <span class="absolute bottom-0 right-0 w-2.5 h-2.5 bg-green-500 border-2 border-white rounded-full"></span>
          </div>
          <div class="ml-3">
            <h3 class="text-base font-bold text-gray-800 m-0">AI 智能助手</h3>
            <p class="text-xs text-blue-500 font-medium m-0 mt-0.5">在线为您服务中...</p>
          </div>
        </div>

        <!-- 聊天消息区 -->
        <div class="flex-1 overflow-y-auto px-4 py-6 space-y-6 scroll-smooth" ref="messagesContainerRef">
          <!-- 空状态 -->
          <div v-if="chatMessages.length === 0 && !isLoading" class="flex flex-col items-center justify-center h-full opacity-60">
            <div class="w-20 h-20 bg-blue-50 rounded-full flex items-center justify-center mb-4">
              <van-icon name="chat-o" size="32" class="text-blue-300" />
            </div>
            <p class="text-sm text-gray-400">开始与AI智能助手对话吧～</p>
            <div class="mt-6 flex flex-wrap justify-center gap-2 max-w-[80%]">
              <span class="px-3 py-1.5 bg-white border border-gray-100 rounded-full text-xs text-gray-500 cursor-pointer hover:bg-blue-50 hover:text-blue-500 transition-colors" @click="quickAsk('帮我找一室一厅')">帮我找一室一厅</span>
              <span class="px-3 py-1.5 bg-white border border-gray-100 rounded-full text-xs text-gray-500 cursor-pointer hover:bg-blue-50 hover:text-blue-500 transition-colors" @click="quickAsk('预算2000以内的房子')">预算2000以内的房子</span>
            </div>
          </div>
          
          <!-- 消息列表 -->
          <template v-for="(msg, index) in chatMessages" :key="index">
            <div :class="['flex gap-3 max-w-full', msg.type === 'user' ? 'flex-row-reverse' : '']">
              <!-- 头像 -->
              <van-image
                :src="msg.type === 'assistant' ? AI_AVATAR_URL : getAvatarUrl(userStore.userInfo?.avatarUrl)"
                round
                width="36px"
                height="36px"
                fit="cover"
                class="flex-shrink-0 shadow-sm border border-gray-100 bg-white mt-1"
              />
              
              <!-- 消息内容 -->
              <div class="flex flex-col max-w-[75%]">
                <div
                  v-if="msg.type === 'assistant' && msg.repairSuggestion"
                  class="mb-2 text-xs text-blue-600 bg-blue-50 px-3 py-1.5 rounded-lg"
                >
                  <span v-if="msg.repairSuggestion.success">
                    系统建议：{{ msg.repairSuggestion.fullName || "请手动选择类别" }}
                  </span>
                  <span v-else>
                    识别提示：{{ msg.repairSuggestion.message || "请补充描述后重试" }}
                  </span>
                </div>
                <div 
                  :class="[
                    'px-4 py-3 rounded-2xl text-[15px] leading-relaxed shadow-sm relative break-words',
                    msg.type === 'assistant' 
                      ? 'bg-white text-gray-800 rounded-tl-sm' 
                      : 'bg-blue-500 text-white rounded-tr-sm shadow-blue-500/20'
                  ]"
                >
                  <div class="ai-chat-message-text" v-html="renderMarkdown(msg.content)"></div>
                </div>
                <div
                  v-if="msg.type === 'assistant' && msg.roomCards?.length"
                  class="mt-3 space-y-3"
                >
                  <RoomCard
                    v-for="item in msg.roomCards"
                    :key="item.id"
                    :data="item"
                  />
                </div>
                <span 
                  :class="['text-[10px] text-gray-300 mt-1', msg.type === 'user' ? 'text-right' : 'text-left']" 
                  v-if="msg.timestamp"
                >
                  {{ formatTime(msg.timestamp) }}
                </span>
              </div>
            </div>
          </template>
          
          <!-- 加载状态 -->
          <div v-if="isLoading" class="flex gap-3">
            <van-image :src="AI_AVATAR_URL" round width="36px" height="36px" class="flex-shrink-0 shadow-sm bg-white mt-1" />
            <div class="bg-white px-4 py-3 rounded-2xl rounded-tl-sm shadow-sm flex items-center space-x-1">
              <div class="w-1.5 h-1.5 bg-gray-400 rounded-full animate-bounce" style="animation-delay: 0s"></div>
              <div class="w-1.5 h-1.5 bg-gray-400 rounded-full animate-bounce" style="animation-delay: 0.2s"></div>
              <div class="w-1.5 h-1.5 bg-gray-400 rounded-full animate-bounce" style="animation-delay: 0.4s"></div>
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="p-4 bg-white border-t border-gray-100 shadow-[0_-4px_20px_rgba(0,0,0,0.02)]">
          <div v-if="selectedImage" class="flex items-center gap-2 px-2 pb-2 text-xs text-gray-500">
            <van-icon name="photo-o" class="text-blue-500" />
            <span class="truncate">已选择图片：{{ selectedImage.name }}</span>
            <button class="text-gray-400 hover:text-gray-600" @click="clearSelectedImage">
              移除
            </button>
          </div>
          <div class="flex items-end gap-3 bg-gray-50 p-2 rounded-3xl border border-gray-100 focus-within:bg-white focus-within:border-blue-200 focus-within:shadow-sm transition-all duration-300">
            <button
              class="flex-shrink-0 w-9 h-9 rounded-full flex items-center justify-center bg-white border border-gray-200 text-gray-500 hover:text-blue-500 transition-all duration-200"
              :disabled="isLoading || isInitializing"
              @click="openImagePicker"
            >
              <van-icon name="photo-o" size="18" />
            </button>
            <input
              ref="imageInputRef"
              type="file"
              accept="image/*"
              class="hidden"
              @change="handleImageChange"
            />
            <van-field
              v-model="inputMessage"
              placeholder="请输入您的问题..."
              rows="1"
              autosize
              type="textarea"
              :disabled="isInitializing"
              class="!bg-transparent !p-2 !pl-3"
              :border="false"
              @keypress.enter.prevent="handleSendMessage"
            />
            <button
              class="flex-shrink-0 w-9 h-9 rounded-full flex items-center justify-center transition-all duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
              :class="canSend ? 'bg-blue-500 text-white shadow-md shadow-blue-500/30 hover:scale-105 active:scale-95' : 'bg-gray-200 text-gray-400'"
              :disabled="!canSend || isLoading || isInitializing"
              @click="handleSendMessage"
            >
              <van-icon name="guide-o" size="18" class="rotate-90" />
            </button>
          </div>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts" name="Search">
import SearchBar from "@/components/SearchBar/SearchBar.vue";
import type { RoomInterface, RoomListQueryInterface } from "@/api/search/types";
import type { AiRoomCard, RepairCategorySuggestion } from "@/api/ai/types";
import { computed, ref, nextTick, watch } from "vue";
import { getRoomList } from "@/api/search";
import PullDownRefreshContainer from "@/components/PullDownRefreshContainer/PullDownRefreshContainer.vue";
import type { ReqPage } from "@/api/types";
import RoomCard from "@/components/RoomCard/RoomCard.vue";
import { aiChatStreamV2, getMemoryId } from "@/api/ai";
import { showFailToast } from "vant";
import { useUserStore } from "@/store/modules/user";
import { getAvatarUrl, AI_AVATAR_URL } from "@/utils/avatar";
import MarkdownIt from "markdown-it";
import "vant/es/popup/style";
import "vant/es/field/style";
import "vant/es/button/style";
import "vant/es/icon/style";
import "vant/es/loading/style";
import "vant/es/image/style";

// Markdown 渲染器初始化
const md = new MarkdownIt({
  html: false,
  breaks: true,
  linkify: true,
});

// 搜索参数
const searchParams = ref<Partial<RoomListQueryInterface>>({});
const pullDownRefreshContainerRef =
  ref<InstanceType<typeof PullDownRefreshContainer>>();
// 房间列表
const roomList = ref<RoomInterface[]>([]);

// AI聊天相关
const showChatWindow = ref(false);
const inputMessage = ref("");
const isLoading = ref(false);
const isInitializing = ref(false);
const memoryId = ref<string>("");
const messagesContainerRef = ref<HTMLElement>();
let abortController: (() => void) | null = null;
let currentTypewriterTimer: number | null = null;
const userStore = useUserStore();

interface ChatMessage {
  type: "user" | "assistant";
  content: string;
  timestamp?: number;
  roomCards?: AiRoomCard[];
  repairSuggestion?: RepairCategorySuggestion;
}

const chatMessages = ref<ChatMessage[]>([]);

// 图片上传相关
const imageInputRef = ref<HTMLInputElement>();
const selectedImage = ref<{ base64: string; mimeType: string; name: string } | null>(null);
const MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5MB

// 是否允许发送
const canSend = computed(() => {
  return !!inputMessage.value.trim() || !!selectedImage.value;
});

// 打开图片选择
const openImagePicker = () => {
  if (isLoading.value || isInitializing.value) {
    return;
  }
  imageInputRef.value?.click();
};

// 移除已选图片
const clearSelectedImage = () => {
  selectedImage.value = null;
};

// 读取图片为 Base64
const readFileAsDataURL = (file: File): Promise<string> => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result || ""));
    reader.onerror = () => reject(new Error("读取图片失败"));
    reader.readAsDataURL(file);
  });
};

// 选择图片后处理
const handleImageChange = async (event: Event) => {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }
  if (!file.type.startsWith("image/")) {
    showFailToast("请选择图片文件");
    input.value = "";
    return;
  }
  if (file.size > MAX_IMAGE_SIZE) {
    showFailToast("图片大小不能超过5MB");
    input.value = "";
    return;
  }
  try {
    const base64 = await readFileAsDataURL(file);
    selectedImage.value = {
      base64,
      mimeType: file.type || "image/jpeg",
      name: file.name || "image"
    };
  } catch (error) {
    console.error("读取图片失败:", error);
    showFailToast("读取图片失败，请重试");
  } finally {
    // 清空 value，避免选择同一张图片不触发 change
    input.value = "";
  }
};

// 渲染 Markdown
const renderMarkdown = (text: string) => {
  return md.render(text);
};

// 快捷提问
const quickAsk = (msg: string) => {
  inputMessage.value = msg;
  handleSendMessage();
};

// 点击查找，搜索条件
function confirmCallback(params: RoomListQueryInterface) {
  //    收集参数，调用接口
  let targetObi = {};
  //   去除空值
  for (let key in params) {
    if ((params as any)[key] !== "") {
      (targetObi as any)[key] = (params as any)[key];
    }

  }
  searchParams.value = targetObi;
  pullDownRefreshContainerRef.value?.onRefresh();
}

// 分页获取房间的信息
async function getRoomListHandler(pageInfo: ReqPage) {
  //   调用接口
  const { data } = await getRoomList({ ...searchParams.value, ...pageInfo });
  console.log("pageInfo.current", pageInfo.current);
  if (pageInfo.current === 1) {
    roomList.value = data.records;
  } else {
    roomList.value = [...roomList.value, ...data.records];
  }
  pullDownRefreshContainerRef.value?.setFinished(
    roomList.value.length >= data.total
  );
}

// 发送消息
async function handleSendMessage() {
  if (!canSend.value || isLoading.value) {
    return;
  }

  const userMessage = inputMessage.value.trim();
  const imagePayload = selectedImage.value;
  const hasImage = !!imagePayload;
  inputMessage.value = "";
  selectedImage.value = null;

  // 添加用户消息
  const displayContent = hasImage
    ? (userMessage ? `${userMessage}（已发送图片）` : "已发送图片")
    : userMessage;
  chatMessages.value.push({
    type: "user",
    content: displayContent,
    timestamp: Date.now()
  });

  // 滚动到底部
  scrollToBottom();

  // 先添加一个空的AI回复消息，用于流式更新
  const assistantMessageIndex = chatMessages.value.length;
  chatMessages.value.push({
    type: "assistant",
    content: ""
  });

  isLoading.value = true;

  try {
    // 用于存储接收到的完整文本（等待逐字显示）
    let fullText = "";
    let displayText = "";
    let isStreamingComplete = false;

    // 清除之前的定时器
    if (currentTypewriterTimer) {
      clearInterval(currentTypewriterTimer);
      currentTypewriterTimer = null;
    }

    // 打字机效果函数
    const startTypewriter = () => {
      if (currentTypewriterTimer) return; // 如果已经在运行，不重复启动

      currentTypewriterTimer = window.setInterval(() => {
        if (chatMessages.value[assistantMessageIndex]) {
          // 如果还有未显示的字符，显示下一个字符
          if (displayText.length < fullText.length) {
            displayText = fullText.slice(0, displayText.length + 1);
            chatMessages.value[assistantMessageIndex].content = displayText;
            scrollToBottom();
          } else if (isStreamingComplete && currentTypewriterTimer) {
            // 流式接收完成且所有字符都已显示，清除定时器
            clearInterval(currentTypewriterTimer);
            currentTypewriterTimer = null;
          }
        }
      }, 30); // 每30毫秒显示一个字符，可以根据需要调整速度
    };

    // 调用AI聊天流式接口
    const streamResult = await aiChatStreamV2(
      {
        memoryId: memoryId.value || undefined,
        message: userMessage || (hasImage ? "请根据图片推荐最可能的报修类别" : ""),
        imageBase64: imagePayload?.base64,
        imageMimeType: imagePayload?.mimeType,
        imageFilename: imagePayload?.name,
        scene: hasImage ? "repair" : undefined
      },
      {
        onDelta: (chunk: string) => {
          fullText += chunk;
          if (chatMessages.value[assistantMessageIndex].content === "") {
            chatMessages.value[assistantMessageIndex].timestamp = Date.now();
          }
          startTypewriter();
        },
        onRepairCategorySuggestion: (data) => {
          if (chatMessages.value[assistantMessageIndex]) {
            chatMessages.value[assistantMessageIndex].repairSuggestion = data;
            scrollToBottom();
          }
        },
        onRoomCards: (rooms) => {
          if (chatMessages.value[assistantMessageIndex]) {
            chatMessages.value[assistantMessageIndex].roomCards = rooms;
            scrollToBottom();
          }
        }
      }
    );

    abortController = streamResult.abort;

    // 等待流式接收完成
    await streamResult.complete;
    isStreamingComplete = true;

    // 等待打字机效果完成所有文本的显示
    await new Promise<void>((resolve) => {
      const checkInterval = setInterval(() => {
        if (displayText.length >= fullText.length) {
          clearInterval(checkInterval);
          if (currentTypewriterTimer) {
            clearInterval(currentTypewriterTimer);
            currentTypewriterTimer = null;
          }
          // 确保最终显示完整的文本
          if (chatMessages.value[assistantMessageIndex] && displayText.length < fullText.length) {
            displayText = fullText;
            chatMessages.value[assistantMessageIndex].content = displayText;
            scrollToBottom();
          }
          resolve();
        }
      }, 50); // 检查间隔可以稍微长一点
    });
  } catch (error: any) {
    console.error("AI聊天错误:", error);
    showFailToast(error?.message || "发送失败，请稍后重试");
    // 如果出错，移除最后两条消息（用户消息和空的AI消息）
    if (chatMessages.value.length >= 2) {
      chatMessages.value.pop();
      chatMessages.value.pop();
    }
  } finally {
    isLoading.value = false;
    abortController = null;
  }
}

// 格式化时间
function formatTime(timestamp: number): string {
  const date = new Date(timestamp);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  const seconds = Math.floor(diff / 1000);
  const minutes = Math.floor(seconds / 60);
  const hours = Math.floor(minutes / 60);
  const days = Math.floor(hours / 24);

  // 今天
  if (date.toDateString() === now.toDateString()) {
    const hours = date.getHours();
    const minutes = date.getMinutes();
    return `${hours.toString().padStart(2, "0")}:${minutes.toString().padStart(2, "0")}`;
  }

  // 昨天
  const yesterday = new Date(now);
  yesterday.setDate(yesterday.getDate() - 1);
  if (date.toDateString() === yesterday.toDateString()) {
    return "昨天";
  }

  // 一周内
  if (days < 7) {
    return `${days}天前`;
  }

  // 更早的日期
  const month = date.getMonth() + 1;
  const day = date.getDate();
  return `${month}/${day}`;
}

// 滚动到底部
function scrollToBottom() {
  nextTick(() => {
    if (messagesContainerRef.value) {
      messagesContainerRef.value.scrollTop =
        messagesContainerRef.value.scrollHeight;
    }
  });
}

// 打开聊天窗口时获取memoryId
async function handleOpenChat() {
  if (!memoryId.value) {
    try {
      isInitializing.value = true;
      const response = await getMemoryId();
      if (response.data) {
        memoryId.value = response.data;
      }
    } catch (error: any) {
      console.error("获取memoryId失败:", error);
      showFailToast("初始化聊天失败，请稍后重试");
      showChatWindow.value = false;
    } finally {
      isInitializing.value = false;
    }
  }
}

// 监听聊天窗口打开
watch(
  () => showChatWindow.value,
  (newVal) => {
    if (newVal) {
      handleOpenChat();
    }
  }
);

// 关闭聊天窗口
function handleCloseChat() {
  // 如果正在接收流式响应，先取消
  if (abortController) {
    abortController();
    abortController = null;
  }
  // 清除打字机定时器
  if (currentTypewriterTimer) {
    clearInterval(currentTypewriterTimer);
    currentTypewriterTimer = null;
  }
  isLoading.value = false;
  showChatWindow.value = false;
  // 可以选择保留聊天记录或清空
  // chatMessages.value = [];
  // memoryId.value = "";
}
</script>

<style scoped lang="less">
/* 列表动画 */
.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}
.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

// Markdown 样式微调
.ai-chat-message-text {
  font-size: 15px;
  line-height: 1.6;
  word-break: break-word;

  :deep(p) {
    margin: 0 0 8px 0;
    &:last-child { margin-bottom: 0; }
  }

  :deep(h1), :deep(h2), :deep(h3), :deep(h4) {
    font-weight: 600;
    margin: 12px 0 8px 0;
    &:first-child { margin-top: 0; }
  }

  :deep(h1) { font-size: 1.2em; }
  :deep(h2) { font-size: 1.1em; }
  :deep(h3) { font-size: 1.05em; }

  :deep(ul), :deep(ol) {
    margin: 8px 0;
    padding-left: 20px;
  }

  :deep(ul) { list-style-type: disc; }
  :deep(ol) { list-style-type: decimal; }

  :deep(li) {
    margin: 4px 0;
  }
  
  :deep(pre) {
    background: #f6f8fa;
    padding: 12px;
    border-radius: 8px;
    margin: 8px 0;
    font-family: monospace;
    font-size: 13px;
    overflow-x: auto;
  }

  :deep(code) {
    font-family: monospace;
    background: rgba(0, 0, 0, 0.05);
    padding: 2px 4px;
    border-radius: 4px;
    font-size: 0.9em;
  }

  :deep(a) {
    color: #1989fa;
    text-decoration: none;
    word-break: break-all;
    &:hover { text-decoration: underline; }
  }

  :deep(blockquote) {
    border-left: 3px solid #dfe2e5;
    margin: 8px 0;
    padding-left: 10px;
    color: #6a737d;
  }
}
</style>
