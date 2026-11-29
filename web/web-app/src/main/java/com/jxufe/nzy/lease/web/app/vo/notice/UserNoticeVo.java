package com.jxufe.nzy.lease.web.app.vo.notice;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jxufe.nzy.lease.model.enums.UserNoticeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "用户通知VO")
public class UserNoticeVo {

    @Schema(description = "通知ID")
    private Long id;

    @Schema(description = "通知类型")
    private UserNoticeType type;

    @Schema(description = "通知标题")
    private String title;

    @Schema(description = "通知内容")
    private String content;

    @Schema(description = "目标对象ID")
    private Long targetId;

    @Schema(description = "关联的帖子ID")
    private Long postId;

    @Schema(description = "是否已读")
    private Boolean isRead;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "发送人ID")
    private Long senderId;

    @Schema(description = "发送人昵称")
    private String senderNickname;

    @Schema(description = "发送人头像")
    private String senderAvatarUrl;
}

