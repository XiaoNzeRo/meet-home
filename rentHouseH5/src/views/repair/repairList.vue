<template>
  <div class="min-h-screen bg-gray-50 pb-24">
    <!-- 顶部导航 -->
    <van-nav-bar
      title="我的报修"
      fixed
      placeholder
      class="border-b border-gray-100 shadow-none"
    />

    <!-- 顶部状态筛选 -->
    <div class="px-4 pt-4">
      <div class="flex gap-2 overflow-x-auto no-scrollbar pb-2">
        <button
          class="px-3 py-1.5 rounded-full text-xs font-medium border transition-all"
          :class="activeStatus === 'all' ? 'bg-blue-600 text-white border-blue-600' : 'bg-white text-gray-600 border-gray-200'"
          @click="activeStatus = 'all'"
        >
          全部
        </button>
        <button
          v-for="item in statusOptions"
          :key="item.value"
          class="px-3 py-1.5 rounded-full text-xs font-medium border transition-all"
          :class="activeStatus === item.value ? 'bg-blue-600 text-white border-blue-600' : 'bg-white text-gray-600 border-gray-200'"
          @click="activeStatus = item.value"
        >
          {{ item.label }}
        </button>
      </div>
    </div>

    <!-- 列表内容 -->
    <van-skeleton class="mt-2" title avatar :row="3" :loading="loading">
      <div class="px-4 py-4 space-y-4">
        <div
          v-for="item in filteredList"
          :key="item.id"
          class="bg-white rounded-2xl p-4 shadow-sm border border-gray-100 active:scale-[0.98] transition-transform duration-200"
          @click="goDetail(item.id)"
        >
          <!-- 标题区 -->
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-2">
              <span class="text-sm font-semibold text-gray-900">{{ item.categoryName }}</span>
              <span class="text-xs text-gray-400">#{{ item.id }}</span>
            </div>
            <span class="text-xs px-2.5 py-1 rounded-full bg-blue-50 text-blue-600">
              {{ item.statusName }}
            </span>
          </div>

          <!-- 公寓/房间信息 -->
          <div class="mt-3 text-[13px] text-gray-600 flex items-center gap-2">
            <van-icon name="home-o" size="14" class="text-blue-500" />
            <span class="truncate">{{ item.apartmentName }} · {{ item.roomNumber }}房</span>
          </div>

          <!-- 时间信息 -->
          <div class="mt-2 text-[12px] text-gray-500 space-y-1">
            <div class="flex items-center gap-1.5">
              <van-icon name="clock-o" size="13" />
              <span>期望上门：{{ formatTime(item.preferredVisitTime) }}</span>
            </div>
            <div v-if="item.scheduledTime" class="flex items-center gap-1.5 text-blue-600">
              <van-icon name="checked" size="13" />
              <span>预约上门：{{ formatTime(item.scheduledTime) }}</span>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <van-empty
          v-if="!loading && filteredList.length === 0"
          description="暂无报修记录"
          image="search"
        >
          <template #bottom>
            <div class="text-gray-400 text-sm mt-2">如需报修，请点击下方按钮</div>
          </template>
        </van-empty>
      </div>
    </van-skeleton>

    <!-- 发起报修按钮 -->
    <div class="fixed bottom-6 left-0 right-0 flex justify-center">
      <van-button
        class="!px-10 !h-[44px] !rounded-full !bg-blue-600 !border-none !text-white shadow-lg shadow-blue-200"
        @click="goApply"
      >
        发起报修
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts" name="RepairList">
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { showToast } from "vant";
import dayjs from "dayjs";
import {
  getRepairList,
  getRepairStatusOptions
} from "@/api/repair";
import type { RepairOrderItem, RepairStatusOption } from "@/api/repair/types";

const router = useRouter();
const loading = ref(true);
const repairList = ref<RepairOrderItem[]>([]);
const statusOptions = ref<RepairStatusOption[]>([]);
const activeStatus = ref<number | "all">("all");

// 过滤后的列表（仅根据状态过滤，文本来自接口）
const filteredList = computed(() => {
  if (activeStatus.value === "all") return repairList.value;
  return repairList.value.filter(item => item.status === activeStatus.value);
});

// 时间格式化（统一展示）
const formatTime = (time?: string) => {
  if (!time) return "待确认";
  return dayjs(time).format("YYYY-MM-DD HH:mm");
};

// 跳转详情
const goDetail = (id: number) => {
  router.push({ path: "/repair/detail", query: { id } });
};

// 跳转申请
const goApply = () => {
  router.push("/repair/apply");
};

// 初始化数据
const loadData = async () => {
  try {
    loading.value = true;
    const [listRes, statusRes] = await Promise.all([
      getRepairList(),
      getRepairStatusOptions()
    ]);
    repairList.value = listRes.data || [];
    statusOptions.value = statusRes.data || [];
  } catch (error) {
    console.error(error);
    showToast("加载报修数据失败");
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadData();
});
</script>

<style scoped lang="less">
/* 隐藏横向滚动条（保留滑动能力） */
.no-scrollbar::-webkit-scrollbar {
  display: none;
}
.no-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>
