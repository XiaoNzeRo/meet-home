<template>
  <div 
    class="bg-white p-3 flex gap-4 active:bg-gray-50 transition-colors cursor-pointer"
    @click="goApartmentDetail"
  >
    <!-- 图片 -->
    <div class="w-28 h-20 flex-shrink-0 rounded-lg overflow-hidden bg-gray-100 relative">
      <van-image
        class="w-full h-full object-cover"
        :src="data.graphVoList?.[0]?.url"
      >
        <template #error>
          <div class="w-full h-full flex items-center justify-center text-gray-400">
            <van-icon name="photo-fail" />
          </div>
        </template>
        <template #loading>
          <div class="w-full h-full flex items-center justify-center">
            <van-loading type="spinner" size="20" />
          </div>
        </template>
      </van-image>
    </div>

    <!-- 内容 -->
    <div class="flex-1 flex flex-col justify-between min-w-0 py-0.5">
      <div>
        <h3 class="text-[15px] font-bold text-gray-900 leading-snug line-clamp-1 mb-1">
          {{ data.name }}
        </h3>
        <div class="text-xs text-gray-500 flex items-center gap-1">
          <van-icon name="location-o" />
          <span class="truncate">
            {{ data.districtName || '' }} {{ data.addressDetail || '' }}
          </span>
        </div>
      </div>

      <div class="flex items-end justify-between mt-2">
        <!-- 标签 -->
        <div class="flex flex-wrap gap-1 flex-1 min-w-0 mr-2 overflow-hidden h-5">
          <span
            v-for="item in data.labelInfoList?.slice(0, 2)"
            :key="item.id"
            class="inline-flex items-center px-1.5 h-5 rounded text-[10px] bg-gray-100 text-gray-600 font-medium"
          >
            {{ item.name }}
          </span>
        </div>

        <!-- 价格 -->
        <div class="flex items-baseline flex-shrink-0 text-blue-600 font-bold">
          <span class="text-xs mr-0.5">￥</span>
          <span class="text-base">{{ data.minRent }}</span>
          <span class="text-xs font-normal text-gray-400 ml-0.5">/月起</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { ApartmentInterface } from "@/api/search/types";
import type { PropType } from "vue";
import { useRouter } from "vue-router";

const router = useRouter();

const props = defineProps({
  data: {
    type: Object as PropType<ApartmentInterface>,
    default: () => ({}),
  }
});

const goApartmentDetail = () => {
  if (props.data.id) {
    router.push({ path: "/apartmentDetail", query: { id: props.data.id } });
  }
};
</script>

<style scoped>
/* 移除 scoped 样式，使用 Tailwind 类 */
</style>
