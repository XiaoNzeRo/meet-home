package com.jxufe.nzy.lease.web.admin.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 饼图项数据。
 */
@Data
@Schema(description = "饼图项数据")
public class DashboardPieItemVo {

    @Schema(description = "编码")
    private Integer code;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "值")
    private BigDecimal value;
}
