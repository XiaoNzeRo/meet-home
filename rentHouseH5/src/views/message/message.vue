<template>
  <div class="message-page bg-gray-50 min-h-screen">
    <PullDownRefreshContainer
      :request="loadData"
      ref="pullDownRefreshContainerRef"
      class="min-h-[calc(100vh-50px)]"
    >
      <!-- 顶部导航 -->
      <van-sticky offset-top="0">
        <div
          class="flex justify-around items-center bg-white/90 backdrop-blur-md shadow-sm h-[14vh] transition-all"
        >
          <div
            v-for="item in navList"
            :key="item.filterType"
            class="flex flex-col justify-center items-center cursor-pointer group"
            @click="activeTab = item.filterType"
          >
            <div
              :class="[
                'flex flex-col justify-center items-center h-[12vw] w-[12vw] rounded-2xl transition-all duration-300 relative',
                activeTab === item.filterType 
                  ? 'bg-blue-500 shadow-lg shadow-blue-500/30 scale-105' 
                  : 'bg-gray-100 hover:bg-gray-200'
              ]"
            >
              <van-icon 
                :name="item.icon" 
                :badge="item.badge" 
                size="24" 
                :color="activeTab === item.filterType ? '#fff' : '#64748b'" 
              />
            </div>
            <span 
              class="mt-2 text-xs font-medium transition-colors" 
              :class="activeTab === item.filterType ? 'text-blue-600' : 'text-gray-500'"
            >
              {{ item.name }}
            </span>
          </div>
        </div>
      </van-sticky>

      <div class="flex flex-col px-4 pt-4 pb-20">
        <!-- 消息列表 -->
        <template v-if="filteredList.length > 0">
          <transition-group name="list" tag="div">
            <div
              v-for="item in filteredList"
              :key="item.id"
              class="flex p-4 mb-3 bg-white rounded-xl shadow-sm border border-gray-100 active:scale-[0.98] transition-all duration-200"
              @click="handleItemClick(item)"
            >
              <!-- 头像 -->
              <div class="relative">
                <van-image
                  round
                  width="48px"
                  height="48px"
                  :src="getAvatarUrl(item.senderAvatarUrl)"
                  fit="cover"
                  class="flex-shrink-0 border border-gray-100"
                >
                  <template v-slot:error>
                     <div class="w-full h-full bg-blue-100 flex items-center justify-center text-blue-400">
                       <van-icon name="user" size="24" />
                     </div>
                  </template>
                </van-image>
                <!-- 消息类型角标 -->
                <div 
                  v-if="getTypeIcon(Number(item.type))"
                  class="absolute -bottom-1 -right-1 w-5 h-5 rounded-full flex items-center justify-center border-2 border-white"
                  :class="getTypeColor(Number(item.type))"
                >
                  <van-icon :name="getTypeIcon(Number(item.type))" size="10" color="#fff" />
                </div>
              </div>
              
              <!-- 内容 -->
              <div class="flex flex-col justify-center ml-3.5 flex-1 min-w-0">
                <div class="flex justify-between items-center mb-1.5">
                  <span class="font-bold text-[15px] text-gray-800 line-clamp-1 pr-2">
                    {{ item.senderNickname || '系统通知' }}
                  </span>
                  <div class="flex items-center gap-1 text-xs text-gray-400 font-medium whitespace-nowrap">
                    <span>{{ formatTime(item.createTime) }}</span>
                    <van-icon
                      v-if="isSystemNotice(item)"
                      name="arrow-down"
                      class="transition-transform duration-200"
                      :class="item.isExpanded ? 'rotate-180' : ''"
                    />
                  </div>
                </div>
                
                <div
                  class="text-sm text-gray-600 line-clamp-2 leading-relaxed"
                  v-show="!isSystemNotice(item) || !item.isExpanded"
                >
                  <span class="font-medium text-gray-900 mr-1" v-if="item.title">{{ item.title }}</span>
                  <span class="text-gray-500">{{ item.content }}</span>
                </div>
                <div
                  v-if="isSystemNotice(item)"
                  v-show="item.isExpanded"
                  class="text-sm text-gray-600 leading-relaxed whitespace-pre-line"
                >
                  <span class="font-medium text-gray-900 mr-1" v-if="item.title">{{ item.title }}</span>
                  <span class="text-gray-500">{{ item.content }}</span>
                </div>
              </div>

              <!-- 未读红点 -->
              <div v-if="!item.isRead" class="ml-2 self-center">
                <div class="w-2.5 h-2.5 rounded-full bg-red-500 shadow-sm ring-2 ring-white"></div>
              </div>
            </div>
          </transition-group>
        </template>
        <div v-else class="flex flex-col items-center justify-center py-20 text-gray-400">
          <div class="w-24 h-24 bg-gray-100 rounded-full flex items-center justify-center mb-4">
            <van-icon name="chat-o" size="40" class="text-gray-300" />
          </div>
          <span class="text-sm">暂无消息通知</span>
        </div>
      </div>
    </PullDownRefreshContainer>
  </div>
</template>

<script setup lang="ts" name="Message">
import { ref, computed, onActivated, onDeactivated, onMounted, onUnmounted } from "vue";
import { useRouter } from "vue-router";
import PullDownRefreshContainer from "@/components/PullDownRefreshContainer/PullDownRefreshContainer.vue";
import { getNoticeList, markNoticeRead } from "@/api/notice";
import type { UserNoticeVo } from "@/api/notice/types";
import { getAvatarUrl } from "@/utils/avatar";

const router = useRouter();
const pullDownRefreshContainerRef = ref();
const refreshTimer = ref<number | null>(null);
const PAGE_SIZE = 10;
const REFRESH_INTERVAL = 30 * 1000;

// 列表数据
const noticeList = ref<UserNoticeVo[]>([]);
const activeTab = ref('all');

const navList = ref([
  {
    icon: "apps-o",
    name: "全部",
    filterType: "all",
    badge: undefined
  },
  {
    icon: "volume-o",
    name: "通知",
    filterType: "system",
    badge: undefined
  },
  {
    icon: "chat-o",
    name: "评论",
    filterType: "reply",
    badge: undefined
  },
  {
    icon: "good-job-o",
    name: "赞",
    filterType: "like",
    badge: undefined
  }
]);

// 判断是否为系统通知
const isSystemNotice = (item: UserNoticeVo) => {
  return Number(item.type) === 1;
};

// 辅助函数：获取类型对应的图标
const getTypeIcon = (type: number) => {
  switch(type) {
    case 1: return 'volume'; // 系统
    case 2: case 3: return 'good-job'; // 点赞
    case 4: case 5: return 'chat'; // 评论
    default: return '';
  }
};

// 辅助函数：获取类型对应的颜色类
const getTypeColor = (type: number) => {
  switch(type) {
    case 1: return 'bg-yellow-400';
    case 2: case 3: return 'bg-orange-400';
    case 4: case 5: return 'bg-green-400';
    default: return 'bg-gray-400';
  }
};

// 过滤后的列表
const filteredList = computed(() => {
  if (activeTab.value === 'all') return noticeList.value;
  
  return noticeList.value.filter(item => {
    const type = Number(item.type);
    if (activeTab.value === 'system') return type === 1;
    if (activeTab.value === 'like') return type === 2 || type === 3;
    if (activeTab.value === 'reply') return type === 4 || type === 5;
    return true;
  });
});

// 初始化通知列表的前端状态字段
const normalizeNoticeList = (list: UserNoticeVo[]) => {
  return list.map(item => ({
    ...item,
    isExpanded: item.isExpanded ?? false
  }));
};

/**
 * 合并最新消息到列表（按 id 去重，并保留展开状态）。
 * @param latestList 最新消息列表
 */
const mergeLatestNoticeList = (latestList: UserNoticeVo[]) => {
  if (latestList.length === 0) return;
  const existingMap = new Map<number, UserNoticeVo>();
  noticeList.value.forEach(item => {
    existingMap.set(item.id, item);
  });

  // 从后往前插入，保持最新列表的顺序
  for (let i = latestList.length - 1; i >= 0; i--) {
    const latest = latestList[i];
    const existing = existingMap.get(latest.id);
    if (existing) {
      const expanded = existing.isExpanded;
      Object.assign(existing, latest);
      existing.isExpanded = expanded;
    } else {
      noticeList.value.unshift(latest);
    }
  }
};

/**
 * 追加分页数据（按 id 去重）。
 * @param nextList 下一页数据
 */
const appendUniqueNoticeList = (nextList: UserNoticeVo[]) => {
  if (nextList.length === 0) return;
  const existingIds = new Set<number>(noticeList.value.map(item => item.id));
  nextList.forEach(item => {
    if (!existingIds.has(item.id)) {
      noticeList.value.push(item);
      existingIds.add(item.id);
    }
  });
};

// 加载数据
const loadData = async (params: { current: number; size: number }) => {
  try {
    const res = await getNoticeList(params.current, params.size);
    if (params.current === 1) {
      noticeList.value = normalizeNoticeList(res.data.records);
    } else {
      appendUniqueNoticeList(normalizeNoticeList(res.data.records));
    }
    
    // 检查是否还有更多数据
    if (pullDownRefreshContainerRef.value) {
      pullDownRefreshContainerRef.value.setFinished(
        noticeList.value.length >= res.data.total
      );
    }
  } catch (error) {
    console.error("加载消息失败", error);
  }
};

/**
 * 拉取最新第一页并合并到当前列表。
 */
const refreshLatestNotices = async () => {
  try {
    const res = await getNoticeList(1, PAGE_SIZE);
    const latestList = normalizeNoticeList(res.data.records);
    mergeLatestNoticeList(latestList);
    if (pullDownRefreshContainerRef.value) {
      pullDownRefreshContainerRef.value.setFinished(
        noticeList.value.length >= res.data.total
      );
    }
  } catch (error) {
    console.error("自动刷新消息失败", error);
  }
};

// 点击消息后先标记已读，再执行跳转
const handleItemClick = async (item: UserNoticeVo) => {
  // 仅对未读消息执行已读更新，避免重复请求
  if (!item.isRead) {
    try {
      await markNoticeRead(item.id);
      item.isRead = true;
    } catch (error) {
      console.error("标记通知已读失败", error);
    }
  }

  if (isSystemNotice(item)) {
    item.isExpanded = !item.isExpanded;
    return;
  }

  if (item.postId) {
    router.push({
      name: "PostDetail",
      query: { id: item.postId }
    });
  }
};

/**
 * 启动消息自动刷新。
 */
const startAutoRefresh = () => {
  stopAutoRefresh();
  refreshTimer.value = window.setInterval(() => {
    refreshLatestNotices();
  }, REFRESH_INTERVAL);
};

/**
 * 停止消息自动刷新。
 */
const stopAutoRefresh = () => {
  if (refreshTimer.value) {
    clearInterval(refreshTimer.value);
    refreshTimer.value = null;
  }
};

const formatTime = (timeStr: string) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  
  if (diff < 60000) {
    return '刚刚';
  } else if (diff < 3600000) {
    return `${Math.floor(diff / 60000)}分钟前`;
  } else if (diff < 86400000) {
    return `${Math.floor(diff / 3600000)}小时前`;
  } else {
    return `${date.getMonth() + 1}-${date.getDate()}`;
  }
};

onMounted(() => {
  pullDownRefreshContainerRef.value?.onRefresh();
});

onActivated(() => {
  pullDownRefreshContainerRef.value?.onRefresh();
  startAutoRefresh();
});

onDeactivated(() => {
  stopAutoRefresh();
});

onUnmounted(() => {
  stopAutoRefresh();
});
</script>

<style scoped>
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
</style>
