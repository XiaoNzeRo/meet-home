package com.jxufe.nzy.lease.model.ai;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "RAG 所需的房间的设施信息")
public class RagRoomFacilitiesVo {

    @Schema(description = "设施名称")
    private String facilityName;

}
