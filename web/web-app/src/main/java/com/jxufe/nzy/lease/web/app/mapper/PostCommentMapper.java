package com.jxufe.nzy.lease.web.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.entity.PostComment;
import com.jxufe.nzy.lease.web.app.vo.post.CommentVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论Mapper
 */
public interface PostCommentMapper extends BaseMapper<PostComment> {

    /**
     * 查询帖子的评论列表（包含二级评论）
     * @param postId 帖子ID
     * @param currentUserId 当前用户ID
     * @return 评论列表
     */
    List<CommentVo> selectCommentListByPostId(@Param("postId") Long postId,
                                               @Param("currentUserId") Long currentUserId);
}

