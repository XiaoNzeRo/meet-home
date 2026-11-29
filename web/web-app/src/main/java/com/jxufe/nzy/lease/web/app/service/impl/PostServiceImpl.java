package com.jxufe.nzy.lease.web.app.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.Post;
import com.jxufe.nzy.lease.model.entity.PostLike;
import com.jxufe.nzy.lease.model.entity.PostReport;
import com.jxufe.nzy.lease.model.entity.UserNotice;
import com.jxufe.nzy.lease.model.enums.PostReportStatus;
import com.jxufe.nzy.lease.model.enums.PostStatus;
import com.jxufe.nzy.lease.model.enums.UserNoticeType;
import com.jxufe.nzy.lease.web.app.mapper.PostLikeMapper;
import com.jxufe.nzy.lease.web.app.mapper.PostMapper;
import com.jxufe.nzy.lease.web.app.mapper.PostReportMapper;
import com.jxufe.nzy.lease.web.app.service.PostService;
import com.jxufe.nzy.lease.web.app.service.UserNoticeService;
import com.jxufe.nzy.lease.web.app.vo.post.PostDetailVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostItemVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostPublishVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostQueryVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 帖子Service实现类
 */
@Service
@Slf4j
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostLikeMapper postLikeMapper;

    @Autowired
    private PostReportMapper postReportMapper;

    @Autowired
    private UserNoticeService userNoticeService;

    @Override
    public IPage<PostItemVo> pagePostItemVo(Page<PostItemVo> page, PostQueryVo queryVo) {
        Long currentUserId = LoginUserHolder.get().getUserId();
        return postMapper.pagePostItemVo(page, queryVo, currentUserId);
    }

    @Override
    public PostDetailVo getDetailById(Long id) {
        Long currentUserId = LoginUserHolder.get().getUserId();
        PostDetailVo detailVo = postMapper.selectDetailById(id, currentUserId);
        
        if (detailVo == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子不存在、已删除或已被封禁");
        }
        
        // 增加浏览次数
        incrementViewCount(id);
        
        return detailVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishPost(PostPublishVo publishVo) {
        Long userId = LoginUserHolder.get().getUserId();
        
        Post post = new Post();
        post.setUserId(userId);
        post.setTitle(publishVo.getTitle());
        post.setContent(publishVo.getContent());
        
        // 将图片URL列表转换为JSON字符串
        if (publishVo.getImageUrls() != null && !publishVo.getImageUrls().isEmpty()) {
            post.setImageUrls(JSON.toJSONString(publishVo.getImageUrls()));
        }
        
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setViewCount(0);
        // 初始化帖子状态为“正常”
        post.setStatus(PostStatus.NORMAL.getCode());
        
        this.save(post);
        
        log.info("用户{}发布帖子成功，帖子ID: {}", userId, post.getId());
        
        return post.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long id) {
        Long userId = LoginUserHolder.get().getUserId();
        
        Post post = this.getById(id);
        if (post == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子不存在");
        }
        
        // 只有帖子作者可以删除帖子（管理员权限后续可扩展）
        if (!post.getUserId().equals(userId)) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "无权删除该帖子");
        }
        
        this.removeById(id);
        
        log.info("用户{}删除帖子成功，帖子ID: {}", userId, id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean toggleLikePost(Long id) {
        Long userId = LoginUserHolder.get().getUserId();
        
        // 检查帖子是否存在
        Post post = this.getById(id);
        if (post == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子不存在");
        }

        // 帖子已封禁时禁止互动
        if (!PostStatus.NORMAL.getCode().equals(post.getStatus())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子已被封禁，无法点赞");
        }
        
        // 检查是否已点赞
        LambdaQueryWrapper<PostLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostLike::getPostId, id);
        wrapper.eq(PostLike::getUserId, userId);
        PostLike existingLike = postLikeMapper.selectOne(wrapper);
        
        if (existingLike != null) {
            // 取消点赞
            postLikeMapper.deleteById(existingLike.getId());
            
            // 更新帖子点赞数
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            this.updateById(post);
            
            log.info("用户{}取消点赞帖子，帖子ID: {}", userId, id);
            return false;
        } else {
            // 点赞
            PostLike postLike = new PostLike();
            postLike.setPostId(id);
            postLike.setUserId(userId);
            postLikeMapper.insert(postLike);
            
            // 更新帖子点赞数
            post.setLikeCount(post.getLikeCount() + 1);
            this.updateById(post);

            // 发送点赞通知
            if (!post.getUserId().equals(userId)) {
                UserNotice notice = new UserNotice();
                notice.setUserId(post.getUserId());
                notice.setSenderId(userId);
                notice.setType(UserNoticeType.LIKE_POST);
                notice.setTitle("收到新的点赞");
                notice.setContent("赞了你的帖子");
                notice.setTargetId(id);
                notice.setPostId(id);
                notice.setIsRead(false);
                userNoticeService.saveNotice(notice);
            }
            
            log.info("用户{}点赞帖子，帖子ID: {}", userId, id);
            return true;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reportPost(Long id, PostReportVo reportVo) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "帖子 id 不能为空");
        }
        if (reportVo == null || reportVo.getReason() == null || reportVo.getReason().trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "举报理由不能为空");
        }

        Long userId = LoginUserHolder.get().getUserId();
        String reason = reportVo.getReason().trim();
        if (reason.length() > 200) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "举报理由不能超过200字");
        }

        // 检查帖子是否存在
        Post post = this.getById(id);
        if (post == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子不存在");
        }

        // 不允许举报自己的帖子
        if (post.getUserId() != null && post.getUserId().equals(userId)) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "不能举报自己的帖子");
        }

        // 封禁帖子不再接受举报（避免重复处理）
        if (!PostStatus.NORMAL.getCode().equals(post.getStatus())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "帖子已被封禁，无需重复举报");
        }

        // 同一用户对同一帖子只允许举报一次
        LambdaQueryWrapper<PostReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostReport::getPostId, id)
                .eq(PostReport::getReporterId, userId);
        Long count = postReportMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "你已举报过该帖子");
        }

        PostReport report = new PostReport();
        report.setPostId(id);
        report.setReportedUserId(post.getUserId());
        report.setReporterId(userId);
        report.setReason(reason);
        report.setStatus(PostReportStatus.PENDING);

        postReportMapper.insert(report);

        log.info("用户{}举报帖子成功，帖子ID: {}", userId, id);
    }

    @Override
    public void incrementViewCount(Long id) {
        Post post = this.getById(id);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            this.updateById(post);
        }
    }
}

