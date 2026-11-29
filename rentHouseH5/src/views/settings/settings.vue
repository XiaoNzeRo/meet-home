<template>
  <div class="bg-gray-50 min-h-screen pb-safe">
    <!-- 头部 -->
    <van-nav-bar
      title="设置个人信息"
      left-arrow
      @click-left="router.back()"
      :border="false"
      class="bg-transparent"
    />

    <!-- 主要内容区 -->
    <div class="px-4 pt-2">
      <!-- 头像上传区域 -->
      <div class="bg-white rounded-2xl p-6 mb-4 shadow-sm flex flex-col items-center">
        <div class="relative group cursor-pointer" @click="handleAvatarClick">
          <van-image
            :src="currentAvatarUrl"
            round
            width="80px"
            height="80px"
            fit="cover"
            class="border-4 border-gray-50 shadow-inner"
          >
            <template v-slot:error>
              <img :src="getAvatarUrl()" alt="默认头像" class="w-full h-full object-cover" />
            </template>
            <template v-slot:loading>
              <van-loading type="spinner" size="24px" />
            </template>
          </van-image>
          
          <!-- 上传加载中 -->
          <div v-if="isUploading" class="absolute inset-0 bg-black/40 rounded-full flex items-center justify-center">
            <van-loading type="spinner" size="20px" color="#fff" />
          </div>
          
          <!-- 编辑图标 -->
          <div v-else class="absolute bottom-0 right-0 bg-blue-500 p-1.5 rounded-full shadow-md border-2 border-white">
            <van-icon name="photograph" size="14px" color="#fff" />
          </div>
        </div>
        <p class="text-xs text-gray-400 mt-3">点击头像可更换</p>
      </div>

      <!-- 表单区域 -->
      <div class="bg-white rounded-2xl shadow-sm overflow-hidden mb-6">
        <van-form @submit="handleSave">
          <van-cell-group :border="false">
            <van-field
              v-model.trim="settingsInfo.nickname"
              label="昵称"
              placeholder="请输入昵称"
              input-align="right"
              :border="true"
              class="py-4"
            />
            <van-field
              v-model.trim="settingsInfo.phone"
              name="phone"
              type="tel"
              label="手机号码"
              placeholder="请输入手机号码"
              input-align="right"
              :border="true"
              class="py-4"
              :rules="[
                {
                  pattern: /^1([3589]\d|4[5-9]|6[1-2,4-7]|7[0-8])\d{8}$/,
                  message: '请正确填写手机号码'
                }
              ]"
            />
            <van-field
              v-model.trim="settingsInfo.email"
              name="email"
              type="email"
              label="邮箱"
              placeholder="请输入邮箱地址"
              input-align="right"
              :border="true"
              class="py-4"
              :rules="[
                {
                  pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
                  message: '请正确填写邮箱地址'
                }
              ]"
            />
            <van-field
              v-model.trim="settingsInfo.identificationNumber"
              name="identificationNumber"
              label="身份证"
              placeholder="请输入身份证号码"
              input-align="right"
              :border="false"
              class="py-4"
              :rules="[
                {
                  pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/,
                  message: '请正确填写身份证号码'
                }
              ]"
            />
          </van-cell-group>
        </van-form>
      </div>

      <!-- 保存按钮 -->
      <div class="mt-8">
        <van-button
          type="primary"
          block
          round
          :loading="isSaving"
          @click="handleSave"
          class="!h-12 !text-base !font-medium !shadow-lg shadow-blue-500/30"
        >
          {{ isSaving ? "保存中..." : "保存修改" }}
        </van-button>
      </div>
    </div>

    <!-- 隐藏的文件输入 -->
    <input
      ref="fileInputRef"
      type="file"
      accept="image/*"
      class="hidden"
      @change="handleFileChange"
    />
  </div>
</template>

<script setup lang="ts" name="Settings">
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "@/store/modules/user";
import { saveOrUpdateUserInfo } from "@/api/user";
import { uploadFile } from "@/api/file";
import { getAvatarUrl } from "@/utils/avatar";
import { showSuccessToast, showFailToast } from "vant";
import type { UserInfoInterface } from "@/api/user/types";
import "vant/es/nav-bar/style";
import "vant/es/cell/style";
import "vant/es/cell-group/style";
import "vant/es/field/style";
import "vant/es/button/style";
import "vant/es/image/style";
import "vant/es/icon/style";
import "vant/es/loading/style";
import "vant/es/form/style";

const router = useRouter();
const userStore = useUserStore();
const fileInputRef = ref<HTMLInputElement>();
const isSaving = ref(false);
const isUploading = ref(false);

// 设置信息
const settingsInfo = ref<Partial<UserInfoInterface>>({
  nickname: "",
  phone: "",
  email: "",
  avatarUrl: "",
  identificationNumber: ""
});

// 当前头像URL
const currentAvatarUrl = computed(() => {
  return getAvatarUrl(settingsInfo.value.avatarUrl || userStore.userInfo?.avatarUrl);
});

// 点击头像
function handleAvatarClick() {
  fileInputRef.value?.click();
}

// 文件选择变化
async function handleFileChange(event: Event) {
  const target = event.target as HTMLInputElement;
  const file = target.files?.[0];
  
  if (!file) {
    return;
  }

  // 验证文件类型
  if (!file.type.startsWith("image/")) {
    showFailToast("请选择图片文件");
    return;
  }

  // 验证文件大小 (限制为5MB)
  if (file.size > 5 * 1024 * 1024) {
    showFailToast("图片大小不能超过5MB");
    return;
  }

  isUploading.value = true;

  try {
    // 上传文件
    const response = await uploadFile(file);
    if (response.data) {
      // 更新头像URL
      settingsInfo.value.avatarUrl = response.data;
      showSuccessToast("头像上传成功");
    } else {
      showFailToast("头像上传失败");
    }
  } catch (error: any) {
    console.error("上传失败:", error);
    showFailToast(error?.message || "头像上传失败，请重试");
  } finally {
    isUploading.value = false;
    // 清空文件输入，以便可以重复选择同一文件
    if (target) {
      target.value = "";
    }
  }
}

// 保存设置
async function handleSave() {
  if (isSaving.value || isUploading.value) {
    return;
  }

  isSaving.value = true;

  try {
    // 合并用户ID（如果存在）
    const updateData: Partial<UserInfoInterface> = {
      ...settingsInfo.value,
      id: userStore.userInfo?.id
    };

    console.log(updateData);

    await saveOrUpdateUserInfo(updateData);
    
    // 刷新用户信息
    await userStore.GetInfoAction();
    
    showSuccessToast("保存成功");
    
    // 延迟返回，让用户看到成功提示
    setTimeout(() => {
      router.back();
    }, 1000);
  } catch (error: any) {
    console.error("保存失败:", error);
    showFailToast(error?.message || "保存失败，请重试");
  } finally {
    isSaving.value = false;
  }
}

// 初始化数据
onMounted(() => {
  userStore.GetInfoAction().then(() => {
    // 加载用户信息到表单
    if (userStore.userInfo) {
      settingsInfo.value = {
        nickname: userStore.userInfo.nickname || "",
        phone: userStore.userInfo.phone || "",
        email: userStore.userInfo.email || "",
        avatarUrl: userStore.userInfo.avatarUrl || "",
        identificationNumber: userStore.userInfo.identificationNumber || ""
      };
    }
  });
});
</script>

<style scoped lang="less">
// 大部分样式已通过 Tailwind 类实现
// 覆盖 Vant Field 默认样式，增加舒适度
:deep(.van-field__label) {
  color: #64748b;
  font-weight: 500;
}
</style>
