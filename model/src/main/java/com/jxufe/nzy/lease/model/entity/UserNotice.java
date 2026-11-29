package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jxufe.nzy.lease.model.enums.UserNoticeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_notice")
@Schema(description = "用户通知表")
public class UserNotice extends BaseEntity {

    @Schema(description = "接收通知的用户 ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "发送通知的用户 ID")
    @TableField("sender_id")
    private Long senderId;

    @Schema(description = "通知类型")
    @TableField("type")
    private UserNoticeType type;

    @Schema(description = "通知标题")
    @TableField("title")
    private String title;

    @Schema(description = "通知内容")
    @TableField("content")
    private String content;

    @Schema(description = "目标对象 ID")
    @TableField("target_id")
    private Long targetId;

    @Schema(description = "关联的帖子 ID")
    @TableField("post_id")
    private Long postId;

    @Schema(description = "是否已读：0-未读，1-已读")
    @TableField("is_read")
    private Boolean isRead;
}

