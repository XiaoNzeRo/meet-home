<template>
  <div class="min-h-screen bg-gray-50 pb-safe">
    <van-nav-bar title="我的预约" fixed placeholder class="nav-bar-custom" />
    
    <van-skeleton class="mt-4" title avatar :row="3" :loading="!appointmentList">
      <div class="px-4 py-4 space-y-4">
        <div
          v-for="item in appointmentList"
          :key="item.id"
          class="bg-white rounded-xl p-4 shadow-sm border border-gray-100 active:scale-[0.98] transition-transform duration-200"
          @click="goAppointmentDetail(item)"
        >
          <div class="flex gap-4">
            <!-- 图片 -->
            <div class="w-24 h-24 flex-shrink-0 rounded-lg overflow-hidden bg-gray-100">
              <van-image
                class="w-full h-full object-cover"
                :src="item.graphVoList?.[0]?.url"
              >
                <template #error>
                  <div class="w-full h-full flex items-center justify-center text-gray-400 bg-gray-100">
                    <van-icon name="photo-fail" size="24" />
                  </div>
                </template>
                <template #loading>
                  <div class="w-full h-full flex items-center justify-center bg-gray-50">
                    <van-loading type="spinner" size="20" />
                  </div>
                </template>
              </van-image>
            </div>

            <!-- 内容 -->
            <div class="flex-1 flex flex-col justify-between min-w-0">
              <div>
                <div class="flex justify-between items-start gap-2">
                  <h2 class="text-[17px] font-bold text-gray-900 leading-tight line-clamp-2">
                    {{ item.apartmentName }}
                  </h2>
                  <!-- 状态标签 -->
                  <div class="flex-shrink-0">
                    <span 
                      class="px-2.5 py-1 rounded-md text-[13px] font-medium"
                      :class="getStatusStyle(item.appointmentStatus)"
                    >
                      {{ getLabelByValue(AppointmentStatusMap, item.appointmentStatus) }}
                    </span>
                  </div>
                </div>
              </div>

              <!-- 底部信息 -->
              <div class="mt-2">
                <div class="flex items-center text-gray-500 text-[13px]">
                  <van-icon name="clock-o" class="mr-1.5" size="15" />
                  <span>预约时间：{{ item.appointmentTime }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <van-empty 
        v-if="appointmentList?.length === 0" 
        description="暂无预约记录" 
        image="search"
      >
        <template #bottom>
          <div class="text-gray-400 text-sm mt-2">去看看其他房源吧</div>
        </template>
      </van-empty>
    </van-skeleton>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import type { AppointmentItemInterface } from "@/api/search/types";
import { getMyAppointmentList } from "@/api/search";
import {
  AppointmentStatus,
  AppointmentStatusMap,
  getLabelByValue
} from "@/enums/constEnums";

const router = useRouter();
const appointmentList = ref<AppointmentItemInterface[]>();

const getAppointmentListHandle = async () => {
  try {
    const { data } = await getMyAppointmentList();
    appointmentList.value = data || [];
  } catch (error) {
    console.error(error);
    appointmentList.value = [];
  }
};

const goAppointmentDetail = (item: AppointmentItemInterface) => {
  router.push({
    path: "/appointment",
    query: { appointmentId: item.id }
  });
};

// 状态样式映射
const getStatusStyle = (status: AppointmentStatus) => {
  switch (status) {
    case AppointmentStatus.WAITING:
      return 'bg-blue-50 text-blue-600'; // 待看房 - 蓝色
    case AppointmentStatus.VIEWED:
      return 'bg-green-50 text-green-600'; // 已看房 - 绿色
    case AppointmentStatus.CANCELLED:
      return 'bg-gray-100 text-gray-500'; // 已取消 - 灰色
    case AppointmentStatus.EXPIRED:
      return 'bg-orange-50 text-orange-600'; // 已过期 - 橙色
    default:
      return 'bg-gray-50 text-gray-600';
  }
};

onMounted(async () => {
  await getAppointmentListHandle();
});
</script>

<style scoped lang="less">
.nav-bar-custom {
  --van-nav-bar-background: #ffffff;
  --van-nav-bar-title-text-color: #111827;
  --van-nav-bar-icon-color: #374151;
  border-bottom: 1px solid #f3f4f6;
}

:deep(.van-skeleton) {
  padding: 0;
}
</style>
