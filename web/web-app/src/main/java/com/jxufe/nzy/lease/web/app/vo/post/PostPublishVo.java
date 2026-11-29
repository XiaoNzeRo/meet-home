package com.jxufe.nzy.lease.web.app.vo.post;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 发布帖子请求VO
 */
@Schema(description = "发布帖子请求")
@Data
public class PostPublishVo {

    @Schema(description = "标题（可选）")
    private String title;

    @Schema(description = "帖子内容", required = true)
    private String content;

    @Schema(description = "图片URL列表")
    private List<String> imageUrls;
}

