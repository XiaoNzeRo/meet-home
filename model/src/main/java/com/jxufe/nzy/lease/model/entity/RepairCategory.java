package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报修类别表。
 * 支持父子级分类（parent_id=0 表示一级）。
 */
@Schema(description = "报修类别表")
@TableName(value = "repair_category")
@Data
@EqualsAndHashCode(callSuper = true)
public class RepairCategory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "父级 id（逻辑外键）")
    @TableField(value = "parent_id")
    private Long parentId;

    @Schema(description = "类别名称")
    @TableField(value = "name")
    private String name;

    @Schema(description = "排序值")
    @TableField(value = "sort")
    private Integer sort;

    @Schema(description = "是否启用（1=启用，0=禁用）")
    @TableField(value = "is_enabled")
    private Byte isEnabled;
}
