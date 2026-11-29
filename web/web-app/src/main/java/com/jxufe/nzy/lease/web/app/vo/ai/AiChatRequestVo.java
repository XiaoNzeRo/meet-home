package com.jxufe.nzy.lease.web.app.vo.ai;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "ai 聊天请求信息")
public class AiChatRequestVo {

    @Schema(description = "对话记录 id")
    private String memoryId;

    @Schema(description = "用户对话消息")
    private String message;

    /**
     * 图片的 Base64 字符串（可带 data:image/...;base64, 前缀）。
     * 注意：仅在需要图像理解时传入，且图片大小不得超过 5MB。
     */
    @Schema(description = "图片Base64数据（可带 data:image/...;base64, 前缀，<=5MB）")
    private String imageBase64;

    /**
     * 图片 MIME 类型（如 image/jpeg、image/png），可选。
     * 若为空，后端默认按 image/jpeg 处理。
     */
    @Schema(description = "图片MIME类型（可选，默认 image/jpeg）")
    private String imageMimeType;

    /**
     * 图片原始文件名（仅在报修场景上传图片时必填）。
     */
    @Schema(description = "图片原始文件名（repair 场景必填）")
    private String imageFilename;

    /**
     * 业务场景标识（用于降低跨领域干扰）。
     * 建议值：rent（租房/看房）或 repair（报修）。
     */
    @Schema(description = "业务场景标识（rent/repair）")
    private String scene;

}
