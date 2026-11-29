package com.jxufe.nzy.lease.web.admin.vo.room;

import com.jxufe.nzy.lease.model.entity.LeaseTerm;
import com.jxufe.nzy.lease.model.entity.PaymentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 租约创建/编辑时的房间可选项
 * 说明：支付方式、可选租期应当由房间的配置决定
 */
@Data
@Schema(description = "房间租约可选项（支付方式、可选租期）")
public class RoomAgreementOptionsVo {

    @Schema(description = "该房间支持的支付方式列表")
    private List<PaymentType> paymentTypeList;

    @Schema(description = "该房间支持的可选租期列表")
    private List<LeaseTerm> leaseTermList;
}

