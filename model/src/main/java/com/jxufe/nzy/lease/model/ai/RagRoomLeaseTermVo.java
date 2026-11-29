package com.jxufe.nzy.lease.model.ai;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "RAG 所需的房间的可选租期信息")
public class RagRoomLeaseTermVo {

    @Schema(description = "房间租期数")
    private Integer count;

    @Schema(description = "房间租期单位（年/月等）")
    private String unit;

}
