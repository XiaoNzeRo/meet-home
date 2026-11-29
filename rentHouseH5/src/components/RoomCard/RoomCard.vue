<template>
  <div class="room-card" @click="goRoomDetail">
    <div class="card-image-wrapper">
      <van-image
        class="card-image"
        fit="cover"
        :src="data.graphVoList?.[0]?.url || '失败'"
      >
        <template v-slot:error>
          <div class="image-placeholder">
            <van-icon name="photo-fail" size="32" color="#dcdee0" />
          </div>
        </template>
        <template v-slot:loading>
          <div class="image-placeholder">
            <van-loading type="spinner" size="24" color="#dcdee0" />
          </div>
        </template>
      </van-image>
      <div class="card-tags">
        <span class="status-tag" v-if="data.isRelease === 1">可租</span>
      </div>
    </div>
    
    <div class="card-content">
      <h3 class="card-title text-ellipsis">
        {{ `${data.apartmentInfo?.name || ""} ${data.roomNumber}房间` }}
      </h3>
      
      <div class="card-location">
        <van-icon name="location-o" size="12" />
        <span>
          {{
            `${data?.apartmentInfo?.provinceName || ""} ${
              data?.apartmentInfo?.cityName || ""
            } ${data?.apartmentInfo?.districtName || ""}`
          }}
        </span>
      </div>

      <div class="card-labels">
        <span 
          v-for="item in data?.labelInfoList?.slice(0, 3)"
          :key="item.id"
          class="info-label"
        >
          {{ item.name }}
        </span>
      </div>

      <div class="card-footer">
        <div class="card-price">
          <span class="currency">￥</span>
          <span class="amount">{{ data.rent }}</span>
          <span class="unit">/月</span>
        </div>
        <van-button size="mini" round plain type="primary" class="detail-btn">
          查看
        </van-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { RoomInterface } from "@/api/search/types";
import type { PropType } from "vue";
import { useRouter } from "vue-router";
// 实际渲染卡片只需要这些属性
export interface RoomCardDataProps
  extends Pick<RoomInterface, "id" | "roomNumber" | "rent" | "isRelease"> {
  graphVoList?: RoomInterface["graphVoList"];
  labelInfoList?: RoomInterface["labelInfoList"];
  apartmentInfo?: Pick<
    RoomInterface["apartmentInfo"],
    "name" | "provinceName" | "cityName" | "districtName"
  >;
}
const router = useRouter();
const props = defineProps({
  // 房间的信息数据
  data: {
    type: Object as PropType<RoomCardDataProps>,
    default: () => ({}),
    readOnly: true
  }
});
// 跳转到房间的详情页面
const goRoomDetail = () => {
  router.push({ path: "/roomDetail", query: { id: props.data.id } });
};
</script>

<style scoped lang="less">
.room-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
  transition: transform 0.2s;
  display: flex;
  flex-direction: column;
  position: relative;

  &:active {
    transform: scale(0.98);
  }
}

.card-image-wrapper {
  position: relative;
  width: 100%;
  height: 180px;
  overflow: hidden;

  .card-image {
    width: 100%;
    height: 100%;
  }

  .image-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #f7f8fa;
  }
  
  .card-tags {
    position: absolute;
    top: 12px;
    left: 12px;
    z-index: 2;
    
    .status-tag {
      background: rgba(0, 0, 0, 0.6);
      backdrop-filter: blur(4px);
      color: #fff;
      font-size: 11px;
      padding: 4px 8px;
      border-radius: 4px;
    }
  }
}

.card-content {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
  line-height: 1.4;
}

.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-location {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #969799;
  font-size: 12px;
}

.card-labels {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 4px;

  .info-label {
    background-color: #f5f6f8;
    color: #666;
    font-size: 11px;
    padding: 2px 6px;
    border-radius: 4px;
  }
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-top: 8px;
}

.card-price {
  color: #ff4444;
  display: flex;
  align-items: baseline;
  
  .currency {
    font-size: 12px;
    font-weight: 600;
  }
  
  .amount {
    font-size: 20px;
    font-weight: 700;
    margin: 0 1px;
  }
  
  .unit {
    font-size: 11px;
    color: #999;
    font-weight: normal;
  }
}

.detail-btn {
  padding: 0 12px;
  height: 24px;
  line-height: 22px;
  border-color: rgba(102, 126, 234, 0.3);
  color: #667eea;
}
</style>
