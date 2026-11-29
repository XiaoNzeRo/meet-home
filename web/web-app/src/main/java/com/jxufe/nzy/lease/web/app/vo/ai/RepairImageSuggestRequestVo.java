package com.jxufe.nzy.lease.web.app.vo.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 报修图片识别请求参数。
 * 仅用于图像模型识别，不触发文本模型。
 */
@Data
@Schema(description = "报修图片识别请求")
public class RepairImageSuggestRequestVo {

    /**
     * 图片 Base64 数据（可带 data:image/...;base64, 前缀）。
     */
    @Schema(description = "图片Base64数据（可带 data:image/...;base64, 前缀）")
    private String imageBase64;

    /**
     * 图片 MIME 类型（可选，默认 image/jpeg）。
     */
    @Schema(description = "图片MIME类型（可选，默认 image/jpeg）")
    private String imageMimeType;
}
