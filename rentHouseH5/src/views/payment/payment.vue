<template>
  <van-skeleton :row="15" :loading="loading">
    <div class="page-container min-h-[100vh] py-[15px]">
      <!-- 订单信息卡片 -->
      <div class="main-container">
        <div class="rounded-xl shadow overflow-hidden bg-white p-[15px]">
          <!-- 房间信息 -->
          <div class="flex items-center mb-[15px]">
            <van-image
              class="w-[80px] h-[60px] rounded-lg overflow-hidden mr-[10px]"
              :src="orderInfo.roomGraphUrl || ''"
              fit="cover"
            >
              <template v-slot:error>加载失败</template>
              <template v-slot:loading>
                <van-loading type="spinner" size="20" />
              </template>
            </van-image>
            <div>
              <div class="font-bold text-[15px]">
                {{ orderInfo.apartmentName }} {{ orderInfo.roomNumber }}房间
              </div>
              <div class="text-[12px] text-gray-500 mt-[3px]">
                {{ getLabelByValue(PayBizTypeMap, orderInfo.bizType) }}
              </div>
            </div>
          </div>

          <!-- 分割线 -->
          <van-divider />

          <!-- 订单详情 -->
          <van-cell-group :border="false">
            <van-cell title="订单号" :value="orderInfo.orderNo" />
            <van-cell
              title="订单状态"
              :value="getLabelByValue(PayOrderStatusMap, orderInfo.status)"
            />
            <van-cell title="创建时间" :value="formatTime(orderInfo.createTime)" />
            <van-cell
              v-if="orderInfo.payTime"
              title="支付时间"
              :value="formatTime(orderInfo.payTime)"
            />
            <van-cell v-if="orderInfo.remark" title="备注" :value="orderInfo.remark" />
          </van-cell-group>

          <!-- 分割线 -->
          <van-divider />

          <!-- 金额 -->
          <div class="flex justify-between items-center py-[10px]">
            <span class="text-[14px]">应付金额</span>
            <div>
              <span class="text-red-500 text-[16px]">￥</span>
              <span class="text-red-500 text-[24px] font-bold">{{
                orderInfo.amount
              }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 已支付信息 -->
      <div
        v-if="orderInfo.status === PayOrderStatus.PAID"
        class="main-container mt-[15px]"
      >
        <div class="rounded-xl shadow overflow-hidden bg-white p-[15px]">
          <div class="flex items-center justify-center text-green-500">
            <van-icon name="checked" size="24" class="mr-[5px]" />
            <span class="text-[16px] font-bold">支付成功</span>
          </div>
          <div class="text-center text-[12px] text-gray-500 mt-[10px]">
            交易流水号：{{ orderInfo.mockTradeNo }}
          </div>
        </div>
      </div>

      <!-- 支付按钮 -->
      <div class="main-container mt-[20px]">
        <van-button
          v-if="orderInfo.status === PayOrderStatus.PENDING"
          type="primary"
          block
          round
          :loading="paying"
          @click="handlePayment"
        >
          模拟支付成功
        </van-button>
        <van-button
          v-else
          type="default"
          block
          round
          @click="goBack"
        >
          返回
        </van-button>
      </div>

      <!-- 提示信息 -->
      <div
        v-if="orderInfo.status === PayOrderStatus.PENDING"
        class="main-container mt-[15px]"
      >
        <div class="text-[12px] text-gray-400 text-center">
          点击上方按钮模拟支付成功，实际项目中将跳转至支付宝/微信支付
        </div>
      </div>
    </div>
  </van-skeleton>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { showToast, showSuccessToast } from "vant";
import { getPaymentOrderByOrderNo, mockPaySuccess } from "@/api/payment";
import type { PaymentOrderItemInterface } from "@/api/payment/types";
import {
  PayOrderStatus,
  PayOrderStatusMap,
  PayBizTypeMap,
  getLabelByValue
} from "@/enums/constEnums";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const paying = ref(false);
const orderInfo = ref<Partial<PaymentOrderItemInterface>>({});

// 获取订单详情
const getOrderDetail = async () => {
  const orderNo = route.query.orderNo as string;
  if (!orderNo) {
    showToast("订单号不存在");
    router.back();
    return;
  }

  loading.value = true;
  try {
    const { data } = await getPaymentOrderByOrderNo(orderNo);
    orderInfo.value = data;
  } catch (error) {
    console.error("获取订单详情失败", error);
    showToast("获取订单详情失败");
  } finally {
    loading.value = false;
  }
};

// 模拟支付
const handlePayment = async () => {
  if (!orderInfo.value.orderNo) return;

  paying.value = true;
  try {
    await mockPaySuccess(orderInfo.value.orderNo);
    showSuccessToast("支付成功");
    // 刷新订单详情
    await getOrderDetail();
  } catch (error) {
    console.error("支付失败", error);
    showToast("支付失败，请重试");
  } finally {
    paying.value = false;
  }
};

// 返回
const goBack = () => {
  router.back();
};

// 格式化时间
const formatTime = (time: string | null) => {
  if (!time) return "";
  return time.replace("T", " ").substring(0, 19);
};

onMounted(() => {
  getOrderDetail();
});
</script>

<style scoped lang="less">
.main-container {
  padding: 0 15px;
}
</style>
