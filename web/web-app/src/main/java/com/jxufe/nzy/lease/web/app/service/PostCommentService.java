package com.jxufe.nzy.lease.web.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.PostComment;
import com.jxufe.nzy.lease.web.app.vo.post.CommentPublishVo;
import com.jxufe.nzy.lease.web.app.vo.post.CommentVo;

import java.util.List;

/**
 * 评论Service接口
 */
public interface PostCommentService extends IService<PostComment> {

    /**
     * 查询帖子的评论列表（包含二级评论）
     * @param postId 帖子ID
     * @return 评论列表
     */
    List<CommentVo> getCommentListByPostId(Long postId);

    /**
     * 发布评论
     * @param publishVo 发布请求
     * @return 评论ID
     */
    Long publishComment(CommentPublishVo publishVo);

    /**
     * 删除评论
     * @param id 评论ID
     */
    void deleteComment(Long id);

    /**
     * 点赞/取消点赞评论
     * @param id 评论ID
     * @return 是否点赞成功（true-点赞，false-取消点赞）
     */
    Boolean toggleLikeComment(Long id);
}

