package com.jxufe.nzy.lease.model.ai;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "RAG 所需的房间的标签信息")
public class RagRoomLabelVo {

    @Schema(description = "标签名称")
    private String labelName;

}
