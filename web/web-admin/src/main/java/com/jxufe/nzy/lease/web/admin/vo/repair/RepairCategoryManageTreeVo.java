package com.jxufe.nzy.lease.web.admin.vo.repair;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 报修类别树形结构（管理端，包含启用状态与排序）。
 */
@Data
@Schema(description = "报修类别管理树形结构")
public class RepairCategoryManageTreeVo {

    @Schema(description = "类别id")
    private Long id;

    @Schema(description = "父级id")
    private Long parentId;

    @Schema(description = "类别名称")
    private String name;

    @Schema(description = "排序值")
    private Integer sort;

    @Schema(description = "是否启用（1=启用，0=禁用）")
    private Byte isEnabled;

    @Schema(description = "子类别列表")
    private List<RepairCategoryManageTreeVo> children = new ArrayList<>();
}
