package com.jxufe.nzy.lease.web.admin.controller.community;

import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.enums.BaseEnum;
import com.jxufe.nzy.lease.model.enums.PostReportStatus;
import com.jxufe.nzy.lease.model.enums.PostStatus;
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
 * 圈子枚举字典接口（管理端）。
 */
@Tag(name = "圈子枚举管理")
@RestController
@RequestMapping("/admin/community")
public class CommunityEnumController {

    @Operation(summary = "获取帖子状态枚举列表")
    @GetMapping("post/status/options")
    public Result<List<EnumOptionVo>> listPostStatusOptions() {
        return Result.ok(buildOptions(PostStatus.values()));
    }

    @Operation(summary = "获取举报状态枚举列表")
    @GetMapping("report/status/options")
    public Result<List<EnumOptionVo>> listReportStatusOptions() {
        return Result.ok(buildOptions(PostReportStatus.values()));
    }

    /**
     * 将 BaseEnum 转换为前端可直接使用的选项列表。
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
