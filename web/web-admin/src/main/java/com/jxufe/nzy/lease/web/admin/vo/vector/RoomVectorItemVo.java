package com.jxufe.nzy.lease.web.admin.vo.vector;

import com.jxufe.nzy.lease.model.enums.ReleaseStatus;
import com.jxufe.nzy.lease.model.enums.VectorIndexStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 房间向量管理列表项。
 * 该 VO 为展示专用，不继承实体类。
 */
@Data
@Schema(description = "房间向量管理列表项")
public class RoomVectorItemVo {

    @Schema(description = "房间id")
    private Long roomId;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "租金（元/月）")
    private BigDecimal rent;

    @Schema(description = "公寓id")
    private Long apartmentId;

    @Schema(description = "公寓名称")
    private String apartmentName;

    @Schema(description = "所在省份")
    private String provinceName;

    @Schema(description = "所在城市")
    private String cityName;

    @Schema(description = "所在区域")
    private String districtName;

    @Schema(description = "房间发布状态")
    private ReleaseStatus isRelease;

    @Schema(description = "向量索引状态")
    private VectorIndexStatus status;

    @Schema(description = "向量分片数量")
    private Integer chunkCount;

    @Schema(description = "最后索引时间")
    private LocalDateTime lastIndexTime;

    @Schema(description = "最近一次错误信息")
    private String lastError;
}
