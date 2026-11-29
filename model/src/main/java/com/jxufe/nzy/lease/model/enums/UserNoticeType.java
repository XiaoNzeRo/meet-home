package com.jxufe.nzy.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum UserNoticeType implements BaseEnum {
    SYSTEM(1, "系统通知"),
    LIKE_POST(2, "点赞帖子"),
    LIKE_COMMENT(3, "点赞评论"),
    REPLY_POST(4, "回复帖子"),
    REPLY_COMMENT(5, "回复评论");

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String name;
}

