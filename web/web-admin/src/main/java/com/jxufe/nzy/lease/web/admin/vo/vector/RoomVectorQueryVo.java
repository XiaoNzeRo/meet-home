package com.jxufe.nzy.lease.web.admin.vo.vector;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 房间向量管理查询条件。
 */
@Data
@Schema(description = "房间向量管理查询条件")
public class RoomVectorQueryVo {

    @Schema(description = "省份id")
    private Long provinceId;

    @Schema(description = "城市id")
    private Long cityId;

    @Schema(description = "区域id")
    private Long districtId;

    @Schema(description = "公寓id")
    private Long apartmentId;

    @Schema(description = "房间号（支持模糊匹配）")
    private String roomNumber;

    @Schema(description = "向量索引状态")
    private Integer status;
}
