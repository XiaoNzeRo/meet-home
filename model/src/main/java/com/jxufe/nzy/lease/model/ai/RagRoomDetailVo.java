package com.jxufe.nzy.lease.model.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


@Data
@Schema(description = "RAG 所需的房间详情信息")
public class RagRoomDetailVo {

    @Schema(description = "房间 id（表）")
    private Long roomId;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "租金")
    private BigDecimal rent;

    @Schema(description = "房间的所有属性信息")
    private List<RagRoomAttrVo> ragRoomAttrVoList;

    @Schema(description = "房间的所有设施信息")
    private List<RagRoomFacilitiesVo> ragRoomFacilitiesVoList;

    @Schema(description = "房间的所有标签信息")
    private List<RagRoomLabelVo> ragRoomLabelVoList;

    @Schema(description = "房间的可选租期信息")
    private List<RagRoomLeaseTermVo> ragRoomLeaseTermVoList;

    @Schema(description = "房间的可选支付方式信息")
    private List<RagRoomPaymentTypeVo> ragRoomPaymentTypeVoList;

    @Schema(description = "房间的所有杂费信息")
    private List<RagRoomFeeVo> ragRoomFeeVoList;

    @Schema(description = "房间所在公寓的详情信息")
    private RagApartmentDetailVo ragApartmentDetailVo;

}
