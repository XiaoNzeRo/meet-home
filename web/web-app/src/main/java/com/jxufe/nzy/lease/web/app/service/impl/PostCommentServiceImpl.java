package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.CommentLike;
import com.jxufe.nzy.lease.model.entity.Post;
import com.jxufe.nzy.lease.model.entity.PostComment;
import com.jxufe.nzy.lease.model.entity.UserNotice;
import com.jxufe.nzy.lease.model.enums.PostStatus;
import com.jxufe.nzy.lease.model.enums.UserNoticeType;
import com.jxufe.nzy.lease.web.app.mapper.CommentLikeMapper;
import com.jxufe.nzy.lease.web.app.mapper.PostCommentMapper;
import com.jxufe.nzy.lease.web.app.mapper.PostMapper;
import com.jxufe.nzy.lease.web.app.service.PostCommentService;
import com.jxufe.nzy.lease.web.app.service.UserNoticeService;
import com.jxufe.nzy.lease.web.app.vo.post.CommentPublishVo;
import com.jxufe.nzy.lease.web.app.vo.post.CommentVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论Service实现类
 */
@Service
@Slf4j
public class PostCommentServiceImpl extends ServiceImpl<PostCommentMapper, PostComment> implements PostCommentService {

    @Autowired
    private PostCommentMapper postCommentMapper;

    @Autowired
    private CommentLikeMapper commentLikeMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserNoticeService userNoticeService;

    @Override
    public List<CommentVo> getCommentListByPostId(Long postId) {
        Long currentUserId = LoginUserHolder.get().getUserId();

        // 评论列表只对“正常帖子”开放，作者可查看被封禁帖子
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子不存在");
        }
        if (!PostStatus.NORMAL.getCode().equals(post.getStatus())
                && (post.getUserId() == null || !post.getUserId().equals(currentUserId))) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子已被封禁");
        }

        List<CommentVo> allComments = postCommentMapper.selectCommentListByPostId(postId, currentUserId);
        
        // 将评论组织成树形结构
        Map<Long, List<CommentVo>> replyMap = allComments.stream()
            .filter(comment -> comment.getParentId() != null)
            .collect(Collectors.groupingBy(CommentVo::getParentId));
        
        // 只返回一级评论，并设置它们的replies
        List<CommentVo> topLevelComments = allComments.stream()
            .filter(comment -> comment.getParentId() == null)
            .peek(comment -> comment.setReplies(replyMap.getOrDefault(comment.getId(), new ArrayList<>())))
            .collect(Collectors.toList());
        
        return topLevelComments;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishComment(CommentPublishVo publishVo) {
        Long userId = LoginUserHolder.get().getUserId();
        
        // 检查帖子是否存在
        Post post = postMapper.selectById(publishVo.getPostId());
        if (post == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子不存在");
        }

        // 帖子已封禁时禁止评论
        if (!PostStatus.NORMAL.getCode().equals(post.getStatus())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子已被封禁，无法评论");
        }
        
        PostComment comment = new PostComment();
        comment.setPostId(publishVo.getPostId());
        comment.setUserId(userId);
        comment.setParentId(publishVo.getParentId());
        comment.setReplyToUserId(publishVo.getReplyToUserId());
        comment.setContent(publishVo.getContent());
        comment.setLikeCount(0);
        comment.setStatus(0);
        
        this.save(comment);
        
        // 更新帖子评论数
        post.setCommentCount(post.getCommentCount() + 1);
        postMapper.updateById(post);
        
        // 发送评论通知
        UserNotice notice = new UserNotice();
        notice.setSenderId(userId);
        notice.setIsRead(false);
        notice.setTargetId(comment.getId());
        notice.setPostId(post.getId());

        if (publishVo.getParentId() == null) {
            // 回复帖子，通知帖子作者
            if (!post.getUserId().equals(userId)) {
                notice.setUserId(post.getUserId());
                notice.setType(UserNoticeType.REPLY_POST);
                notice.setTitle("收到新的评论");
                notice.setContent("评论了你的帖子");
                userNoticeService.saveNotice(notice);
            }
        } else {
            // 回复评论，通知被回复的人
            Long targetUserId = publishVo.getReplyToUserId();
            if (targetUserId == null) {
                PostComment parentComment = this.getById(publishVo.getParentId());
                if (parentComment != null) {
                    targetUserId = parentComment.getUserId();
                }
            }

            if (targetUserId != null && !targetUserId.equals(userId)) {
                notice.setUserId(targetUserId);
                notice.setType(UserNoticeType.REPLY_COMMENT);
                notice.setTitle("收到新的回复");
                notice.setContent("回复了你的评论");
                userNoticeService.saveNotice(notice);
            }
        }
        
        log.info("用户{}发布评论成功，评论ID: {}", userId, comment.getId());
        
        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        Long userId = LoginUserHolder.get().getUserId();
        
        PostComment comment = this.getById(id);
        if (comment == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "评论不存在");
        }
        
        // 只有评论作者可以删除评论（管理员权限后续可扩展）
        if (!comment.getUserId().equals(userId)) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "无权删除该评论");
        }
        
        this.removeById(id);
        
        // 更新帖子评论数
        Post post = postMapper.selectById(comment.getPostId());
        if (post != null) {
            post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
            postMapper.updateById(post);
        }
        
        log.info("用户{}删除评论成功，评论ID: {}", userId, id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean toggleLikeComment(Long id) {
        Long userId = LoginUserHolder.get().getUserId();
        
        // 检查评论是否存在
        PostComment comment = this.getById(id);
        if (comment == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "评论不存在");
        }

        // 帖子已封禁时禁止点赞评论
        Post post = postMapper.selectById(comment.getPostId());
        if (post == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子不存在");
        }
        if (!PostStatus.NORMAL.getCode().equals(post.getStatus())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子已被封禁，无法点赞评论");
        }
        
        // 检查是否已点赞
        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getCommentId, id);
        wrapper.eq(CommentLike::getUserId, userId);
        CommentLike existingLike = commentLikeMapper.selectOne(wrapper);
        
        if (existingLike != null) {
            // 取消点赞
            commentLikeMapper.deleteById(existingLike.getId());
            
            // 更新评论点赞数
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
            this.updateById(comment);
            
            log.info("用户{}取消点赞评论，评论ID: {}", userId, id);
            return false;
        } else {
            // 点赞
            CommentLike commentLike = new CommentLike();
            commentLike.setCommentId(id);
            commentLike.setUserId(userId);
            commentLikeMapper.insert(commentLike);
            
            // 更新评论点赞数
            comment.setLikeCount(comment.getLikeCount() + 1);
            this.updateById(comment);
            
            // 发送点赞通知
            if (!comment.getUserId().equals(userId)) {
                UserNotice notice = new UserNotice();
                notice.setUserId(comment.getUserId());
                notice.setSenderId(userId);
                notice.setType(UserNoticeType.LIKE_COMMENT);
                notice.setTitle("收到新的点赞");
                notice.setContent("赞了你的评论");
                notice.setTargetId(id);
                notice.setPostId(comment.getPostId());
                notice.setIsRead(false);
                userNoticeService.saveNotice(notice);
            }
            
            log.info("用户{}点赞评论，评论ID: {}", userId, id);
            return true;
        }
    }
}

