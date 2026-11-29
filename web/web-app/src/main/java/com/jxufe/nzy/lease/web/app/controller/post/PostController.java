package com.jxufe.nzy.lease.web.app.controller.post;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.enums.PostStatus;
import com.jxufe.nzy.lease.web.app.service.PostReportService;
import com.jxufe.nzy.lease.web.app.service.PostService;
import com.jxufe.nzy.lease.web.app.vo.post.PostDetailVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostItemVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostPublishVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostQueryVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordDetailVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordItemVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordQueryVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostStatusOptionVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 帖子 Controller。
 */
@Tag(name = "圈子-帖子管理")
@RestController
@RequestMapping("/app/post")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final PostReportService postReportService;

    @Operation(summary = "分页查询帖子列表")
    @GetMapping("page")
    public Result<IPage<PostItemVo>> pagePost(@RequestParam long current,
                                              @RequestParam long size,
                                              PostQueryVo queryVo) {
        Page<PostItemVo> page = new Page<>(current, size);
        IPage<PostItemVo> result = postService.pagePostItemVo(page, queryVo);
        return Result.ok(result);
    }

    @Operation(summary = "获取帖子详情")
    @GetMapping("detail/{id}")
    public Result<PostDetailVo> getPostDetail(@PathVariable Long id) {
        PostDetailVo detailVo = postService.getDetailById(id);
        return Result.ok(detailVo);
    }

    @Operation(summary = "发布帖子")
    @PostMapping("publish")
    public Result<Long> publishPost(@RequestBody PostPublishVo publishVo) {
        Long postId = postService.publishPost(publishVo);
        return Result.ok(postId);
    }

    @Operation(summary = "删除帖子")
    @DeleteMapping("delete/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return Result.ok();
    }

    @Operation(summary = "点赞/取消点赞帖子")
    @PostMapping("like/{id}")
    public Result<Boolean> toggleLikePost(@PathVariable Long id) {
        Boolean isLiked = postService.toggleLikePost(id);
        return Result.ok(isLiked);
    }

    @Operation(summary = "举报帖子")
    @PostMapping("report/{id}")
    public Result<?> reportPost(@PathVariable Long id, @RequestBody PostReportVo reportVo) {
        postService.reportPost(id, reportVo);
        return Result.ok();
    }

    @Operation(summary = "分页查询我的举报记录")
    @GetMapping("report/page")
    public Result<IPage<PostReportRecordItemVo>> pageMyReport(@RequestParam long current,
                                                               @RequestParam long size,
                                                               PostReportRecordQueryVo queryVo) {
        Page<PostReportRecordItemVo> page = new Page<>(current, size);
        return Result.ok(postReportService.pageMyReport(page, queryVo));
    }

    @Operation(summary = "查询我的举报记录详情")
    @GetMapping("report/detail/{id}")
    public Result<PostReportRecordDetailVo> getMyReportDetail(@PathVariable Long id) {
        return Result.ok(postReportService.getMyReportDetail(id));
    }

    @Operation(summary = "获取帖子状态选项")
    @GetMapping("status/options")
    public Result<List<PostStatusOptionVo>> statusOptions() {
        List<PostStatusOptionVo> options = new ArrayList<>();
        for (PostStatus status : PostStatus.values()) {
            PostStatusOptionVo option = new PostStatusOptionVo();
            option.setValue(status.getCode());
            option.setLabel(status.getName());
            options.add(option);
        }
        return Result.ok(options);
    }
}
