package com.jxufe.nzy.lease.web.admin.controller.community;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.web.admin.dto.community.PostStatusUpdateDto;
import com.jxufe.nzy.lease.web.admin.service.CommunityPostService;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostItemVo;
import com.jxufe.nzy.lease.web.admin.vo.community.CommunityPostQueryVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * 圈子帖子管理（管理端）。
 */
@Tag(name = "圈子管理-帖子")
@RestController
@RequestMapping("/admin/community/post")
public class CommunityPostController {

    private final CommunityPostService communityPostService;

    public CommunityPostController(CommunityPostService communityPostService) {
        this.communityPostService = communityPostService;
    }

    @Operation(summary = "分页查询帖子列表")
    @GetMapping("page")
    public Result<IPage<CommunityPostItemVo>> page(@RequestParam long current,
                                                   @RequestParam long size,
                                                   CommunityPostQueryVo queryVo) {
        Page<CommunityPostItemVo> page = new Page<>(current, size);
        return Result.ok(communityPostService.pageCommunityPost(page, queryVo));
    }

    @Operation(summary = "查询帖子详情")
    @GetMapping("detail")
    public Result<CommunityPostDetailVo> detail(@RequestParam Long id) {
        return Result.ok(communityPostService.getDetailById(id));
    }

    @Operation(summary = "更新帖子状态（封禁/启用）")
    @PostMapping("status/update")
    public Result<?> updateStatus(@RequestBody PostStatusUpdateDto dto) {
        communityPostService.updateStatus(dto);
        return Result.ok();
    }
}
