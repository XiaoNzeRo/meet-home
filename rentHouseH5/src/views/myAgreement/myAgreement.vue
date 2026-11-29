<template>
  <div class="min-h-screen bg-gray-50 pb-10">
    <!-- 顶部导航 -->
    <van-nav-bar
      title="我的租约"
      fixed
      placeholder
      class="border-b border-gray-100 shadow-none"
    />

    <van-skeleton class="mt-4" title avatar :row="3" :loading="!agreementList">
      <div class="px-4 py-4 space-y-4">
        <div
          v-for="item in agreementList"
          :key="item.id"
          class="bg-white rounded-xl overflow-hidden border border-gray-100 shadow-sm active:opacity-90 transition-opacity duration-200"
          @click="goAgreementDetail(item)"
        >
          <!-- 卡片头部：公寓名称与状态 -->
          <div class="px-4 py-3 flex justify-between items-center bg-white border-b border-gray-50">
            <div class="flex items-center gap-2 overflow-hidden">
              <h2 class="text-base font-bold text-gray-900 truncate">
                {{ item.apartmentName }}
              </h2>
              <span class="flex-shrink-0 text-xs text-gray-500 bg-gray-50 px-2 py-0.5 rounded border border-gray-100">
                {{ item.roomNumber }}房间
              </span>
            </div>
            <div class="flex-shrink-0 flex gap-1.5">
              <span 
                class="status-tag"
                :class="getSourceStyle(item.sourceType)"
              >
                {{ getLabelByValue(AgreementSourceMap, item.sourceType) }}
              </span>
              <span 
                class="status-tag"
                :class="getStatusStyle(item.leaseStatus)"
              >
                {{ getLabelByValue(AgreementStatusMap, item.leaseStatus) }}
              </span>
            </div>
          </div>

          <!-- 卡片主体：图片与详情 -->
          <div class="p-4 flex gap-4">
            <!-- 房间缩略图 -->
            <div class="w-24 h-24 flex-shrink-0 rounded-lg overflow-hidden bg-gray-50 border border-gray-100">
              <van-image
                class="w-full h-full object-cover"
                :src="item.roomGraphVoList?.[0]?.url"
              >
                <template #error>
                  <div class="w-full h-full flex items-center justify-center bg-gray-50">
                    <van-icon name="photo-fail" class="text-gray-300" size="24" />
                  </div>
                </template>
                <template #loading>
                  <div class="w-full h-full flex items-center justify-center bg-gray-50">
                    <van-loading type="spinner" size="20" />
                  </div>
                </template>
              </van-image>
            </div>

            <!-- 租约核心信息 -->
            <div class="flex-1 flex flex-col justify-center min-w-0">
              <div class="space-y-3">
                <div class="flex items-center text-[13px] text-gray-500">
                  <van-icon name="clock-o" class="mr-1.5 opacity-70" size="14" />
                  <span class="truncate">{{ item.leaseStartDate }} 至 {{ item.leaseEndDate }}</span>
                </div>
                <div class="flex items-baseline text-gray-900">
                  <span class="text-xs font-medium mr-0.5 opacity-70 italic">¥</span>
                  <span class="text-xl font-bold tracking-tight">{{ item.rent }}</span>
                  <span class="text-xs text-gray-400 ml-1">/ 月</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 卡片底部：操作按钮 -->
          <div 
            class="px-4 py-3 bg-gray-50/30 border-t border-gray-50 flex justify-end gap-3"
            v-if="hasActions(item)"
            @click.stop
          >
            <!-- 续约/修改续约 -->
            <button
              v-if="Number(item.leaseStatus) === AgreementStatus.SIGNED"
              class="btn-secondary"
              @click="goAgreementDetail(item, { isEdit: true, isRenew: true, isAdd: true })"
            >
              续约
            </button>
            <button
              v-if="Number(item.leaseStatus) === AgreementStatus.RENEW_TO_BE_CONFIRMED"
              class="btn-secondary"
              @click="goAgreementDetail(item, { isRenew: true, isEdit: true, isAdd: false })"
            >
              修改续约
            </button>

            <!-- 确认/支付 -->
            <button
              v-if="Number(item.leaseStatus) === AgreementStatus.WAITING"
              class="btn-primary"
              @click="goAgreementDetail(item, { isEdit: true, isConfirm: true })"
            >
              确认签约
            </button>
            <button
              v-if="Number(item.leaseStatus) === AgreementStatus.WAITING_PAYMENT"
              class="btn-primary"
              @click="goPayment(item)"
            >
              去付款
            </button>

            <!-- 退租 -->
            <button
              v-if="Number(item.leaseStatus) === AgreementStatus.SIGNED"
              class="btn-danger"
              @click="rentRefundHandle(item)"
            >
              退租
            </button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <van-empty 
        v-if="agreementList?.length === 0" 
        description="暂无有效租约" 
        image="search"
        class="bg-transparent"
      >
        <template #bottom>
          <div class="text-gray-400 text-sm">去发现心仪的房源吧</div>
        </template>
      </van-empty>
    </van-skeleton>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import type { AgreementItemInterface } from "@/api/search/types";
import { getMyAgreementList, saveOrUpdateAgreement } from "@/api/search";
import { getPendingOrderByAgreementId } from "@/api/payment";
import { showConfirmDialog, showToast } from "vant";
import {
  AgreementSource,
  AgreementSourceMap,
  AgreementStatus,
  AgreementStatusMap,
  getLabelByValue
} from "@/enums/constEnums";

const router = useRouter();
const agreementList = ref<AgreementItemInterface[]>();

const getAgreementListHandle = async () => {
  try {
    const { data } = await getMyAgreementList();
    agreementList.value = data || [];
  } catch (error) {
    console.error(error);
    agreementList.value = [];
  }
};

const goAgreementDetail = (item: AgreementItemInterface, query: object = {}) => {
  router.push({
    path: "/agreement",
    query: { id: item.id, ...query }
  });
};

const rentRefundHandle = (item: AgreementItemInterface) => {
  showConfirmDialog({
    title: "提前退租确认",
    message: "您确定要提交退租申请吗？提交后需由房东确认，如有疑问可咨询客服。",
    confirmButtonText: "确定退租",
    cancelButtonText: "我再想想",
    confirmButtonColor: "#ef4444"
  })
    .then(async () => {
      await saveOrUpdateAgreement({
        id: item.id,
        status: AgreementStatus.TO_BE_CONFIRMED
      });
      showToast({ type: "success", message: "申请已提交" });
      item.leaseStatus = AgreementStatus.TO_BE_CONFIRMED;
    })
    .catch(() => {});
};

const goPayment = async (item: AgreementItemInterface) => {
  try {
    const { data } = await getPendingOrderByAgreementId(item.id);
    if (!data?.orderNo) {
      showToast("未找到待支付账单");
      return;
    }
    router.push({
      path: "/payment",
      query: { orderNo: data.orderNo }
    });
  } catch (error) {
    showToast("账单获取失败");
  }
};

// 状态样式
const getStatusStyle = (status: AgreementStatus | number | string) => {
  const val = Number(status);
  switch (val) {
    case AgreementStatus.SIGNED:
      return "text-green-600 bg-green-50/80";
    case AgreementStatus.WAITING:
    case AgreementStatus.RENEW_TO_BE_CONFIRMED:
      return "text-blue-600 bg-blue-50/80";
    case AgreementStatus.WAITING_PAYMENT:
      return "text-orange-600 bg-orange-50/80";
    default:
      return "text-gray-500 bg-gray-100/80";
  }
};

// 来源样式
const getSourceStyle = (source: AgreementSource | number | string) => {
  return Number(source) === AgreementSource.RENEW
    ? "text-blue-500 bg-white border-blue-100"
    : "text-gray-500 bg-white border-gray-100";
};

// 是否显示按钮
const hasActions = (item: AgreementItemInterface) => {
  const status = Number(item.leaseStatus);
  return [
    AgreementStatus.SIGNED,
    AgreementStatus.WAITING,
    AgreementStatus.RENEW_TO_BE_CONFIRMED,
    AgreementStatus.WAITING_PAYMENT
  ].includes(status);
};

onMounted(async () => {
  await getAgreementListHandle();
});
</script>

<style scoped lang="less">
/* 基础组件样式覆盖 */
:deep(.van-nav-bar__title) {
  font-weight: 600;
  font-size: 16px;
  color: #111827;
}

/* 标签通用样式 */
.status-tag {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 500;
  line-height: 1.2;
}

/* 按钮样式 */
.btn-primary, .btn-secondary, .btn-danger {
  padding: 7px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  border: 1px solid transparent;
  transition: all 0.2s;
  cursor: pointer;
  outline: none;
}

.btn-primary {
  background-color: #2563eb;
  color: white;
  border-color: #2563eb;
  box-shadow: 0 1px 2px rgba(37, 99, 235, 0.1);
}
.btn-primary:active {
  background-color: #1d4ed8;
}

.btn-secondary {
  background-color: white;
  color: #2563eb;
  border-color: #dbeafe;
}
.btn-secondary:active {
  background-color: #eff6ff;
  border-color: #bfdbfe;
}

.btn-danger {
  background-color: white;
  color: #ef4444;
  border-color: #fee2e2;
}
.btn-danger:active {
  background-color: #fef2f2;
  border-color: #fecaca;
}

/* 覆盖 Vant Skeleton 样式 */
:deep(.van-skeleton__avatar) {
  border-radius: 8px;
}
</style>
