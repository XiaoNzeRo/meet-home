<template>
  <div class="post-detail-page">
    <van-nav-bar
      title="帖子详情"
      left-arrow
      @click-left="handleBack"
      :fixed="true"
      :placeholder="true"
    />

    <van-loading v-if="loading" class="loading-wrapper" />

    <div v-else-if="postDetail" class="detail-content">
      <!-- 帖子内容 -->
      <div class="post-section">
        <!-- 用户信息 -->
        <div class="user-header">
          <van-image
            round
            width="44px"
            height="44px"
            :src="postDetail.userAvatar"
            fit="cover"
            class="user-avatar"
          >
            <template v-slot:error>
              <van-icon name="user-circle-o" size="44" />
            </template>
          </van-image>
          <div class="user-info">
            <div class="user-nickname">{{ postDetail.userNickname }}</div>
            <div class="post-time">{{ formatTime(postDetail.createTime) }}</div>
          </div>
          <div class="header-actions">
            <van-button
              v-if="!postDetail.isOwner"
              plain
              size="mini"
              type="warning"
              class="report-btn"
              @click="openReportDialog"
            >
              举报
            </van-button>
            <van-button
              v-if="postDetail.isOwner"
              plain
              size="mini"
              type="danger"
              class="delete-btn"
              @click="handleDelete"
            >
              删除
            </van-button>
          </div>
        </div>

        <!-- 状态提示（仅作者可见） -->
        <div v-if="showStatusBanner" class="status-banner">
          {{ statusLabel }}
        </div>

        <!-- 帖子内容 -->
        <div class="post-content">
          <div v-if="postDetail.title" class="post-title">
            {{ postDetail.title }}
          </div>
          <div class="post-text">{{ postDetail.content }}</div>

          <!-- 图片 -->
          <div
            v-if="postDetail.imageUrls && postDetail.imageUrls.length > 0"
            class="image-grid"
          >
            <van-image
              v-for="(img, index) in postDetail.imageUrls"
              :key="index"
              :src="img"
              fit="cover"
              class="grid-image"
              @click="previewImages(index)"
            >
              <template v-slot:loading>
                <van-loading type="spinner" size="20" />
              </template>
            </van-image>
          </div>

          <!-- 统计信息 -->
          <div class="post-stats">
            <span>浏览 {{ postDetail.viewCount }}</span>
            <span>点赞 {{ postDetail.likeCount }}</span>
            <span>评论 {{ postDetail.commentCount }}</span>
          </div>
        </div>
      </div>

      <!-- 评论列表 -->
      <div class="comments-section">
        <div class="section-title">
          评论 ({{ commentList.length }})
        </div>
        <div v-if="commentList.length > 0" class="comments-list">
          <CommentItem
            v-for="comment in commentList"
            :key="comment.id"
            :comment="comment"
            @like="handleCommentLike"
            @reply="handleCommentReply"
            @delete="handleCommentDelete"
          />
        </div>
        <van-empty
          v-else
          description="还没有评论，快来抢沙发吧~"
          image="./src/assets/icon_default.png"
        />
      </div>
    </div>

    <van-empty v-else description="帖子不存在或不可访问" image="error" />

    <!-- 底部操作栏 -->
    <div v-if="postDetail" class="bottom-bar">
      <van-field
        v-model="commentContent"
        :disabled="isPostDisabled"
        :placeholder="
          isPostDisabled
            ? '当前状态不可评论'
            : replyTarget
              ? `回复 @${replyTarget.userNickname}`
              : '说点什么...'
        "
        class="comment-input"
        @focus="handleInputFocus"
      >
        <template #button>
          <van-button
            size="small"
            type="primary"
            :disabled="isPostDisabled || !commentContent.trim()"
            @click="handleSendComment"
          >
            发送
          </van-button>
        </template>
      </van-field>
      <div class="action-buttons">
        <div class="action-btn" @click="handleLike">
          <van-icon
            :name="postDetail.isLiked ? 'good-job' : 'good-job-o'"
            :color="postDetail.isLiked ? '#ff4444' : '#646566'"
            size="20"
          />
          <span>{{ postDetail.likeCount }}</span>
        </div>
      </div>
    </div>

    <!-- 举报弹窗 -->
    <van-dialog
      v-model:show="reportDialogVisible"
      title="举报帖子"
      show-cancel-button
      :confirm-button-disabled="!canSubmitReport"
      :confirm-button-loading="reportSubmitting"
      @confirm="submitReport"
    >
      <div class="report-dialog-body">
        <van-field
          v-model="reportReason"
          type="textarea"
          rows="3"
          maxlength="200"
          show-word-limit
          placeholder="请填写举报理由"
        />
      </div>
    </van-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { showToast, showConfirmDialog, showImagePreview } from "vant";
import CommentItem from "@/components/CommentItem/CommentItem.vue";
import {
  getPostDetail,
  deletePost,
  toggleLikePost,
  getCommentList,
  publishComment,
  reportPost,
  getPostStatusOptions,
} from "@/api/post";
import type {
  PostDetailInterface,
  CommentInterface,
  PostStatusOption,
} from "@/api/post/types";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const postDetail = ref<PostDetailInterface | null>(null);
const commentList = ref<CommentInterface[]>([]);
const commentContent = ref("");
const replyTarget = ref<CommentInterface | null>(null);
const statusOptions = ref<PostStatusOption[]>([]);
const reportDialogVisible = ref(false);
const reportReason = ref("");
const reportSubmitting = ref(false);

// 帖子状态标签映射（避免前端硬编码）
const statusLabelMap = computed<Record<number, string>>(() => {
  const map: Record<number, string> = {};
  statusOptions.value.forEach(option => {
    map[option.value] = option.label;
  });
  return map;
});

const statusLabel = computed(() => {
  const status = postDetail.value?.status;
  if (status === null || status === undefined) return "";
  return statusLabelMap.value[status] || "";
});

const isPostDisabled = computed(() => {
  return (
    !!postDetail.value &&
    postDetail.value.status !== null &&
    postDetail.value.status !== undefined &&
    postDetail.value.status !== 0
  );
});

const showStatusBanner = computed(() => {
  return !!postDetail.value?.isOwner && isPostDisabled.value && !!statusLabel.value;
});

const canSubmitReport = computed(() => {
  const reason = reportReason.value.trim();
  return reason.length > 0 && reason.length <= 200;
});

const getErrorMessage = (error: any, fallback: string) => {
  return (
    error?.message ||
    error?.msg ||
    error?.response?.data?.message ||
    error?.response?.data?.msg ||
    fallback
  );
};

// 加载帖子详情
const loadPostDetail = async () => {
  try {
    loading.value = true;
    const postId = Number(route.query.id);
    
    const [postRes, commentsRes] = await Promise.all([
      getPostDetail(postId),
      getCommentList(postId),
    ]);

    postDetail.value = postRes.data;
    commentList.value = commentsRes.data;
  } catch (error) {
    showToast("加载失败");
  } finally {
    loading.value = false;
  }
};

// 加载帖子状态选项
const loadStatusOptions = async () => {
  try {
    const res = await getPostStatusOptions();
    statusOptions.value = res.data || [];
  } catch (error) {
    // 状态选项加载失败时不影响主流程
    statusOptions.value = [];
  }
};

// 格式化时间
const formatTime = (timeStr: string) => {
  return new Date(timeStr).toLocaleString();
};

// 预览图片
const previewImages = (index: number) => {
  if (postDetail.value?.imageUrls) {
    showImagePreview({
      images: postDetail.value.imageUrls,
      startPosition: index,
    });
  }
};

// 删除帖子
const handleDelete = async () => {
  try {
    await showConfirmDialog({
      title: "确认删除",
      message: "确定要删除这篇帖子吗？",
    });

    if (postDetail.value) {
      await deletePost(postDetail.value.id);
      showToast("删除成功");
      router.back();
    }
  } catch (error: any) {
    if (error !== "cancel") {
      showToast("删除失败");
    }
  }
};

// 打开举报弹窗
const openReportDialog = () => {
  reportReason.value = "";
  reportDialogVisible.value = true;
};

// 提交举报
const submitReport = async () => {
  if (!postDetail.value || !canSubmitReport.value) {
    showToast("请输入有效的举报理由");
    return;
  }

  reportSubmitting.value = true;
  try {
    await reportPost(postDetail.value.id, reportReason.value.trim());
    showToast("举报成功");
    reportDialogVisible.value = false;
  } catch (error: any) {
    showToast(getErrorMessage(error, "举报失败"));
  } finally {
    reportSubmitting.value = false;
  }
};

// 点赞帖子
const handleLike = async () => {
  if (!postDetail.value) return;
  if (isPostDisabled.value) {
    showToast("当前状态不可操作");
    return;
  }

  try {
    const res = await toggleLikePost(postDetail.value.id);
    postDetail.value.isLiked = res.data;
    postDetail.value.likeCount += res.data ? 1 : -1;
  } catch (error) {
    showToast("操作失败");
  }
};

// 评论点赞
const handleCommentLike = async (commentId: number, isLiked: boolean) => {
  // 更新评论点赞状态
  const updateComment = (comments: CommentInterface[]) => {
    for (const comment of comments) {
      if (comment.id === commentId) {
        comment.isLiked = isLiked;
        comment.likeCount += isLiked ? 1 : -1;
        return true;
      }
      if (comment.replies && comment.replies.length > 0) {
        if (updateComment(comment.replies)) {
          return true;
        }
      }
    }
    return false;
  };

  updateComment(commentList.value);
};

// 回复评论
const handleCommentReply = (comment: CommentInterface) => {
  replyTarget.value = comment;
  commentContent.value = "";
};

// 删除评论
const handleCommentDelete = async (commentId: number) => {
  // 重新加载评论列表
  if (postDetail.value) {
    const res = await getCommentList(postDetail.value.id);
    commentList.value = res.data;
    if (postDetail.value.commentCount > 0) {
      postDetail.value.commentCount--;
    }
  }
};

// 输入框聚焦
const handleInputFocus = () => {
  if (isPostDisabled.value) {
    showToast("当前状态不可评论");
  }
};

// 发送评论
const handleSendComment = async () => {
  if (!postDetail.value || !commentContent.value.trim()) return;
  if (isPostDisabled.value) {
    showToast("当前状态不可评论");
    return;
  }

  try {
    await publishComment({
      postId: postDetail.value.id,
      content: commentContent.value.trim(),
      parentId: replyTarget.value?.parentId || replyTarget.value?.id,
      replyToUserId: replyTarget.value?.userId,
    });

    showToast("评论成功");
    commentContent.value = "";
    replyTarget.value = null;

    // 重新加载评论列表
    const res = await getCommentList(postDetail.value.id);
    commentList.value = res.data;
    postDetail.value.commentCount++;
  } catch (error) {
    showToast("评论失败");
  }
};

// 返回
const handleBack = () => {
  router.back();
};

onMounted(() => {
  loadStatusOptions();
  loadPostDetail();
});
</script>

<style lang="less" scoped>
.post-detail-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: 60px;

  .loading-wrapper {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 50vh;
  }

  .detail-content {
    .post-section {
      background: #fff;
      padding: 20px 16px;
      margin-bottom: 12px;
      box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);

      .user-header {
        display: flex;
        align-items: center;
        margin-bottom: 20px;

        .user-avatar {
          border: 1px solid rgba(0,0,0,0.05);
        }

        .user-info {
          flex: 1;
          margin-left: 12px;

          .user-nickname {
            font-size: 15px;
            font-weight: 600;
            color: #323233;
            margin-bottom: 4px;
          }

          .post-time {
            font-size: 12px;
            color: #969799;
          }
        }
        
        .delete-btn {
          border-radius: 4px;
          padding: 0 8px;
        }

        .header-actions {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .report-btn {
          border-radius: 4px;
          padding: 0 8px;
        }
      }

      .status-banner {
        margin: -6px 0 14px;
        padding: 8px 12px;
        border-radius: 6px;
        background: #fff7e6;
        color: #ad6800;
        font-size: 13px;
        line-height: 1.4;
      }

      .post-content {
        .post-title {
          font-size: 19px;
          font-weight: 700;
          color: #323233;
          margin-bottom: 14px;
          line-height: 1.4;
        }

        .post-text {
          font-size: 16px;
          line-height: 1.8;
          color: #4b4b4b;
          margin-bottom: 16px;
          white-space: pre-wrap;
          word-break: break-word;
          letter-spacing: 0.2px;
        }

        .image-grid {
          display: grid;
          grid-template-columns: repeat(3, 1fr);
          gap: 6px;
          margin-bottom: 16px;
          border-radius: 8px;
          overflow: hidden;

          .grid-image {
            width: 100%;
            aspect-ratio: 1;
            border-radius: 4px;
            overflow: hidden;
            cursor: pointer;
            background-color: #f7f8fa;
          }
        }

        .post-stats {
          display: flex;
          gap: 20px;
          padding-top: 16px;
          border-top: 1px solid #f7f8fa;
          font-size: 14px;
          color: #969799;
        }
      }
    }

    .comments-section {
      background: #fff;
      padding: 16px;

      .section-title {
        font-size: 16px;
        font-weight: 600;
        color: #323233;
        margin-bottom: 16px;
      }

      .comments-list {
        .comment-item:not(:last-child) {
          border-bottom: 1px solid #f7f8fa;
        }
      }
    }
  }

  .bottom-bar {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background: #fff;
    padding: 8px 16px;
    display: flex;
    align-items: center;
    gap: 12px;
    box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.06);
    z-index: 999;

    .comment-input {
      flex: 1;
      background: #f7f8fa;
      border-radius: 20px;
      padding: 0 16px;

      :deep(.van-field__control) {
        font-size: 14px;
      }

      :deep(.van-button) {
        border-radius: 16px;
      }
    }

    .action-buttons {
      display: flex;
      gap: 16px;

      .action-btn {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 4px;
        cursor: pointer;

        span {
          font-size: 12px;
          color: #646566;
        }

        &:active {
          opacity: 0.6;
        }
      }
    }
  }

  .report-dialog-body {
    padding: 8px 12px 0;
  }
}
</style>

