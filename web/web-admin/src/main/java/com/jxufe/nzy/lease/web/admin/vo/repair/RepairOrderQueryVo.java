package com.jxufe.nzy.lease.web.admin.vo.repair;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 报修工单查询条件。
 */
@Data
@Schema(description = "报修工单查询条件")
public class RepairOrderQueryVo {

    @Schema(description = "公寓所在省份")
    private Long provinceId;

    @Schema(description = "公寓所在城市")
    private Long cityId;

    @Schema(description = "公寓所在区域")
    private Long districtId;

    @Schema(description = "公寓 id")
    private Long apartmentId;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "联系人电话")
    private String contactPhone;

    @Schema(description = "工单状态")
    private Integer status;
}
