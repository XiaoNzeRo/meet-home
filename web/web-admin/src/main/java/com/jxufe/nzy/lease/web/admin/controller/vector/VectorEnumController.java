package com.jxufe.nzy.lease.web.admin.controller.vector;

import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.enums.BaseEnum;
import com.jxufe.nzy.lease.model.enums.VectorDataType;
import com.jxufe.nzy.lease.model.enums.VectorIndexStatus;
import com.jxufe.nzy.lease.web.admin.vo.common.EnumOptionVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 向量枚举字典接口。
 * 统一提供向量相关枚举的 value/label 选项，前端禁止硬编码文本。
 */
@Tag(name = "向量枚举管理")
@RestController
@RequestMapping("/admin/vector")
public class VectorEnumController {

    @Operation(summary = "获取向量类型枚举列表")
    @GetMapping("type/list")
    public Result<List<EnumOptionVo>> listVectorTypes() {
        return Result.ok(buildOptions(VectorDataType.values()));
    }

    @Operation(summary = "获取向量索引状态枚举列表")
    @GetMapping("status/list")
    public Result<List<EnumOptionVo>> listVectorStatuses() {
        return Result.ok(buildOptions(VectorIndexStatus.values()));
    }

    /**
     * 将 BaseEnum 转换为前端可直接使用的选项列表。
     * @param enums 枚举数组
     * @return value/label 选项列表
     */
    private <T extends BaseEnum> List<EnumOptionVo> buildOptions(T[] enums) {
        return Arrays.stream(enums)
                .map(item -> {
                    EnumOptionVo option = new EnumOptionVo();
                    option.setValue(item.getCode());
                    option.setLabel(item.getName());
                    return option;
                })
                .collect(Collectors.toList());
    }
}
