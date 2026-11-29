<template>
  <van-skeleton :row="20" :loading="!agreementDetailInfo?.roomId">
    <div class="page-container min-h-[100vh] py-[15px]">
      <!--    签约公寓-->
      <div>
        <div class="base-info-title main-container py-[4px]">签约公寓</div>
        <div class="my-[5px] px-[20px]">
          <van-card @click="goApartmentDetail()" class="rounded-xl shadow">
            <!--      title-->
            <template #title>
              <h2 class="text-[16px] font-bold mt-[25px] ml-[25px]">
                {{ `${agreementDetailInfo.apartmentName}` }}
              </h2>
            </template>
            <!--    thumb-->
            <template #thumb>
              <van-image
                class="w-full h-full object-cover"
                :src="
                  agreementDetailInfo.apartmentGraphVoList?.[0]?.url || '失败'
                "
              >
                <template v-slot:error>加载失败</template>
                <template v-slot:loading>
                  <van-loading type="spinner" size="20" />
                </template>
              </van-image>
            </template>
          </van-card>
        </div>
      </div>
      <!--    签约房间-->
      <div>
        <div class="base-info-title main-container py-[4px]">签约房间</div>
        <div class="my-[5px] px-[20px]">
          <van-card @click="goRoomDetail()" class="rounded-xl shadow">
            <!--      title-->
            <template #title>
              <h2 class="text-[16px] font-bold mt-[25px] ml-[25px]">
                {{ `${agreementDetailInfo.roomNumber}房间` }}
              </h2>
            </template>
            <!--    thumb-->
            <template #thumb>
              <van-image
                class="w-full h-full object-cover"
                :src="agreementDetailInfo.roomGraphVoList?.[0]?.url || '失败'"
              >
                <template v-slot:error>加载失败</template>
                <template v-slot:loading>
                  <van-loading type="spinner" size="20" />
                </template>
              </van-image>
            </template>
          </van-card>
        </div>
      </div>
      <!--    承租人信息-->
      <div>
        <div class="base-info-title main-container py-[4px]">签约房间</div>
        <div class="main-container my-[5px]">
          <div class="rounded-xl shadow overflow-hidden">
            <van-row>
              <van-col span="24">
                <van-field
                  readonly
                  label-width="70px"
                  label="姓名"
                  v-model="agreementDetailInfo.name"
                ></van-field>
              </van-col>
              <van-col span="24">
                <van-field
                  readonly
                  label-width="70px"
                  label="手机号"
                  v-model="agreementDetailInfo.phone"
                ></van-field>
              </van-col>
              <van-col span="24">
                <van-field
                  readonly
                  label-width="70px"
                  label="身份证号"
                  v-model="agreementDetailInfo.identificationNumber"
                ></van-field>
              </van-col>
            </van-row>
          </div>
        </div>
      </div>
      <!--    租约详情-->
      <div>
        <div class="base-info-title main-container py-[4px]">租约详情</div>
        <div class="main-container my-[5px]">
          <div class="rounded-xl shadow overflow-hidden">
            <van-row>
              <!--          租期-->
              <van-col span="24">
                <van-field
                  v-model="leaseTermInfo.text"
                  :is-link="canEditLeaseOptions"
                  readonly
                  name="picker"
                  label-width="70px"
                  label="租期"
                  placeholder="点击选择租期"
                  @click="canEditLeaseOptions && (showPickerLeaseTerm = true)"
                />
                <van-popup v-model:show="showPickerLeaseTerm" position="bottom">
                  <van-picker
                    title="租期"
                    :columns="leaseTermColumns"
                    @confirm="onConfirmLeaseTerm"
                    @cancel="showPickerLeaseTerm = false"
                  />
                </van-popup>
              </van-col>
              <!--          合同租期-->
              <van-col span="24">
                <van-field
                  readonly
                  label-width="70px"
                  label="合同租期"
                  v-model="leaseDate"
                ></van-field>
              </van-col>
              <!--          身份证号-->
              <van-col span="24">
                <van-field
                  readonly
                  label-width="70px"
                  label="身份证号"
                  v-model="agreementDetailInfo.identificationNumber"
                ></van-field>
              </van-col>
              <!--          租金-->
              <van-col span="24">
                <van-field
                  readonly
                  label-width="70px"
                  label="租金"
                  v-model="rentText"
                ></van-field>
              </van-col>
              <!--          押金-->
              <van-col span="24">
                <van-field
                  readonly
                  label-width="70px"
                  label="押金(元)"
                  v-model="depositText"
                ></van-field>
              </van-col>
              <!--          支付方式-->
              <van-col span="24">
                <van-field
                  v-model="paymentTypeInfo.text"
                  :is-link="canEditPaymentType"
                  readonly
                  name="picker"
                  label-width="70px"
                  label="支付方式"
                  placeholder="续约不可修改支付方式"
                  @click="canEditPaymentType && (showPickerPaymentType = true)"
                />
                <van-popup
                  v-model:show="showPickerPaymentType"
                  position="bottom"
                >
                  <van-picker
                    title="支付方式"
                    :columns="paymentTypeColumns"
                    @confirm="onConfirmPaymentType"
                    @cancel="showPickerLeaseTerm = false"
                  />
                </van-popup>
              </van-col>
            </van-row>
          </div>
        </div>
      </div>
      <!--    按钮-->
      <div class="main-container py-[20px]">
        <van-button
          v-if="isAllowEdit && isRenew"
          type="primary"
          block
          round
          class="m-t-20"
          @click="submitHandle"
        >
          {{ isAddRenew ? "确认续约" : "保存" }}
        </van-button>
        <!--      确认签约并付款-->
        <van-button
          v-if="isConfirmAgreement"
          type="primary"
          block
          round
          class="m-t-20"
          @click="submitHandle"
        >
          确认签约并付款
        </van-button>
      </div>
    </div>
  </van-skeleton>
</template>
<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import dayjs from "dayjs";
import type {
  AgreementDetailInterface,
  PaymentInfoInterface,
  LeaseRenewalRequestInterface,
  TermInfoInterface
} from "@/api/search/types";
import { useRoute, useRouter } from "vue-router";
import { showToast } from "vant";
import {
  applyRenewal,
  getAgreementDetailById,
  getPaymentListByRoomId,
  getRenewalByAgreementId,
  getTermListByRoomId,
  saveOrUpdateAgreement
} from "@/api/search";
import { createSigningRentOrder } from "@/api/payment";
import { AgreementSource, AgreementStatus } from "@/enums/constEnums";
const route = useRoute();
const router = useRouter();
// 是否允许修改
const isAllowEdit = ref(route.query.isEdit === "true");
// 是否是新增续约
const isRenew = ref(route.query.isRenew === "true");

const isAddRenew = ref(route.query.isAdd === "true");
// 是否确认签约
const isConfirmAgreement = ref(route.query.isConfirm === "true");

// 是否允许修改租期/支付方式：仅限续约编辑（确认签约属于新签，不允许改）
const canEditLeaseOptions = computed(() => isAllowEdit.value && isRenew.value);
// 续约场景禁止修改支付方式，避免“租期变更+支付方式变更”产生歧义
const canEditPaymentType = computed(() => false);

// 续约时的“基准结束时间”（当前租约的结束时间）。续约只延长结束时间，开始时间保持不变。
const renewBaseEndDate = ref<string>("");
// 当前租约原始支付方式：续约提交时固定使用该值
const originalPaymentTypeId = ref<number | string>("");
// 续约申请信息
const renewalRequest = ref<LeaseRenewalRequestInterface | null>(null);
// 公寓的详情信息
const agreementDetailInfo = ref<Partial<AgreementDetailInterface>>({
  id: "",
  // 	承租人姓名
  name: "",
  // phone	承租人手机号码
  phone: "",
  // identificationNumber	承租人身份证号码
  identificationNumber: "",
  // apartmentId	签约公寓id
  apartmentId: "",
  // roomId	签约房间id
  roomId: "",
  // leaseStartDate	租约开始日期
  leaseStartDate: "",
  // leaseEndDate	租约结束日期
  leaseEndDate: "",
  // leaseTermId	租期id
  leaseTermId: "",
  // rent	租金（元/月）
  rent: "",
  // deposit	押金（元）
  deposit: "",
  // paymentTypeId	支付类型id
  paymentTypeId: "",
  // status	租约状态,可用值:1,2,3,4,5,6
  status: AgreementStatus.WAITING,
  // sourceType	租约来源,可用值:1,2
  sourceType: AgreementSource.NEW,
  // additionalInfo	备注信息
  additionalInfo: ""
});
//#region <租期相关>
// 合同租期
const leaseDate = computed(() => {
  return `${dayjs(agreementDetailInfo.value.leaseStartDate).format(
    "YYYY-MM-DD"
  )} 至 ${dayjs(agreementDetailInfo.value.leaseEndDate).format("YYYY-MM-DD")}`;
});
// 租期
const leaseTermInfo = ref({
  text: "",
  value: ""
});
// 监视leaseTermInfo的变化
watch(
  leaseTermInfo,
  newValue => {
    if (newValue) {
      console.log("newValue", newValue);
      // 重赋值租期
      agreementDetailInfo.value.leaseTermId = newValue.value;
      agreementDetailInfo.value.leaseTermMonthCount = +newValue.text.slice(
        0,
        -1
      );
      agreementDetailInfo.value.leaseTermUnit = newValue.text.slice(-1);
      //   重新计算起止日期
      if (canEditLeaseOptions.value) {
        // 续约：基于“当前租约结束时间”延长
        const baseEnd = renewBaseEndDate.value || (agreementDetailInfo.value.leaseEndDate as string);
        agreementDetailInfo.value.leaseEndDate = dayjs(baseEnd)
          .add(agreementDetailInfo.value.leaseTermMonthCount as number, "month")
          .format("YYYY-MM-DD");
      } else {
        // 新签/非续约：结束时间 = 开始时间 + 租期
        agreementDetailInfo.value.leaseEndDate = dayjs(
          agreementDetailInfo.value.leaseStartDate
        )
          .add(agreementDetailInfo.value.leaseTermMonthCount as number, "month")
          .format("YYYY-MM-DD");
      }
    }
  },
  { immediate: true, deep: true }
);
// 租期的列表
const leaseTermList = ref<TermInfoInterface[]>([]);
// 租期的列表的列
const showPickerLeaseTerm = ref(false);
const leaseTermColumns = computed(() => {
  return leaseTermList.value.map(item => ({
    text: item.monthCount + item.unit,
    value: item.id
  }));
});
// 获取租期列表
const getLeaseTermListHandle = async () => {
  const { data } = await getTermListByRoomId(
    agreementDetailInfo.value.roomId as string
  );
  leaseTermList.value = data;
  console.log(data);
};
// 确认选择租期
const onConfirmLeaseTerm = (data: {
  selectedOptions: (typeof leaseTermInfo.value)[];
}) => {
  console.log("onConfirmLeaseTerm", data);
  leaseTermInfo.value = data.selectedOptions[0];
  showPickerLeaseTerm.value = false;
};
//#endregion
//#region <支付方式相关>
// 支付方式的列表
const paymentTypeList = ref<PaymentInfoInterface[]>([]);
// 支付方式
const paymentTypeInfo = ref({
  text: "",
  value: ""
});
// 监视paymentTypeInfo的变化
watch(
  paymentTypeInfo,
  newValue => {
    if (newValue) {
      console.log("newValue", newValue);
      // 重赋值支付方式
      agreementDetailInfo.value.paymentTypeId = newValue.value;
      agreementDetailInfo.value.paymentTypeName = newValue.text;
    }
  },
  { immediate: true, deep: true }
);
// 支付方式的列表的列
const showPickerPaymentType = ref(false);
const paymentTypeColumns = computed(() => {
  return paymentTypeList.value.map(item => ({
    text: `${item.name}`,
    value: item.id
  }));
});
// 获取支付方式列表
const getPaymentTypeListHandle = async () => {
  const { data } = await getPaymentListByRoomId(
    agreementDetailInfo.value.roomId as string
  );
  paymentTypeList.value = data;
};
// 确认选择支付方式
const onConfirmPaymentType = (data: {
  selectedOptions: (typeof paymentTypeInfo.value)[];
}) => {
  console.log("onConfirmPaymentType", data);
  paymentTypeInfo.value = data.selectedOptions[0];
  showPickerPaymentType.value = false;
};
//#endregion
//#region <租金、押金相关>
// 租金
const rentText = computed(() => {
  return `${agreementDetailInfo.value.rent}元/月`;
});
// 押金
const depositText = computed(() => {
  return `${agreementDetailInfo.value.deposit}元`;
});
//#endregion
// 获取公寓的详情信息
const getAgreementDetailHandle = async () => {
  const { data } = await getAgreementDetailById(route.query.id as string);
  agreementDetailInfo.value = data;

  // 续约基准结束时间：记录“当前租约的结束日期”，用于计算续约后的新结束日期
  renewBaseEndDate.value = (data.leaseEndDate as string) || "";
  originalPaymentTypeId.value = data.paymentTypeId as number | string;

  // 单独租期相关
  leaseTermInfo.value.text = data.leaseTermMonthCount + data.leaseTermUnit;
  leaseTermInfo.value.value = data.leaseTermId as string;
  // 单独支付方式相关
  paymentTypeInfo.value.text = data.paymentTypeName as string;
  paymentTypeInfo.value.value = data.paymentTypeId as string;
  // 仅“续约编辑”场景才需要把新的租期起点移动到原结束日期，并将租约标记为续约待确认
  // 注意：确认签约(isConfirmAgreement)也会携带 isEdit=true，但不应该触发续约逻辑
  if (isAllowEdit.value && isRenew.value) {
    // 续约：开始时间保持不变；只延长结束时间（基于当前结束时间）
    agreementDetailInfo.value.leaseEndDate = dayjs(renewBaseEndDate.value)
      .add(agreementDetailInfo.value.leaseTermMonthCount as number, "month")
      .format("YYYY-MM-DD");
    //   重置租约状态
    agreementDetailInfo.value.status = AgreementStatus.RENEW_TO_BE_CONFIRMED;
    //   重置租约来源
    agreementDetailInfo.value.sourceType = AgreementSource.RENEW;
  }
  // 注意：确认签约时不再直接修改状态为已签约，而是在submitHandle中创建订单并跳转付款页
};

// 获取续约申请并回显
const getRenewalRequestHandle = async () => {
  if (!isRenew.value || !agreementDetailInfo.value.id) {
    return;
  }
  const { data } = await getRenewalByAgreementId(
    agreementDetailInfo.value.id as string
  );
  if (!data) {
    return;
  }
  renewalRequest.value = data;
  // 续约：开始日期保持为当前租约开始日期，仅回显新的结束日期
  agreementDetailInfo.value.leaseEndDate = data.requestedLeaseEndDate;
  agreementDetailInfo.value.rent = data.requestedRent as any;
  agreementDetailInfo.value.leaseTermId = data.requestedLeaseTermId as any;
  // 同步租期显示（支付方式固定为原租约，不从续约申请中回填）
  const targetTerm =
    leaseTermList.value.find(
      item => item.id === data.requestedLeaseTermId
    ) || leaseTermList.value[0];
  if (targetTerm) {
    leaseTermInfo.value.text = targetTerm.monthCount + targetTerm.unit;
    leaseTermInfo.value.value = targetTerm.id as unknown as string;
  }
};
// 更正租期和支付方式
const correctLeaseTermAndPaymentType = () => {
  console.log(leaseTermList.value);
  // 修正租期，如果不存在就改为数组第一项
  let targetTerm =
    leaseTermList.value.find(
      item => item.id === agreementDetailInfo.value.leaseTermId
    ) || leaseTermList.value[0];
  if (targetTerm) {
    console.log("targetTerm", targetTerm);
    leaseTermInfo.value.text = targetTerm.monthCount + targetTerm.unit;
    leaseTermInfo.value.value = targetTerm.id as unknown as string;
  }
};
// 跳转到公寓的详情页面
const goApartmentDetail = () => {
  router.push({
    path: "/apartmentDetail",
    query: { id: agreementDetailInfo.value.apartmentId }
  });
};
// 跳转到房间的详情页面
const goRoomDetail = () => {
  router.push({
    path: "/roomDetail",
    query: { id: agreementDetailInfo.value.roomId }
  });
};
// 续约,修改,确认签约
const submitHandle = async () => {
  console.log("提交处理");
  try {
    // 租期时长不能小于支付方式月份长度
    let leaseTermMonthCount =
      leaseTermList.value.find(
        item => item.id === agreementDetailInfo.value.leaseTermId
      )?.monthCount || 0;

    console.log(leaseTermList.value);
    console.log(agreementDetailInfo.value);
    console.log("=============================");
    console.log("租期长度：" + leaseTermMonthCount);

    const submitPaymentTypeId = isRenew.value
      ? originalPaymentTypeId.value || agreementDetailInfo.value.paymentTypeId
      : agreementDetailInfo.value.paymentTypeId;
    let paymentTypeMonthCount =
      paymentTypeList.value.find(
        item => item.id === submitPaymentTypeId
      )?.payMonthCount || 0;

    console.log("支付月份长度：" + paymentTypeMonthCount);

    if (+leaseTermMonthCount < +paymentTypeMonthCount) {
      showToast({
        type: "fail",
        message: "租期时长不能小于支付方式月份长度"
      });
      return;
    }

    // 如果是确认签约，创建支付订单并跳转付款页
    if (isConfirmAgreement.value) {
      const { data } = await createSigningRentOrder(agreementDetailInfo.value.id as string);
      showToast({ type: "success", message: "订单创建成功，请完成付款" });
      router.replace({
        path: "/payment",
        query: { orderNo: data.orderNo }
      });
      return;
    }

    // 续约或修改的情况
    if (isRenew.value) {
      await applyRenewal({
        agreementId: agreementDetailInfo.value.id as string,
        leaseTermId: agreementDetailInfo.value.leaseTermId as string,
        paymentTypeId: submitPaymentTypeId as string,
        rent: agreementDetailInfo.value.rent as string,
        leaseStartDate: agreementDetailInfo.value.leaseStartDate as string,
        leaseEndDate: agreementDetailInfo.value.leaseEndDate as string
      });
    } else {
      await saveOrUpdateAgreement(agreementDetailInfo.value);
    }
    showToast({ type: "success", message: "操作成功" });
    router.back();
  } catch (error) {
    console.log(error);
    showToast({ type: "fail", message: "操作失败，请重试" });
  }
};
onMounted(async () => {
  route.query.id && (await getAgreementDetailHandle());
  await getLeaseTermListHandle();
  await getPaymentTypeListHandle();
  //  如果允许修改，修正租期和支付方式
  canEditLeaseOptions.value && correctLeaseTermAndPaymentType();
  // 续约修改时回显续约申请
  canEditLeaseOptions.value && (await getRenewalRequestHandle());
});
</script>

<style scoped lang="less">
.base-info-title {
  //background-color: var(--van-primary-background-color);
  font-weight: bold;
  //color: white;
}
::v-deep .van-card {
  background: var(--van-background-2) !important;
}
</style>
