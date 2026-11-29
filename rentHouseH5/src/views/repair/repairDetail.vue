<template>
  <div class="min-h-screen bg-gray-50 pb-16">
    <van-nav-bar
      title="报修详情"
      fixed
      placeholder
      left-arrow
      @click-left="router.back()"
      class="border-b border-gray-100 shadow-none"
    />

    <van-skeleton class="mt-2" title avatar :row="4" :loading="loading">
      <div v-if="detail" class="px-4 py-4 space-y-4">
        <!-- 状态卡片 -->
        <div class="bg-white rounded-2xl p-4 shadow-sm border border-gray-100">
          <div class="flex items-center justify-between">
            <div>
              <div class="text-sm font-semibold text-gray-900">当前状态</div>
              <div class="text-xs text-gray-500 mt-1">
                {{ statusHint }}
              </div>
            </div>
            <span class="px-3 py-1.5 rounded-full text-xs font-medium bg-blue-50 text-blue-600">
              {{ detail.statusName }}
            </span>
          </div>
          <div v-if="detail.auditRemark" class="mt-3 text-xs text-red-500">
            审核备注：{{ detail.auditRemark }}
          </div>
        </div>

        <!-- 报修信息 -->
        <div class="bg-white rounded-2xl p-4 shadow-sm border border-gray-100">
          <div class="text-sm font-semibold text-gray-900 mb-3">报修信息</div>
          <div class="text-[13px] text-gray-600 space-y-2">
            <div class="flex items-center gap-2">
              <van-icon name="home-o" size="14" class="text-blue-500" />
              <span>{{ detail.apartmentName }} · {{ detail.roomNumber }}房</span>
            </div>
            <div class="flex items-center gap-2">
              <van-icon name="warn-o" size="14" class="text-orange-500" />
              <span>{{ detail.categoryName }}</span>
            </div>
            <div class="text-gray-500 leading-relaxed">
              {{ detail.description }}
            </div>
          </div>

          <!-- 图片展示 -->
          <div v-if="detail.imageUrls?.length" class="mt-4 grid grid-cols-3 gap-2">
            <van-image
              v-for="(url, index) in detail.imageUrls"
              :key="index"
              :src="url"
              width="100%"
              height="88"
              fit="cover"
              radius="8"
            />
          </div>
        </div>

        <!-- 上门安排 -->
        <div class="bg-white rounded-2xl p-4 shadow-sm border border-gray-100">
          <div class="text-sm font-semibold text-gray-900 mb-3">上门安排</div>
          <div class="text-[13px] text-gray-600 space-y-2">
            <div class="flex items-center gap-2">
              <van-icon name="clock-o" size="14" />
              <span>期望时间：{{ formatTime(detail.preferredVisitTime) }}</span>
            </div>
            <div v-if="detail.scheduledTime" class="flex items-center gap-2 text-blue-600">
              <van-icon name="checked" size="14" />
              <span>预约时间：{{ formatTime(detail.scheduledTime) }}</span>
            </div>
            <div v-if="detail.maintainerName" class="text-gray-500">
              维修人员：{{ detail.maintainerName }} {{ detail.maintainerPhone || "" }}
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="space-y-3">
          <van-button
            v-if="detail.status === Status.WAIT_ACCEPTANCE"
            class="!h-[48px] !rounded-xl !bg-blue-600 !border-none !text-white shadow-lg shadow-blue-200"
            block
            @click="acceptHandle"
          >
            确认验收
          </van-button>
          <van-button
            v-if="detail.status === Status.WAIT_AUDIT"
            class="!h-[48px] !rounded-xl !bg-white !text-red-500 !border !border-red-200"
            block
            @click="cancelHandle"
          >
            取消报修
          </van-button>
        </div>
      </div>

      <van-empty v-else description="未找到报修记录" image="search" />
    </van-skeleton>
  </div>
</template>

<script setup lang="ts" name="RepairDetail">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { showConfirmDialog, showToast } from "vant";
import dayjs from "dayjs";
import { acceptRepair, cancelRepair, getRepairDetail } from "@/api/repair";
import type { RepairOrderDetail } from "@/api/repair/types";

const router = useRouter();
const route = useRoute();
const loading = ref(true);
const detail = ref<RepairOrderDetail | null>(null);

// 状态码常量（仅用于逻辑判断，文案来自接口）
const Status = {
  WAIT_AUDIT: 1,
  REJECTED: 2,
  WAIT_SCHEDULE: 3,
  SCHEDULED: 4,
  WAIT_ACCEPTANCE: 5,
  COMPLETED: 6,
  CANCELED: 7
};

// 状态提示文案
const statusHint = computed(() => {
  if (!detail.value) return "";
  switch (detail.value.status) {
    case Status.WAIT_AUDIT:
      return "我们已收到报修申请，正在审核中。";
    case Status.REJECTED:
      return "请根据审核备注补充信息后重新提交。";
    case Status.WAIT_SCHEDULE:
      return "已通过审核，等待安排上门时间。";
    case Status.SCHEDULED:
      return "已安排上门维修，请保持电话畅通。";
    case Status.WAIT_ACCEPTANCE:
      return "维修已完成，请确认验收。";
    case Status.COMPLETED:
      return "感谢您的配合，工单已完结。";
    case Status.CANCELED:
      return "您已取消本次报修。";
    default:
      return "";
  }
});

// 时间格式化
const formatTime = (time?: string) => {
  if (!time) return "待确认";
  return dayjs(time).format("YYYY-MM-DD HH:mm");
};

// 获取详情
const loadDetail = async () => {
  const id = route.query.id as string;
  if (!id) {
    detail.value = null;
    loading.value = false;
    return;
  }
  try {
    loading.value = true;
    const { data } = await getRepairDetail(id);
    detail.value = data || null;
  } catch (error) {
    console.error(error);
    showToast("加载报修详情失败");
  } finally {
    loading.value = false;
  }
};

// 取消报修
const cancelHandle = async () => {
  if (!detail.value) return;
  await showConfirmDialog({
    title: "确认取消",
    message: "取消后本次报修将终止，是否继续？"
  });
  await cancelRepair(detail.value.id);
  showToast({ type: "success", message: "已取消" });
  loadDetail();
};

// 确认验收
const acceptHandle = async () => {
  if (!detail.value) return;
  await showConfirmDialog({
    title: "确认验收",
    message: "确认维修已完成且无问题？"
  });
  await acceptRepair(detail.value.id);
  showToast({ type: "success", message: "验收成功" });
  loadDetail();
};

onMounted(() => {
  loadDetail();
});
</script>

<style scoped lang="less">
:deep(.van-empty) {
  padding-top: 80px;
}
</style>
