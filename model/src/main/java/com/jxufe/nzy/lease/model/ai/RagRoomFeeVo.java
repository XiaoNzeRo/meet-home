package com.jxufe.nzy.lease.model.ai;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "RAG 所需的房间的杂费信息")
public class RagRoomFeeVo {

    @Schema(description = "房间杂费项目名称")
    private String feeKeyName;

    @Schema(description = "房间杂费单位")
    private String feeUnit;

    @Schema(description = "房间杂费值 value")
    private String feeValue;

}
