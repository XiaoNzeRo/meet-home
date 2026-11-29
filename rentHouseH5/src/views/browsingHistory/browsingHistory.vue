<template>
  <div class="min-h-screen bg-gray-50 pb-safe">
    <!-- 顶部导航 -->
    <van-nav-bar
      title="浏览历史"
      fixed
      placeholder
      class="nav-bar-custom"
    />

    <PullDownRefreshContainer
      :request="getHistoryListHandler"
      ref="pullDownRefreshContainerRef"
      class="min-h-[calc(100vh-46px)]"
    >
      <div class="px-4 py-4 space-y-4" v-if="roomList?.length">
        <div
          v-for="item in roomList"
          :key="item.id"
          class="bg-white rounded-xl overflow-hidden border border-gray-100 shadow-sm active:scale-[0.99] transition-transform duration-200 cursor-pointer relative"
          @click="goRoomDetail(item)"
        >
          <div class="flex p-3 gap-3">
            <!-- 图片 -->
            <div class="w-28 h-20 flex-shrink-0 rounded-lg overflow-hidden bg-gray-100 relative">
              <van-image
                class="w-full h-full object-cover"
                :src="item.graphVoList?.[0]?.url"
              >
                <template #error>
                  <div class="w-full h-full flex items-center justify-center bg-gray-50 text-gray-300">
                    <van-icon name="photo-fail" size="20" />
                  </div>
                </template>
                <template #loading>
                  <div class="w-full h-full flex items-center justify-center bg-gray-50">
                    <van-loading type="spinner" size="16" />
                  </div>
                </template>
              </van-image>
            </div>

            <!-- 内容 -->
            <div class="flex-1 min-w-0 flex flex-col justify-between py-0.5">
              <div>
                <div class="flex justify-between items-start gap-2">
                  <h3 class="text-[15px] font-bold text-gray-900 leading-snug line-clamp-1">
                    {{ item.apartmentInfo.name }}
                  </h3>
                  <!-- 价格 -->
                  <div class="flex items-baseline text-blue-600 font-bold flex-shrink-0">
                    <span class="text-xs mr-0.5">¥</span>
                    <span class="text-base">{{ item.rent }}</span>
                    <span class="text-xs font-normal text-gray-400 ml-0.5">/月</span>
                  </div>
                </div>
                
                <div class="flex items-center gap-1.5 mt-1">
                  <span class="inline-flex items-center px-1.5 py-0.5 rounded bg-gray-50 text-[11px] text-gray-500 border border-gray-100">
                    {{ item.roomNumber }}房间
                  </span>
                  <div class="text-[11px] text-gray-400 truncate flex items-center">
                    <van-icon name="location-o" class="mr-0.5" />
                    {{ item.apartmentInfo.districtName }}
                  </div>
                </div>
              </div>

              <!-- 底部时间 -->
              <div class="flex items-center justify-between mt-2 pt-2 border-t border-gray-50">
                <span class="text-[11px] text-gray-400">上次浏览</span>
                <span class="text-[11px] text-gray-500 font-medium font-mono">
                  {{ item.browseTime }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <van-empty 
        v-else-if="!loading"
        description="暂无浏览记录" 
        image="search"
        class="bg-transparent mt-10"
      >
        <template #bottom>
          <div class="text-gray-400 text-sm">去首页看看吧</div>
        </template>
      </van-empty>
    </PullDownRefreshContainer>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { getHistoryList } from "@/api/search";
import PullDownRefreshContainer from "@/components/PullDownRefreshContainer/PullDownRefreshContainer.vue";
import type { ReqPage } from "@/api/types";
import type { RoomInterface } from "@/api/search/types";

const router = useRouter();
const pullDownRefreshContainerRef = ref<InstanceType<typeof PullDownRefreshContainer>>();
const loading = ref(true);

type RoomInterfaceWithBrowseTime = RoomInterface & { browseTime: string };
const roomList = ref<RoomInterfaceWithBrowseTime[]>([]);

const goRoomDetail = (item: RoomInterfaceWithBrowseTime) => {
  router.push({
    path: "/roomDetail",
    query: { id: item.id }
  });
};

async function getHistoryListHandler(pageInfo: ReqPage) {
  try {
    loading.value = true;
    let { data } = await getHistoryList(pageInfo);
    
    let targetRecords = data.records.map(item => {
      return {
        id: item.roomId,
        roomNumber: item.roomNumber,
        rent: item.rent,
        graphVoList: item.roomGraphVoList,
        labelInfoList: [],
        apartmentInfo: {
          name: item.apartmentName || "",
          provinceName: item.provinceName || "",
          cityName: item.cityName || "",
          districtName: item.districtName || ""
        },
        browseTime: item.browseTime
      };
    }) as unknown as RoomInterfaceWithBrowseTime[];

    if (pageInfo.current === 1) {
      roomList.value = targetRecords;
    } else {
      roomList.value = [...roomList.value, ...targetRecords];
    }
    
    pullDownRefreshContainerRef.value?.setFinished(
      roomList.value.length >= data.total
    );
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped lang="less">
.nav-bar-custom {
  --van-nav-bar-background: #ffffff;
  --van-nav-bar-title-text-color: #111827;
  border-bottom: 1px solid #f3f4f6;
  
  :deep(.van-nav-bar__title) {
    font-weight: 600;
    font-size: 16px;
  }
}
</style>
