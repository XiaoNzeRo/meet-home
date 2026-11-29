<template>
  <div class="post-card" @click="handleClick">
    <!-- 用户信息 -->
    <div class="post-header">
      <van-image
        round
        width="40px"
        height="40px"
        :src="post.userAvatar"
        fit="cover"
      >
        <template v-slot:error>
          <van-icon name="user-circle-o" size="40" />
        </template>
      </van-image>
      <div class="user-info">
        <div class="user-nickname">{{ post.userNickname }}</div>
        <div class="post-time">{{ formatTime(post.createTime) }}</div>
      </div>
      <div v-if="showStatusTag" class="status-tag">
        {{ statusLabel }}
      </div>
    </div>

    <!-- 帖子内容 -->
    <div class="post-content">
      <div v-if="post.title" class="post-title">{{ post.title }}</div>
      <div
        class="post-text"
        :class="{ 'text-ellipsis': !expanded }"
        @click.stop="expanded = !expanded"
      >
        {{ post.content }}
      </div>
      
      <!-- 图片网格 -->
      <div v-if="imageUrls.length > 0" class="image-grid">
        <van-image
          v-for="(img, index) in imageUrls.slice(0, 9)"
          :key="index"
          :src="img"
          fit="cover"
          class="grid-image"
          @click.stop="previewImages(index)"
        >
          <template v-slot:loading>
            <van-loading type="spinner" size="20" />
          </template>
        </van-image>
      </div>
    </div>

    <!-- 操作栏 -->
    <div class="post-actions">
      <div class="action-item">
        <van-icon name="eye-o" size="16" />
        <span>{{ post.viewCount }}</span>
      </div>
      <div class="action-item" @click.stop="handleLike">
        <van-icon
          :name="post.isLiked ? 'good-job' : 'good-job-o'"
          :color="post.isLiked ? '#ff4444' : '#969799'"
          size="16"
          :class="{ 'like-animation': isLiking }"
        />
        <span :class="{ 'liked': post.isLiked }">{{ post.likeCount }}</span>
      </div>
      <div class="action-item">
        <van-icon name="comment-o" size="16" />
        <span>{{ post.commentCount }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { showImagePreview, showToast } from "vant";
import type { PostItemInterface } from "@/api/post/types";
import { toggleLikePost } from "@/api/post";

interface Props {
  post: PostItemInterface;
  statusLabelMap?: Record<number, string>;
}

const props = defineProps<Props>();
const emit = defineEmits<{
  click: [post: PostItemInterface];
  like: [postId: number, isLiked: boolean];
}>();

const expanded = ref(false);
const isLiking = ref(false);

function normalizeImageUrls(value: unknown): string[] {
  if (Array.isArray(value)) return value.filter(Boolean) as string[];
  if (typeof value === "string") {
    const s = value.trim();
    if (!s) return [];
    try {
      const parsed = JSON.parse(s);
      if (Array.isArray(parsed)) return parsed.filter(Boolean);
    } catch {
      // ignore
    }
    return [];
  }
  return [];
}

const imageUrls = computed(() => normalizeImageUrls((props.post as any).imageUrls));
const statusLabel = computed(() => {
  return props.statusLabelMap?.[props.post.status] || "";
});
const showStatusTag = computed(() => {
  return (
    props.post.status !== null &&
    props.post.status !== undefined &&
    props.post.status !== 0 &&
    !!statusLabel.value
  );
});
const isPostDisabled = computed(() => {
  return (
    props.post.status !== null &&
    props.post.status !== undefined &&
    props.post.status !== 0
  );
});

// 格式化时间
const formatTime = (timeStr: string) => {
  const time = new Date(timeStr).getTime();
  const now = Date.now();
  const diff = now - time;

  const minute = 60 * 1000;
  const hour = 60 * minute;
  const day = 24 * hour;

  if (diff < minute) {
    return "刚刚";
  } else if (diff < hour) {
    return `${Math.floor(diff / minute)}分钟前`;
  } else if (diff < day) {
    return `${Math.floor(diff / hour)}小时前`;
  } else if (diff < 7 * day) {
    return `${Math.floor(diff / day)}天前`;
  } else {
    return new Date(time).toLocaleDateString();
  }
};

// 预览图片
const previewImages = (index: number) => {
  if (imageUrls.value.length > 0) {
    showImagePreview({
      images: imageUrls.value,
      startPosition: index,
    });
  }
};

// 点赞
const handleLike = async () => {
  if (isLiking.value) return;
  if (isPostDisabled.value) {
    showToast("当前状态不可操作");
    return;
  }
  
  isLiking.value = true;
  try {
    const res = await toggleLikePost(props.post.id);
    // 只通过emit通知父组件更新，避免重复更新
    emit("like", props.post.id, res.data);
    
    setTimeout(() => {
      isLiking.value = false;
    }, 300);
  } catch (error) {
    isLiking.value = false;
    showToast("操作失败");
  }
};

// 点击卡片
const handleClick = () => {
  emit("click", props.post);
};
</script>

<style lang="less" scoped>
.post-card {
  background: #fff;
  border-radius: 16px;
  padding: 16px;
  margin-bottom: 0; // 由父容器 gap 控制间距
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid rgba(0,0,0,0.02);

  &:active {
    transform: scale(0.99);
    background-color: #fafafa;
  }
}

.post-header {
  display: flex;
  align-items: center;
  margin-bottom: 14px;

  .user-info {
    flex: 1;
    margin-left: 12px;
    display: flex;
    flex-direction: column;
    justify-content: center;
    
    .user-nickname {
      font-size: 15px;
      font-weight: 600;
      color: #323233;
      margin-bottom: 2px;
      line-height: 1.2;
    }
    
    .post-time {
      font-size: 11px;
      color: #969799;
    }
  }

  .status-tag {
    padding: 2px 6px;
    font-size: 10px;
    color: #ad6800;
    background: #fff7e6;
    border: 1px solid #ffe7ba;
    border-radius: 4px;
    white-space: nowrap;
  }
}

.post-content {
  .post-title {
    font-size: 17px;
    font-weight: 700;
    color: #323233;
    margin-bottom: 8px;
    line-height: 1.4;
  }

  .post-text {
    font-size: 15px;
    line-height: 1.6;
    color: #4b4b4b;
    margin-bottom: 12px;
    white-space: pre-wrap;
    word-break: break-word;
    letter-spacing: 0.2px;

    &.text-ellipsis {
      display: -webkit-box;
      -webkit-line-clamp: 3;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
  }

  .image-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 6px;
    margin-top: 12px;
    border-radius: 8px;
    overflow: hidden;

    .grid-image {
      width: 100%;
      aspect-ratio: 1;
      border-radius: 4px;
      overflow: hidden;
      background-color: #f7f8fa;
    }
  }
}

.post-actions {
  display: flex;
  align-items: center;
  justify-content: space-between; // 两端对齐更整洁
  padding-top: 14px;
  margin-top: 14px;
  border-top: 1px solid #f5f6f8;

  .action-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #969799;
    padding: 4px 8px;
    border-radius: 12px;
    transition: background-color 0.2s;

    &:active {
      background-color: #f5f6f8;
    }

    span {
      font-weight: 500;
      &.liked {
        color: #ff4444;
      }
    }
  }
}

.like-animation {
  animation: likeScale 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

@keyframes likeScale {
  0% { transform: scale(1); }
  50% { transform: scale(1.5); }
  100% { transform: scale(1); }
}
</style>

