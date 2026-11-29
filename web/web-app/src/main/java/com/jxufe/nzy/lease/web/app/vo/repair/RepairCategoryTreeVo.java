package com.jxufe.nzy.lease.web.app.vo.repair;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 报修类别树形结构返回对象。
 */
@Data
@Schema(description = "报修类别树形结构")
public class RepairCategoryTreeVo {

    @Schema(description = "类别id")
    private Long id;

    @Schema(description = "类别名称")
    private String name;

    @Schema(description = "子类别列表")
    private List<RepairCategoryTreeVo> children = new ArrayList<>();
}
