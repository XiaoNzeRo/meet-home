<template>
  <div class="bg-gray-50 min-h-screen pb-20 relative overflow-hidden">
    <div class="absolute top-0 left-0 w-full h-[260px] bg-gradient-to-b from-blue-50 to-transparent z-0"></div>
    <div class="absolute -top-20 -right-20 w-60 h-60 bg-blue-100 rounded-full blur-3xl opacity-50 z-0"></div>
    <div class="absolute top-10 -left-10 w-40 h-40 bg-teal-100 rounded-full blur-3xl opacity-50 z-0"></div>

    <div class="relative z-10 pt-[60px] pb-[30px] flex flex-col items-center">
      <div class="relative">
        <van-image
          class="shadow-xl ring-4 ring-white"
          @click="showImagePreview([userAvatarUrl])"
          round
          width="90px"
          height="90px"
          fit="cover"
          :src="userAvatarUrl"
        >
          <template #error>
            <div class="w-full h-full bg-gray-100 flex items-center justify-center">
              <van-icon name="user-o" size="30" color="#ccc" />
            </div>
          </template>
        </van-image>
        <div
          class="absolute bottom-0 right-0 bg-white p-1.5 rounded-full shadow-md cursor-pointer text-gray-500"
          @click="router.push('/settings')"
        >
          <van-icon name="edit" size="14" />
        </div>
      </div>

      <div class="mt-6 text-center">
        <h2 class="text-2xl font-bold text-gray-900 tracking-tight">
          {{ userStore.userInfo?.nickname || "未登录" }}
        </h2>
        <p class="text-sm text-gray-500 mt-1.5 font-medium tracking-wide">
          {{ userStore.userInfo?.phone || "欢迎来到寓见" }}
        </p>
      </div>
    </div>

    <div class="relative z-10 px-4 space-y-4">
      <div class="bg-white rounded-2xl shadow-sm p-6">
        <div class="flex items-center justify-between mb-6">
          <h3 class="text-base font-bold text-gray-900">我的服务</h3>
        </div>
        <div class="grid grid-cols-3 gap-6">
          <div
            v-for="item in serviceList"
            :key="item.path"
            class="flex flex-col items-center justify-center py-1 group active:scale-95 transition-all"
            @click="router.push(item.path)"
          >
            <div
              class="w-14 h-14 rounded-2xl bg-gray-50 flex items-center justify-center mb-3 group-hover:bg-blue-50 transition-colors border border-gray-100/50"
            >
              <SvgIcon :name="item.icon" size="28" />
            </div>
            <span class="text-[13px] text-gray-700 font-medium group-hover:text-gray-900">
              {{ item.name }}
            </span>
          </div>
        </div>
      </div>

      <div class="bg-white rounded-2xl shadow-sm overflow-hidden">
        <van-cell-group :border="false">
          <van-cell
            title="账户设置"
            is-link
            to="/settings"
            center
            class="py-5"
            title-class="text-[15px] font-medium text-gray-900 ml-1"
          >
            <template #icon>
              <div class="w-9 h-9 rounded-xl bg-orange-50 flex items-center justify-center mr-3">
                <van-icon name="setting-o" size="20" class="text-orange-500" />
              </div>
            </template>
          </van-cell>
        </van-cell-group>
      </div>

      <div class="mt-8">
        <van-button
          class="!h-[48px] !bg-white !text-red-500 !border-none !shadow-sm !rounded-xl !text-[15px] !font-medium"
          block
          @click="logoutHandle"
        >
          退出登录
        </van-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts" name="UserCenter">
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { showConfirmDialog, showImagePreview } from "vant";
import { getAvatarUrl } from "@/utils/avatar";
import { useUserStore } from "@/store/modules/user";

const router = useRouter();
const userStore = useUserStore();

const serviceList = ref([
  {
    icon: "预约",
    name: "我的预约",
    path: "/myAppointment"
  },
  {
    icon: "合同",
    name: "我的租约",
    path: "/myAgreement"
  },
  {
    icon: "历史",
    name: "浏览历史",
    path: "/browsingHistory"
  },
  {
    icon: "举报",
    name: "我的举报",
    path: "/reportHistory"
  }
]);

const userAvatarUrl = computed(() => {
  return getAvatarUrl(userStore.userInfo?.avatarUrl);
});

const logoutHandle = () => {
  showConfirmDialog({
    title: "提示",
    message: "确定要退出登录吗？",
    confirmButtonColor: "#1989fa"
  })
    .then(() => {
      userStore.Logout();
      router.replace("/");
    })
    .catch(() => {});
};

onMounted(() => {
  userStore.GetInfoAction();
});
</script>

<style scoped lang="less">
:deep(.van-cell) {
  background-color: transparent;
  &::after {
    left: 56px;
    right: 16px;
  }
}
</style>
