package com.jxufe.nzy.lease.web.admin.dto.bill;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 新增待支付账单请求（管理端）。
 */
@Data
@Schema(description = "新增待支付账单请求")
public class BillCreateDto {

    @Schema(description = "公寓ID", required = true)
    @NotNull(message = "公寓ID不能为空")
    private Long apartmentId;

    @Schema(description = "房间ID", required = true)
    @NotNull(message = "房间ID不能为空")
    private Long roomId;

    @Schema(description = "租约ID", required = true)
    @NotNull(message = "租约ID不能为空")
    private Long leaseAgreementId;

    @Schema(description = "租客ID", required = true)
    @NotBlank(message = "租客ID不能为空")
    private String userId;

    @Schema(description = "业务类型：3-水费，4-电费，5-物业费", required = true)
    @NotNull(message = "业务类型不能为空")
    private Integer bizType;

    @Schema(description = "账单金额", required = true)
    @NotNull(message = "账单金额不能为空")
    @DecimalMin(value = "0.01", inclusive = true, message = "账单金额必须大于0")
    private BigDecimal amount;

    @Schema(description = "账单周期开始日期（yyyy-MM-dd）")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate periodStartDate;

    @Schema(description = "账单周期结束日期（yyyy-MM-dd）")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate periodEndDate;

    @Schema(description = "备注（最多200字）")
    @Size(max = 200, message = "备注不能超过200字")
    private String remark;
}
