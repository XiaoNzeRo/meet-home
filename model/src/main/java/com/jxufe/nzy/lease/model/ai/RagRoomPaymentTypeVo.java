package com.jxufe.nzy.lease.model.ai;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "RAG 所需的房间的支付方式信息")
public class RagRoomPaymentTypeVo {

    @Schema(description = "支付方式名称")
    private String paymentTypeName;

    @Schema(description = "每次支付租期数")
    private Integer count;

    @Schema(description = "支付方式附加描述")
    private String additionalInfo;

}
