<template>
  <van-skeleton :row="20" :loading="loading">
    <div class="p-[10px]">
      <!-- 筛选标签 -->
      <div class="mb-[10px]">
        <van-tabs v-model:active="activeTab" @change="onTabChange">
          <van-tab title="全部" :name="undefined"></van-tab>
          <van-tab title="待支付" :name="PayOrderStatus.PENDING"></van-tab>
          <van-tab title="已支付" :name="PayOrderStatus.PAID"></van-tab>
        </van-tabs>
      </div>

      <!-- 订单列表 -->
      <van-card
        class="rounded-xl shadow mb-[10px]"
        v-for="item in orderList"
        :key="item.id"
      >
        <!-- title -->
        <template #title>
          <h2 class="text-[15px] font-bold">
            {{ `${item.apartmentName} ${item.roomNumber}房间` }}
          </h2>
        </template>
        <!-- desc -->
        <template #desc>
          <div class="text-[12px] text-gray-500 mt-[5px]">
            <div>订单号：{{ item.orderNo }}</div>
            <div>{{ getLabelByValue(PayBizTypeMap, item.bizType) }}</div>
            <div>创建时间：{{ formatTime(item.createTime) }}</div>
          </div>
        </template>
        <!-- thumb -->
        <template #thumb>
          <van-image
            class="w-full h-full object-cover"
            :src="item.roomGraphUrl || ''"
          >
            <template v-slot:error>加载失败</template>
            <template v-slot:loading>
              <van-loading type="spinner" size="20" />
            </template>
          </van-image>
        </template>
        <!-- tags -->
        <template #tags>
          <van-tag
            v-if="item.status === PayOrderStatus.PENDING"
            class="mt-[5px]"
            type="warning"
            size="medium"
          >
            {{ getLabelByValue(PayOrderStatusMap, item.status) }}
          </van-tag>
          <van-tag
            v-else-if="item.status === PayOrderStatus.PAID"
            class="mt-[5px]"
            type="success"
            size="medium"
          >
            {{ getLabelByValue(PayOrderStatusMap, item.status) }}
          </van-tag>
          <van-tag v-else class="mt-[5px]" type="default" size="medium">
            {{ getLabelByValue(PayOrderStatusMap, item.status) }}
          </van-tag>
        </template>
        <!-- price -->
        <template #price>
          <div>
            <span class="text-red-500 text-[14px]">￥</span>
            <span class="text-red-500 text-[18px]">{{ item.amount }}</span>
          </div>
        </template>
        <!-- footer -->
        <template #footer>
          <div class="absolute bottom-[7px] right-[15px]" @click.stop>
            <van-button
              v-if="item.status === PayOrderStatus.PENDING"
              size="mini"
              type="primary"
              @click="goPayment(item)"
            >
              去支付
            </van-button>
            <van-button
              v-if="item.status === PayOrderStatus.PAID"
              size="mini"
              plain
              type="primary"
              @click="goPayment(item)"
            >
              查看详情
            </van-button>
          </div>
        </template>
      </van-card>

      <van-empty
        v-if="!loading && orderList.length === 0"
        description="暂无订单"
      />
    </div>
  </van-skeleton>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { getRentOrderList } from "@/api/payment";
import type { PaymentOrderItemInterface } from "@/api/payment/types";
import {
  PayOrderStatus,
  PayOrderStatusMap,
  PayBizTypeMap,
  getLabelByValue
} from "@/enums/constEnums";

const router = useRouter();

const loading = ref(true);
const activeTab = ref<number | undefined>(undefined);
const orderList = ref<PaymentOrderItemInterface[]>([]);

// 获取订单列表
const getOrderListHandle = async () => {
  loading.value = true;
  try {
    const { data } = await getRentOrderList(activeTab.value);
    orderList.value = data || [];
  } catch (error) {
    console.error("获取订单列表失败", error);
    orderList.value = [];
  } finally {
    loading.value = false;
  }
};

// 切换Tab
const onTabChange = () => {
  getOrderListHandle();
};

// 跳转到付款页
const goPayment = (item: PaymentOrderItemInterface) => {
  router.push({
    path: "/payment",
    query: { orderNo: item.orderNo }
  });
};

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return "";
  return time.replace("T", " ").substring(0, 19);
};

onMounted(() => {
  getOrderListHandle();
});
</script>

<style scoped lang="less">
:deep(.van-card) {
  background: var(--van-background-2) !important;
}
</style>
