package com.jxufe.nzy.lease.web.admin.dto.bill;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 待支付账单更新请求（管理端）。
 */
@Data
@Schema(description = "待支付账单更新请求")
public class BillUpdateDto {

    @Schema(description = "账单ID", required = true)
    private Long id;

    @Schema(description = "账单金额", required = true)
    private BigDecimal amount;

    @Schema(description = "账单周期开始日期（yyyy-MM-dd）")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate periodStartDate;

    @Schema(description = "账单周期结束日期（yyyy-MM-dd）")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate periodEndDate;

    @Schema(description = "备注")
    private String remark;
}
