package com.jxufe.nzy.lease.model.ai;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "RAG 所需的房间的属性信息")
public class RagRoomAttrVo {

    @Schema(description = "房间属性 key")
    private String attrKey;

    @Schema(description = "房间属性 value")
    private String attrValue;

}
