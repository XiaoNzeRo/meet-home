package com.jxufe.nzy.lease.web.admin.dto.repair;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 报修类别新增/编辑入参（管理端）。
 */
@Data
@Schema(description = "报修类别新增/编辑入参")
public class RepairCategorySaveOrUpdateDto {

    @Schema(description = "主键（编辑时必填）")
    private Long id;

    @Schema(description = "父级id（0 表示一级）")
    private Long parentId;

    @Schema(description = "类别名称")
    private String name;

    @Schema(description = "排序值（越小越靠前）")
    private Integer sort;

    @Schema(description = "是否启用（1=启用，0=禁用）")
    private Byte isEnabled;
}
