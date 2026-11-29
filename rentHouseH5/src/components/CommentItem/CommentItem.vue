<template>
  <div class="comment-item" :class="{ 'is-reply': isReply }">
    <van-image
      round
      width="36px"
      height="36px"
      :src="comment.userAvatar"
      fit="cover"
      class="comment-avatar"
    >
      <template v-slot:error>
        <van-icon name="user-circle-o" size="36" />
      </template>
    </van-image>

    <div class="comment-content">
      <div class="comment-header">
        <span class="user-nickname">{{ comment.userNickname }}</span>
        <span v-if="comment.replyToUserNickname" class="reply-to">
          回复 @{{ comment.replyToUserNickname }}
        </span>
      </div>

      <div class="comment-text">{{ comment.content }}</div>

      <div class="comment-footer">
        <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
        <div class="comment-actions">
          <div class="action-item" @click="handleLike">
            <van-icon
              :name="comment.isLiked ? 'good-job' : 'good-job-o'"
              :color="comment.isLiked ? '#ff4444' : '#969799'"
              size="14"
            />
            <span :class="{ 'liked': comment.isLiked }">
              {{ comment.likeCount > 0 ? comment.likeCount : '赞' }}
            </span>
          </div>
          <div class="action-item" @click="handleReply">
            <van-icon name="comment-o" size="14" />
            <span>回复</span>
          </div>
          <div
            v-if="comment.isOwner"
            class="action-item"
            @click="handleDelete"
          >
            <van-icon name="delete-o" size="14" />
            <span>删除</span>
          </div>
        </div>
      </div>

      <!-- 二级评论列表 -->
      <div v-if="comment.replies && comment.replies.length > 0" class="replies-list">
        <CommentItem
          v-for="reply in comment.replies"
          :key="reply.id"
          :comment="reply"
          :is-reply="true"
          @like="handleReplyLike"
          @reply="handleReplyReply"
          @delete="handleReplyDelete"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { showToast, showConfirmDialog } from "vant";
import type { CommentInterface } from "@/api/post/types";
import { toggleLikeComment, deleteComment } from "@/api/post";

interface Props {
  comment: CommentInterface;
  isReply?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  isReply: false,
});

const emit = defineEmits<{
  like: [commentId: number, isLiked: boolean];
  reply: [comment: CommentInterface];
  delete: [commentId: number];
}>();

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

// 点赞
const handleLike = async () => {
  try {
    const res = await toggleLikeComment(props.comment.id);
    // 只通过emit通知父组件更新，避免重复更新
    emit("like", props.comment.id, res.data);
  } catch (error) {
    showToast("操作失败");
  }
};

// 回复
const handleReply = () => {
  emit("reply", props.comment);
};

// 删除
const handleDelete = async () => {
  try {
    await showConfirmDialog({
      title: "确认删除",
      message: "确定要删除这条评论吗？",
    });
    
    await deleteComment(props.comment.id);
    emit("delete", props.comment.id);
    showToast("删除成功");
  } catch (error: any) {
    if (error !== "cancel") {
      showToast("删除失败");
    }
  }
};

// 处理二级评论的事件
const handleReplyLike = (commentId: number, isLiked: boolean) => {
  emit("like", commentId, isLiked);
};

const handleReplyReply = (comment: CommentInterface) => {
  emit("reply", comment);
};

const handleReplyDelete = (commentId: number) => {
  emit("delete", commentId);
};
</script>

<style lang="less" scoped>
.comment-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;

  &.is-reply {
    padding: 8px 0;
    margin-left: 12px;

    .comment-avatar {
      width: 32px !important;
      height: 32px !important;
    }
  }

  .comment-avatar {
    flex-shrink: 0;
  }

  .comment-content {
    flex: 1;
    min-width: 0;

    .comment-header {
      margin-bottom: 6px;

      .user-nickname {
        font-size: 14px;
        font-weight: 600;
        color: #323233;
      }

      .reply-to {
        font-size: 13px;
        color: #969799;
        margin-left: 4px;
      }
    }

    .comment-text {
      font-size: 14px;
      line-height: 1.6;
      color: #646566;
      margin-bottom: 8px;
      word-break: break-word;
    }

    .comment-footer {
      display: flex;
      align-items: center;
      justify-content: space-between;

      .comment-time {
        font-size: 12px;
        color: #969799;
      }

      .comment-actions {
        display: flex;
        gap: 16px;

        .action-item {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 13px;
          color: #969799;
          cursor: pointer;
          user-select: none;

          span {
            &.liked {
              color: #ff4444;
            }
          }

          &:active {
            opacity: 0.6;
          }
        }
      }
    }

    .replies-list {
      margin-top: 12px;
      padding: 12px;
      background: #f7f8fa;
      border-radius: 8px;
    }
  }
}
</style>

