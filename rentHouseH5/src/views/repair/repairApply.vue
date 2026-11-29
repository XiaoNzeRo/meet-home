<template>
  <div class="min-h-screen bg-gray-50 pb-16">
    <van-nav-bar
      title="发起报修"
      fixed
      placeholder
      left-arrow
      @click-left="router.back()"
      class="border-b border-gray-100 shadow-none"
    />

    <!-- 顶部提示卡片 -->
    <div class="px-4 pt-4">
      <div class="rounded-2xl p-4 bg-gradient-to-br from-blue-600 to-blue-500 text-white shadow-blue-200 shadow-lg">
        <div class="text-base font-semibold tracking-wide">报修指引</div>
        <div class="text-xs mt-1 opacity-90">
          请填写真实信息并上传清晰照片，便于维修人员快速定位问题。
        </div>
      </div>
    </div>

    <!-- 表单区域 -->
    <div class="px-4 py-4 space-y-4">
      <!-- 租约/房间信息 -->
      <div class="bg-white rounded-2xl p-4 shadow-sm border border-gray-100">
        <div class="text-sm font-semibold text-gray-900 mb-3">房间信息</div>
        <van-field
          v-model="leaseDisplay"
          label="租约"
          readonly
          is-link
          label-width="64px"
          placeholder="请选择租约"
          @click="showLeasePicker = true"
        />
        <van-field
          v-model="contactName"
          label="姓名"
          label-width="64px"
          placeholder="请输入联系人姓名"
        />
        <van-field
          v-model="contactPhone"
          label="电话"
          label-width="64px"
          placeholder="请输入联系人电话"
          type="tel"
        />

        <!-- 无有效租约提示 -->
        <div v-if="!loading && leaseOptions.length === 0" class="mt-3 text-xs text-red-500">
          当前暂无有效租约，暂无法发起报修。
        </div>
      </div>

      <!-- 故障信息 -->
      <div class="bg-white rounded-2xl p-4 shadow-sm border border-gray-100">
        <div class="text-sm font-semibold text-gray-900 mb-3">故障信息</div>
        <van-field
          v-model="categoryDisplay"
          label="类别"
          readonly
          is-link
          label-width="64px"
          placeholder="请选择故障类别"
          @click="showCategoryPicker = true"
        />
        <div class="mt-2 flex justify-end">
          <button
            class="flex items-center gap-1 text-xs text-blue-600 bg-blue-50 px-3 py-1.5 rounded-lg border border-blue-100 disabled:opacity-60"
            :disabled="aiRecognizing"
            @click="openAiImagePicker"
          >
            <van-icon name="photo-o" size="14" />
            {{ aiRecognizing ? "识别中..." : "AI识别类别" }}
          </button>
          <input
            ref="aiImageInputRef"
            type="file"
            accept="image/*"
            class="hidden"
            @change="handleAiImageChange"
          />
        </div>
        <van-field
          v-model="form.description"
          label="描述"
          label-width="64px"
          type="textarea"
          rows="3"
          maxlength="200"
          show-word-limit
          placeholder="请描述具体问题（如：客厅日光灯闪烁）"
        />
        <div class="mt-3">
          <div class="text-xs text-gray-500 mb-2">上传照片（至少1张）</div>
          <ImageUploader v-model="form.imageUrls" :max-count="6" />
        </div>
      </div>

      <!-- 上门时间 -->
      <div class="bg-white rounded-2xl p-4 shadow-sm border border-gray-100">
        <div class="text-sm font-semibold text-gray-900 mb-3">上门时间</div>
        <van-field
          v-model="preferredTimeDisplay"
          label="时间"
          readonly
          is-link
          label-width="64px"
          placeholder="请选择方便上门时间"
          @click="openTimePicker"
        />
      </div>

      <!-- 提交按钮 -->
      <div class="pt-2">
        <LoadingButton
          class="!h-[48px] !rounded-xl !bg-blue-600 !border-none !text-white shadow-lg shadow-blue-200"
          block
          :disabled="leaseOptions.length === 0"
          :loadingClick="submitHandle"
        >
          提交报修
        </LoadingButton>
      </div>
    </div>

    <!-- 租约选择 -->
    <van-popup v-model:show="showLeasePicker" position="bottom">
      <van-picker
        title="选择租约"
        :columns="leaseColumns"
        @confirm="onConfirmLease"
        @cancel="showLeasePicker = false"
      />
    </van-popup>

    <!-- 类别选择 -->
    <van-popup v-model:show="showCategoryPicker" position="bottom" round>
      <van-cascader
        title="选择故障类别"
        :options="categoryOptions"
        @close="showCategoryPicker = false"
        @finish="onConfirmCategory"
      />
    </van-popup>

    <!-- 时间选择（Vant 4.x 使用 DatePicker + TimePicker 组合） -->
    <van-popup v-model:show="showTimePicker" position="bottom" round>
      <van-date-picker
        v-if="!showTimePart"
        v-model="preferredDate"
        title="选择日期"
        :min-date="minDate"
        :max-date="maxDate"
        @confirm="onConfirmDate"
        @cancel="showTimePicker = false"
      />
      <van-time-picker
        v-else
        v-model="preferredTime"
        title="选择时间"
        :columns-type="['hour', 'minute']"
        @confirm="onConfirmTime"
        @cancel="showTimePart = false"
      />
    </van-popup>
  </div>
</template>

<script setup lang="ts" name="RepairApply">
import { computed, onMounted, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { showConfirmDialog, showToast } from "vant";
import dayjs from "dayjs";
import LoadingButton from "@/components/LoadingButton/LoadingButton.vue";
import ImageUploader from "@/components/ImageUploader/ImageUploader.vue";
import {
  applyRepair,
  getRepairCategoryTree,
  getRepairLeaseOptions
} from "@/api/repair";
import { aiRepairImageSuggest } from "@/api/ai";
import type {
  RepairApplyParams,
  RepairCategoryTree,
  RepairLeaseOption
} from "@/api/repair/types";
import type { RepairCategorySuggestion } from "@/api/ai/types";

const router = useRouter();
const loading = ref(true);

// 表单数据
const form = reactive<RepairApplyParams>({
  leaseAgreementId: 0,
  categoryId: 0,
  description: "",
  imageUrls: [],
  preferredVisitTime: "",
  contactName: "",
  contactPhone: ""
});

// 租约数据
const leaseOptions = ref<RepairLeaseOption[]>([]);
const showLeasePicker = ref(false);
const leaseColumns = computed(() =>
  leaseOptions.value.map(item => ({
    text: `${item.apartmentName} · ${item.roomNumber}房`,
    value: item.leaseAgreementId
  }))
);

// 类别数据（树）
const categoryTree = ref<RepairCategoryTree[]>([]);
const showCategoryPicker = ref(false);
const categoryOptions = computed(() => {
  const build = (list: RepairCategoryTree[]): any[] =>
    list.map(item => {
      const node: any = {
        text: item.name,
        value: item.id
      };
      // 仅在有子节点时才设置 children，避免空数组导致 cascader 认为还有下一级
      if (item.children && item.children.length > 0) {
        node.children = build(item.children);
      }
      return node;
    });
  return build(categoryTree.value);
});

// 上门时间（Vant 4.x 使用 DatePicker + TimePicker 组合）
const showTimePicker = ref(false);
const showTimePart = ref(false); // 控制显示日期还是时间选择器
// 日期选择器：字符串数组格式 ['year', 'month', 'day']
const now = new Date();
const preferredDate = ref<string[]>([
  String(now.getFullYear()),
  String(now.getMonth() + 1),
  String(now.getDate())
]);
// 时间选择器：字符串数组格式 ['hour', 'minute']
const preferredTime = ref<string[]>([
  String(now.getHours()).padStart(2, '0'),
  String(now.getMinutes()).padStart(2, '0')
]);
const minDate = new Date();
const maxDate = dayjs().add(30, "day").toDate();

// 展示文本
const leaseDisplay = computed(() => {
  const target = leaseOptions.value.find(
    item => item.leaseAgreementId === form.leaseAgreementId
  );
  if (!target) return "";
  return `${target.apartmentName} · ${target.roomNumber}房`;
});

const categoryDisplay = ref("");
const preferredTimeDisplay = computed(() => {
  return form.preferredVisitTime
    ? dayjs(form.preferredVisitTime).format("YYYY-MM-DD HH:mm")
    : "";
});

// 联系人字段（单独引用方便双向绑定）
const contactName = ref("");
const contactPhone = ref("");

// AI 识别类别相关
const aiRecognizing = ref(false);
const aiImageInputRef = ref<HTMLInputElement>();
const AI_MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5MB

// 触发图片选择
const openAiImagePicker = () => {
  if (aiRecognizing.value) {
    return;
  }
  aiImageInputRef.value?.click();
};

// 读取图片为 Base64
const readImageAsBase64 = (file: File): Promise<string> => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result || ""));
    reader.onerror = () => reject(new Error("读取图片失败"));
    reader.readAsDataURL(file);
  });
};

// 选择图片后进行 AI 识别
const handleAiImageChange = async (event: Event) => {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  if (!file.type.startsWith("image/")) {
    showToast("请选择图片文件");
    input.value = "";
    return;
  }
  if (file.size > AI_MAX_IMAGE_SIZE) {
    showToast("图片大小不能超过5MB");
    input.value = "";
    return;
  }

  if (!categoryTree.value || categoryTree.value.length === 0) {
    showToast("报修类别未加载完成，请稍后再试");
    input.value = "";
    return;
  }

  aiRecognizing.value = true;
  try {
    const base64 = await readImageAsBase64(file);
    const res = await aiRepairImageSuggest({
      imageBase64: base64,
      imageMimeType: file.type || "image/jpeg"
    });
    const suggestion = res.data as RepairCategorySuggestion | undefined;
    if (suggestion && suggestion.success && suggestion.categoryId) {
      applyCategorySuggestion(suggestion);
      showToast(`已自动选择：${suggestion.fullName || "报修类别"}`);
    } else {
      showToast(suggestion?.message || "识别失败，请手动选择类别");
    }
  } catch (error) {
    console.error("AI识别失败:", error);
    showToast("识别失败，请稍后重试");
  } finally {
    aiRecognizing.value = false;
    input.value = "";
  }
};

// 根据建议自动选中类别
const applyCategorySuggestion = (suggestion: RepairCategorySuggestion) => {
  const path = findCategoryPath(categoryTree.value, suggestion.categoryId || 0);
  if (path && path.length > 0) {
    form.categoryId = suggestion.categoryId || 0;
    categoryDisplay.value = path.map(item => item.name).join(" / ");
  }
};

// 查找类别路径（用于拼接展示名称）
const findCategoryPath = (
  list: RepairCategoryTree[],
  targetId: number
): RepairCategoryTree[] | null => {
  for (const item of list) {
    if (item.id === targetId) {
      return [item];
    }
    if (item.children && item.children.length > 0) {
      const childPath = findCategoryPath(item.children, targetId);
      if (childPath) {
        return [item, ...childPath];
      }
    }
  }
  return null;
};

// 监听租约选择，自动填充联系人信息
watch(
  () => form.leaseAgreementId,
  (leaseId) => {
    const target = leaseOptions.value.find(
      item => item.leaseAgreementId === leaseId
    );
    if (target) {
      contactName.value = target.contactName || "";
      contactPhone.value = target.contactPhone || "";
    }
  },
  { immediate: true }
);

// 同步联系人字段到表单
watch([contactName, contactPhone], () => {
  form.contactName = contactName.value;
  form.contactPhone = contactPhone.value;
});

// 租约选择确认
const onConfirmLease = (data: { selectedOptions: any[] }) => {
  const selected = data.selectedOptions[0];
  form.leaseAgreementId = selected?.value || 0;
  showLeasePicker.value = false;
};

// 类别选择确认
const onConfirmCategory = (data: { selectedOptions: any[] }) => {
  const selected = data.selectedOptions;
  if (selected && selected.length > 0) {
    form.categoryId = selected[selected.length - 1].value;
    categoryDisplay.value = selected.map(item => item.text).join(" / ");
  }
  showCategoryPicker.value = false;
};

// 打开时间选择器时，如果有已选时间则初始化
const openTimePicker = () => {
  showTimePart.value = false; // 先显示日期选择器
  if (form.preferredVisitTime) {
    const date = dayjs(form.preferredVisitTime).toDate();
    preferredDate.value = [
      String(date.getFullYear()),
      String(date.getMonth() + 1),
      String(date.getDate())
    ];
    preferredTime.value = [
      String(date.getHours()).padStart(2, '0'),
      String(date.getMinutes()).padStart(2, '0')
    ];
  }
  showTimePicker.value = true;
};

// 日期选择确认
const onConfirmDate = (value: { selectedValues: string[] }) => {
  const [year, month, day] = value.selectedValues;
  preferredDate.value = [year, month, day];
  // 切换到时间选择器
  showTimePart.value = true;
};

// 时间选择确认（Vant 4.x TimePicker 返回字符串数组：['hour', 'minute']）
const onConfirmTime = (value: { selectedValues: string[] }) => {
  const [hour, minute] = value.selectedValues;
  preferredTime.value = [hour, minute];
  // 组合日期和时间
  const [year, month, day] = preferredDate.value;
  const date = new Date(
    parseInt(year),
    parseInt(month) - 1,
    parseInt(day),
    parseInt(hour) || 0,
    parseInt(minute) || 0
  );
  form.preferredVisitTime = dayjs(date).format("YYYY-MM-DD HH:mm:ss");
  showTimePicker.value = false;
  showTimePart.value = false; // 重置状态
};

// 表单校验
const validateForm = () => {
  if (!form.leaseAgreementId) return "请选择租约";
  if (!form.contactName) return "请填写联系人姓名";
  if (!form.contactPhone) return "请填写联系人电话";
  if (!form.categoryId) return "请选择故障类别";
  if (!form.description) return "请填写问题描述";
  if (!form.preferredVisitTime) return "请选择上门时间";
  if (!form.imageUrls || form.imageUrls.length < 1) return "请至少上传一张图片";
  return "";
};

// 提交
const submitHandle = async () => {
  const error = validateForm();
  if (error) {
    showToast(error);
    return;
  }

  await showConfirmDialog({
    title: "确认提交",
    message: "请确认报修信息填写无误，提交后将进入审核流程。"
  });

  try {
    await applyRepair(form);
    showToast({ type: "success", message: "提交成功" });
    router.replace("/repair");
  } catch (error) {
    console.error(error);
  }
};

// 初始化数据
const loadData = async () => {
  try {
    loading.value = true;
    const [leaseRes, categoryRes] = await Promise.all([
      getRepairLeaseOptions(),
      getRepairCategoryTree()
    ]);
    leaseOptions.value = leaseRes.data || [];
    categoryTree.value = categoryRes.data || [];

    // 默认选中第一个租约
    if (leaseOptions.value.length > 0) {
      form.leaseAgreementId = leaseOptions.value[0].leaseAgreementId;
    }
  } catch (error) {
    console.error(error);
    showToast("加载报修基础数据失败");
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadData();
});
</script>

<style scoped lang="less">
/* 兼容 Vant 表单行距 */
:deep(.van-field__label) {
  font-size: 13px;
  color: #6b7280;
}
</style>
