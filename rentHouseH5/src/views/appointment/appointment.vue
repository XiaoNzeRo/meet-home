<template>
  <div class="min-h-screen bg-gray-50 pb-safe">
    <van-nav-bar 
      :title="formData.id ? '修改预约' : '预约看房'" 
      left-arrow 
      fixed 
      placeholder 
      class="nav-bar-custom"
      @click-left="router.back()" 
    />

    <van-skeleton class="mt-4" title :row="10" :loading="!apartmentDetailInfo?.id">
      <div class="px-4 py-4 space-y-4">
        <!-- 预约公寓 -->
        <section>
          <div class="flex items-center gap-2 mb-3 px-1">
            <div class="w-1 h-4 bg-blue-500 rounded-full"></div>
            <h3 class="text-base font-bold text-gray-900">房源信息</h3>
          </div>
          <ApartmentCard :data="apartmentDetailInfo" class="bg-white rounded-xl overflow-hidden shadow-sm border border-gray-100" />
        </section>

        <!-- 预约信息表单 -->
        <section>
          <div class="flex items-center gap-2 mb-3 px-1">
            <div class="w-1 h-4 bg-blue-500 rounded-full"></div>
            <h3 class="text-base font-bold text-gray-900">预约信息</h3>
          </div>
          
          <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
            <van-form @submit="onSubmit" label-width="5em">
              <!-- 姓名 -->
              <van-field
                v-model.trim="formData.name"
                name="name"
                label="姓名"
                placeholder="请输入您的姓名"
                :rules="[{ required: true, message: '请填写姓名' }]"
                class="py-4"
              />
              
              <!-- 手机号 -->
              <van-field
                v-model.trim="formData.phone"
                name="phone"
                label="手机号"
                type="tel"
                placeholder="请输入联系电话"
                :rules="[
                  { required: true, message: '请填写手机号' },
                  { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }
                ]"
                class="py-4"
              />

              <!-- 预约日期 -->
              <van-field
                v-model="formData.date"
                is-link
                readonly
                name="date"
                label="预约日期"
                placeholder="选择日期"
                @click="showDate = true"
                :rules="[{ required: true, message: '请选择预约日期' }]"
                class="py-4"
              />
              
              <!-- 预约时间 -->
              <van-field
                v-model="formData.time"
                is-link
                readonly
                name="time"
                label="预约时间"
                placeholder="选择时间"
                @click="showTime = true"
                :rules="[{ required: true, message: '请选择预约时间' }]"
                class="py-4"
              />

              <!-- 备注信息 -->
              <van-field
                v-model.trim="formData.additionalInfo"
                name="additionalInfo"
                label="备注"
                rows="3"
                autosize
                type="textarea"
                placeholder="填写备注信息（选填，50字以内）"
                show-word-limit
                maxlength="50"
                class="py-4"
              />

              <!-- 提交按钮 -->
              <div class="p-6 mt-2">
                <van-button 
                  round 
                  block 
                  type="primary" 
                  native-type="submit"
                  class="h-11 text-base font-medium shadow-sm !bg-blue-600 !border-blue-600 active:!bg-blue-700 active:!border-blue-700"
                >
                  {{ formData.id ? "保存修改" : "提交预约" }}
                </van-button>
              </div>
            </van-form>
          </div>
        </section>
      </div>
    </van-skeleton>

    <!-- 弹窗组件 -->
    <van-popup v-model:show="showDate" position="bottom" round>
      <van-date-picker
        title="选择日期"
        :min-date="new Date()"
        @confirm="onConfirmAppointmentDateHandle"
        @cancel="showDate = false"
      />
    </van-popup>

    <van-popup v-model:show="showTime" position="bottom" round>
      <van-time-picker
        v-model="dateInfo.time"
        title="选择时间"
        @confirm="onConfirmAppointmentTimeHandle"
        @cancel="showTime = false"
        :columns-type="['hour', 'minute', 'second']"
      />
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import {
  getApartmentDetailById,
  getAppointmentDetailById,
  saveOrUpdateAppointment
} from "@/api/search";
import { onMounted, ref, watch } from "vue";
import dayjs from "dayjs";
import type {
  ApartmentInterface,
  AppointmentQueryInterface
} from "@/api/search/types";
import { useRoute, useRouter } from "vue-router";
import ApartmentCard from "@/components/ApartmentCard/ApartmentCard.vue";
import { AppointmentStatus } from "@/enums/constEnums";
import { showToast } from "vant";

const route = useRoute();
const router = useRouter();

// 公寓详情
const apartmentDetailInfo = ref<ApartmentInterface>({} as ApartmentInterface);

// 表单数据
const formData = ref<AppointmentQueryInterface & { date: string; time: string }>({
  id: "",
  name: "",
  phone: "",
  apartmentId: (route.query.apartmentId as string) || "",
  roomId: (route.query.roomId as string) || "",
  appointmentTime: "",
  additionalInfo: "",
  appointmentStatus: AppointmentStatus.WAITING,
  date: "",
  time: ""
});

// 日期时间选择器状态
const showDate = ref(false);
const showTime = ref(false);

const dateInfo = ref({
  date: [
    dayjs().format('YYYY'),
    dayjs().format('MM'),
    dayjs().format('DD')
  ],
  time: [
    dayjs().format('HH'),
    dayjs().format('mm'),
    dayjs().format('ss')
  ]
});

// 监听日期变化同步到 formData
watch(
  dateInfo,
  (newVal) => {
    formData.value.date = newVal.date.join("-");
    formData.value.time = newVal.time.join(":");
    formData.value.appointmentTime = `${formData.value.date} ${formData.value.time}`;
  },
  { deep: true }
);

// 获取公寓详情
const getApartmentDetailHandle = async () => {
  if (!route.query.apartmentId) return;
  try {
    const { data } = await getApartmentDetailById(route.query.apartmentId as string);
    apartmentDetailInfo.value = data;
  } catch (error) {
    console.error(error);
  }
};

// 获取预约详情
const getAppointmentDetailHandle = async () => {
  if (!route.query.appointmentId) return;
  try {
    const { data } = await getAppointmentDetailById(route.query.appointmentId as string);
    // 回显数据
    Object.assign(formData.value, data);
    
    // 处理时间回显
    if (data.appointmentTime) {
      const [dateStr, timeStr] = data.appointmentTime.split(" ");
      if (dateStr && timeStr) {
        dateInfo.value.date = dateStr.split("-");
        dateInfo.value.time = timeStr.split(":");
      }
    }
    apartmentDetailInfo.value = data.apartmentItemVo;
  } catch (error) {
    console.error(error);
  }
};

const onConfirmAppointmentDateHandle = ({ selectedValues }: any) => {
  dateInfo.value.date = selectedValues;
  showDate.value = false;
};

const onConfirmAppointmentTimeHandle = ({ selectedValues }: any) => {
  dateInfo.value.time = selectedValues;
  showTime.value = false;
};

const onSubmit = async () => {
  try {
    await saveOrUpdateAppointment(formData.value);
    showToast({ type: 'success', message: "提交成功" });
    if (route.query.apartmentId) {
      // 从公寓详情进入预约，提交后去我的预约列表
      await router.replace("/myAppointment");
    } else {
      // 从列表进入修改，返回上一页
      await router.back();
    }
  } catch (error) {
    console.error(error);
    // showToast({ type: 'fail', message: "提交失败，请重试" });
  }
};

onMounted(async () => {
  if (route.query.appointmentId) {
    await getAppointmentDetailHandle();
  } else if (route.query.apartmentId) {
    await getApartmentDetailHandle();
  }
});
</script>

<style scoped lang="less">
.nav-bar-custom {
  --van-nav-bar-background: #ffffff;
  --van-nav-bar-title-text-color: #111827;
  --van-nav-bar-icon-color: #374151;
  border-bottom: 1px solid #f3f4f6;
}

:deep(.van-field__label) {
  color: #374151; // gray-700
  font-weight: 500;
}

:deep(.van-cell) {
  background-color: transparent;
}

:deep(.van-cell:after) {
  border-bottom-color: #f3f4f6;
  left: 16px;
  right: 16px;
}
</style>
