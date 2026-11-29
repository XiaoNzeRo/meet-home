<template>
  <div class="min-h-screen bg-gray-50 pb-[80px]">
    <van-nav-bar
      title="房间详情"
      fixed
      placeholder
      left-arrow
      @click-left="router.back()"
      class="nav-bar-custom"
    />

    <van-skeleton :row="10" :loading="!roomDetailInfo?.id" class="mt-4">
      <!-- 轮播图 -->
      <div class="relative">
        <van-swipe class="h-[280px]" :autoplay="4000" indicator-color="white">
          <van-swipe-item v-for="item in roomDetailInfo.graphVoList" :key="item.url">
            <van-image fit="cover" :src="item.url" class="w-full h-full">
              <template #error>
                <div class="w-full h-full flex items-center justify-center bg-gray-100 text-gray-300">
                  <van-icon name="photo-fail" size="32" />
                </div>
              </template>
              <template #loading>
                <div class="w-full h-full flex items-center justify-center bg-gray-100">
                  <van-loading type="spinner" size="24" />
                </div>
              </template>
            </van-image>
          </van-swipe-item>
        </van-swipe>
        <!-- 房间号Badge -->
        <div class="absolute bottom-4 left-4 bg-black/60 backdrop-blur-sm px-3 py-1 rounded-full text-white text-base font-medium">
          {{ roomDetailInfo.roomNumber }}房间
        </div>
      </div>

      <div class="px-4 -mt-4 relative z-10 space-y-4">
        <!-- 核心信息卡片 -->
        <div class="bg-white rounded-xl p-4 shadow-sm border border-gray-100">
          <div class="flex justify-between items-start gap-4 mb-3">
            <h1 class="text-[22px] font-bold text-gray-900 leading-snug">
              {{ roomDetailInfo.apartmentItemVo?.name }}
            </h1>
            <div class="flex items-baseline text-blue-600 font-bold shrink-0">
              <span class="text-base">¥</span>
              <span class="text-[28px] mx-0.5">{{ roomDetailInfo.rent }}</span>
              <span class="text-sm text-gray-400 font-normal">/月</span>
            </div>
          </div>
          
          <div class="flex flex-wrap gap-2 mb-4">
            <span 
              v-for="item in roomDetailInfo.labelInfoList"
              :key="item.id"
              class="px-2 py-0.5 bg-blue-50 text-blue-600 text-[13px] rounded-md"
            >
              {{ item.name }}
            </span>
          </div>

          <div class="grid grid-cols-2 gap-4 pt-4 border-t border-gray-50">
            <div 
              v-for="item in roomDetailInfo.attrValueVoList" 
              :key="item.id"
              class="flex items-center gap-2"
            >
              <span class="text-gray-400 text-sm shrink-0">{{ item.attrKeyName }}</span>
              <span class="text-gray-700 text-[15px] font-medium truncate">{{ item.name }}</span>
            </div>
          </div>
        </div>

        <!-- 配套信息 -->
        <div class="bg-white rounded-xl p-4 shadow-sm border border-gray-100">
          <h2 class="text-[17px] font-bold text-gray-900 mb-4">配套设施</h2>
          <div class="grid grid-cols-5 gap-y-4">
            <div 
              v-for="item in roomDetailInfo.facilityInfoList" 
              :key="item.id"
              class="flex flex-col items-center gap-2"
            >
              <div class="w-8 h-8 flex items-center justify-center">
                <SvgIcon :name="item.icon" size="26" class="text-gray-600" />
              </div>
              <span class="text-xs text-gray-500 text-center leading-tight">{{ item.name }}</span>
            </div>
          </div>
        </div>

        <!-- 费用明细 -->
        <div class="bg-white rounded-xl p-4 shadow-sm border border-gray-100">
          <h2 class="text-[17px] font-bold text-gray-900 mb-3">费用明细</h2>
          <div class="space-y-3">
            <div 
              v-for="item in roomDetailInfo.feeValueVoList" 
              :key="item.id"
              class="flex justify-between items-center text-[15px]"
            >
              <span class="text-gray-500">{{ item.feeKeyName }}</span>
              <span class="text-gray-900 font-medium">¥{{ item.name }}{{ item.unit }}</span>
            </div>
          </div>
        </div>

        <!-- 租赁政策 -->
        <div class="bg-white rounded-xl p-4 shadow-sm border border-gray-100">
          <h2 class="text-[17px] font-bold text-gray-900 mb-4">租赁政策</h2>
          
          <div class="mb-4">
            <h3 class="text-xs font-bold text-gray-400 mb-2 uppercase tracking-wide">付款方式</h3>
            <div class="space-y-2">
              <div 
                v-for="item in roomDetailInfo.paymentTypeList" 
                :key="item.id"
                class="bg-gray-50 rounded-lg p-3"
              >
                <div class="flex justify-between items-center mb-1">
                  <span class="font-bold text-[15px] text-gray-800">{{ item.name }}</span>
                </div>
                <p class="text-[13px] text-gray-500">{{ item.additionalInfo }}</p>
              </div>
            </div>
          </div>

          <div>
            <h3 class="text-xs font-bold text-gray-400 mb-2 uppercase tracking-wide">可选租期</h3>
            <div class="flex flex-wrap gap-2">
              <span 
                v-for="item in roomDetailInfo.leaseTermList" 
                :key="item.id"
                class="px-3 py-1.5 bg-gray-50 border border-gray-100 rounded-lg text-[15px] text-gray-700"
              >
                {{ item.monthCount }}{{ item.unit }}
              </span>
            </div>
          </div>
        </div>

        <!-- 位置详情 -->
        <div class="bg-white rounded-xl p-4 shadow-sm border border-gray-100 overflow-hidden">
          <div class="flex justify-between items-center mb-3">
            <h2 class="text-[17px] font-bold text-gray-900">位置详情</h2>
            <div class="text-sm text-gray-500 flex items-center">
              <van-icon name="location-o" class="mr-1" />
              {{ roomDetailInfo.apartmentItemVo?.addressDetail }}
            </div>
          </div>
          <div id="container" class="w-full h-48 rounded-lg bg-gray-100 overflow-hidden"></div>
        </div>

        <!-- 所属公寓 -->
        <div class="bg-white rounded-xl p-4 shadow-sm border border-gray-100">
          <h2 class="text-[17px] font-bold text-gray-900 mb-3">所属公寓</h2>
          <ApartmentCard 
            v-if="roomDetailInfo.apartmentItemVo" 
            :data="roomDetailInfo.apartmentItemVo" 
          />
        </div>
      </div>

      <!-- 底部按钮 -->
      <div class="fixed bottom-0 left-0 right-0 p-4 bg-white border-t border-gray-100 z-50 pb-safe">
        <van-button 
          type="primary" 
          block 
          round 
          color="#2563eb"
          class="!h-[48px] !text-[18px] !font-bold shadow-lg shadow-blue-200"
          @click="appointmentToViewHandle"
        >
          预约看房
        </van-button>
      </div>
    </van-skeleton>
  </div>
</template>

<script setup lang="ts">
import { getRoomDetailById } from "@/api/search";
import { onMounted, ref, nextTick } from "vue";
import type { RoomDetailInterface } from "@/api/search/types";
import { useMap } from "@/hooks/useMap";
import poiMarkerRed from "@/assets/poi-marker-red.png";
import ApartmentCard from "@/components/ApartmentCard/ApartmentCard.vue";
import { useRouter, useRoute } from "vue-router";

const router = useRouter();
const route = useRoute();
const roomDetailInfo = ref<RoomDetailInterface>({} as RoomDetailInterface);

const getRoomDetailHandle = async () => {
  const { data } = await getRoomDetailById(route.query.id as string);
  roomDetailInfo.value = data;
  return data;
};

// Map
const { AMap, initMap } = useMap();

async function initMapPage(opts?: { lng: number; lat: number }) {
  if (!opts?.lng || !opts?.lat) return;
  
  // Wait for DOM to be ready
  await nextTick();
  
  const mapContainer = document.getElementById("container");
  if (!mapContainer) return;

  const map = new AMap.value.Map("container", {
    zoom: 16,
    center: [opts.lng, opts.lat],
    showIndoorMap: false,
    scrollWheel: false,
  });

  const icon = new AMap.value.Icon({
    size: new AMap.value.Size(25, 34),
    image: poiMarkerRed,
    imageSize: new AMap.value.Size(25, 34)
  });

  const marker = new AMap.value.Marker({
    icon: icon,
    position: [opts.lng, opts.lat],
    anchor: "bottom-center"
  });

  map.add(marker);
  map.setFitView();
}

const appointmentToViewHandle = () => {
  router.push({
    path: "/appointment",
    query: { 
      apartmentId: roomDetailInfo.value.apartmentId,
      roomId: roomDetailInfo.value.id 
    }
  });
};

onMounted(async () => {
  const data = await getRoomDetailHandle();
  await initMap();
  
  if (data?.apartmentItemVo?.longitude && data?.apartmentItemVo?.latitude) {
    await initMapPage({
      lng: +data.apartmentItemVo.longitude,
      lat: +data.apartmentItemVo.latitude
    });
  }
});
</script>

<style scoped lang="less">
.nav-bar-custom {
  --van-nav-bar-background: #ffffff;
  --van-nav-bar-title-text-color: #111827;
  --van-nav-bar-icon-color: #111827;
  border-bottom: 1px solid #f3f4f6;
  
  :deep(.van-nav-bar__title) {
    font-weight: 600;
    font-size: 18px;
  }
}

:deep(.van-tag--primary) {
  background: #eff6ff;
  color: #2563eb;
  border: none;
}
</style>
