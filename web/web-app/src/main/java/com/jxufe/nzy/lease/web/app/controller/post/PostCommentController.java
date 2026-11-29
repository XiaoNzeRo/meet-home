package com.jxufe.nzy.lease.web.app.controller.post;

import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.web.app.service.PostCommentService;
import com.jxufe.nzy.lease.web.app.vo.post.CommentPublishVo;
import com.jxufe.nzy.lease.web.app.vo.post.CommentVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论 Controller
 */
@Tag(name = "圈子-评论管理")
@RestController
@RequestMapping("/app/comment")
@RequiredArgsConstructor
public class PostCommentController {

    private final PostCommentService postCommentService;

    @Operation(summary = "获取评论列表")
    @GetMapping("list/{postId}")
    public Result<List<CommentVo>> getCommentList(@PathVariable Long postId) {
        List<CommentVo> comments = postCommentService.getCommentListByPostId(postId);
        return Result.ok(comments);
    }

    @Operation(summary = "发布评论")
    @PostMapping("publish")
    public Result<Long> publishComment(@RequestBody CommentPublishVo publishVo) {
        Long commentId = postCommentService.publishComment(publishVo);
        return Result.ok(commentId);
    }

    @Operation(summary = "删除评论")
    @DeleteMapping("delete/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        postCommentService.deleteComment(id);
        return Result.ok();
    }

    @Operation(summary = "点赞/取消点赞评论")
    @PostMapping("like/{id}")
    public Result<Boolean> toggleLikeComment(@PathVariable Long id) {
        Boolean isLiked = postCommentService.toggleLikeComment(id);
        return Result.ok(isLiked);
    }
}

