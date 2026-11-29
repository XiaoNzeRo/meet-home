package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报修图片表。
 */
@Schema(description = "报修图片表")
@TableName(value = "repair_order_image")
@Data
@EqualsAndHashCode(callSuper = true)
public class RepairOrderImage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "报修工单 id（逻辑外键）")
    @TableField(value = "repair_order_id")
    private Long repairOrderId;

    @Schema(description = "图片地址")
    @TableField(value = "url")
    private String url;

    @Schema(description = "排序值")
    @TableField(value = "sort")
    private Integer sort;
}
