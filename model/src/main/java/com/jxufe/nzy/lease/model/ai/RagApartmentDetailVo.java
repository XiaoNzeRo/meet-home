package com.jxufe.nzy.lease.model.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "RAG 所需房间对应公寓的详情信息")
public class RagApartmentDetailVo {

    @Schema(description = "公寓 id")
    private Long apartmentId;

    @Schema(description = "公寓名称")
    private String apartmentName;

    @Schema(description = "公寓简介")
    private String apartmentIntro;

    @Schema(description = "公寓所在省 id")
    private Long provinceId;

    @Schema(description = "公寓所在省")
    private String provinceName;

    @Schema(description = "公寓所在市 id")
    private Long cityId;

    @Schema(description = "公寓所在市")
    private String cityName;

    @Schema(description = "公寓所在区 id")
    private Long districtId;

    @Schema(description = "公寓所在区")
    private String districtName;

    @Schema(description = "公寓所在详细地址")
    private String addressDetail;

    @Schema(description = "公寓前台电话")
    private String phone;

}
