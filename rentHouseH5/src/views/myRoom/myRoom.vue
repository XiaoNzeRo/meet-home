<template>
  <div class="bg-gray-50 min-h-screen pb-20">
    <!-- 顶部背景 -->
    <div class="relative w-full h-[200px]">
      <van-image
        :src="bgImgUrl"
        width="100%"
        height="100%"
        fit="cover"
        class="block"
      >
        <template v-slot:error>
          <div class="w-full h-full bg-gray-100 flex items-center justify-center text-gray-400">
            加载失败
          </div>
        </template>
        <template v-slot:loading>
          <div class="w-full h-full flex items-center justify-center bg-gray-50">
            <van-loading type="spinner" size="20" />
          </div>
        </template>
      </van-image>
      <!-- 顶部文字内容 -->
      <div class="absolute bottom-8 left-5 text-white z-10">
        <h1 class="text-[28px] font-bold tracking-wide mb-2">我的房间</h1>
        <p class="text-sm opacity-90 font-light">便捷生活，轻松管理</p>
      </div>
      <!-- 渐变遮罩，增强文字可读性 -->
      <div class="absolute inset-0 bg-gradient-to-t from-black/40 to-transparent pointer-events-none"></div>
    </div>

    <!-- 主要内容区 -->
    <div class="relative -mt-5 px-4 z-20">
      <!-- 服务网格 -->
      <div class="bg-white rounded-2xl shadow-sm p-5 mb-4">
        <div class="flex items-center justify-between mb-5">
          <h2 class="text-lg font-bold text-gray-800 flex items-center">
            <span class="w-1 h-5 bg-blue-500 rounded-full mr-3"></span>
            生活服务
          </h2>
        </div>
        
        <div class="grid grid-cols-4 gap-y-8">
          <div
            v-for="item in navList"
            :key="item.name"
            class="flex flex-col items-center group active:scale-95 transition-all duration-200"
            @click="handleNavClick(item)"
          >
            <div class="w-[56px] h-[56px] rounded-[20px] bg-blue-50 flex items-center justify-center mb-2.5 group-hover:bg-blue-100 transition-colors duration-300">
              <SvgIcon :name="item.icon" size="32" />
            </div>
            <span class="text-[13px] text-gray-600 font-medium group-hover:text-gray-900 tracking-tight">{{ item.name }}</span>
          </div>
        </div>
      </div>

      <!-- 智能助手/提示卡片 -->
      <div class="bg-gradient-to-br from-blue-500 to-blue-600 rounded-2xl p-6 text-white shadow-blue-200 shadow-lg relative overflow-hidden">
        <div class="relative z-10">
          <h3 class="text-lg font-bold mb-1.5">智能管家</h3>
          <p class="text-[13px] text-blue-50 opacity-90 leading-relaxed">如有房屋报修或紧急情况，请点击上方报修服务</p>
        </div>
        <!-- 装饰背景圆 -->
        <div class="absolute -bottom-6 -right-6 w-24 h-24 bg-white/10 rounded-full blur-xl"></div>
        <div class="absolute top-0 right-0 w-16 h-16 bg-white/5 rounded-full blur-lg"></div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts" name="MyRoom">
import { ref } from "vue";
import bgImgUrl from "@/assets/my_room_bg.png";
import { useRouter } from "vue-router";
import { showToast } from "vant";

const router = useRouter();

const navList = ref([
  {
    icon: "物业费用出账",
    name: "交房租",
    path: "/rentOrders"
  },
  {
    icon: "电费",
    name: "交电费",
    path: "/electricOrders"
  },
  {
    icon: "水费",
    name: "交水费",
    path: "/waterOrders"
  },
  {
    icon: "物业报修",
    name: "报修",
    path: "/repair"
  }
]);

const handleNavClick = (item: { path: string, name: string }) => {
  if (item.path) {
    router.push(item.path);
  } else {
    showToast(`${item.name}功能即将上线`);
  }
};
</script>

<style lang="less" scoped>
// 既然主要使用 Tailwind，这里只需保留少量特定样式
</style>
