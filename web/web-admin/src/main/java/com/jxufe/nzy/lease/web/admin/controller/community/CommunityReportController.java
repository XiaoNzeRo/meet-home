package com.jxufe.nzy.lease.web.admin.controller.community;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.web.admin.dto.community.PostReportHandleDto;
import com.jxufe.nzy.lease.web.admin.service.CommunityReportService;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportItemVo;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportQueryVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 圈子举报管理（管理端）。
 */
@Tag(name = "圈子管理-举报")
@RestController
@RequestMapping("/admin/community/report")
public class CommunityReportController {

    private final CommunityReportService communityReportService;

    public CommunityReportController(CommunityReportService communityReportService) {
        this.communityReportService = communityReportService;
    }

    @Operation(summary = "分页查询举报列表")
    @GetMapping("page")
    public Result<IPage<PostReportItemVo>> page(@RequestParam long current,
                                                @RequestParam long size,
                                                PostReportQueryVo queryVo) {
        Page<PostReportItemVo> page = new Page<>(current, size);
        return Result.ok(communityReportService.pagePostReport(page, queryVo));
    }

    @Operation(summary = "查询举报详情")
    @GetMapping("detail")
    public Result<PostReportDetailVo> detail(@RequestParam Long id) {
        return Result.ok(communityReportService.getDetailById(id));
    }

    @Operation(summary = "处理举报（通过/驳回）")
    @PostMapping("handle")
    public Result<?> handle(@Valid @RequestBody PostReportHandleDto dto) {
        communityReportService.handleReport(dto);
        return Result.ok();
    }
}
