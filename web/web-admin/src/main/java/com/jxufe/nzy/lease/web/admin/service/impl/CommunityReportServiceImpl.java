package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.Post;
import com.jxufe.nzy.lease.model.entity.PostReport;
import com.jxufe.nzy.lease.model.enums.PostReportStatus;
import com.jxufe.nzy.lease.model.enums.PostStatus;
import com.jxufe.nzy.lease.web.admin.dto.community.PostReportHandleDto;
import com.jxufe.nzy.lease.web.admin.mapper.CommunityPostMapper;
import com.jxufe.nzy.lease.web.admin.mapper.CommunityReportMapper;
import com.jxufe.nzy.lease.web.admin.service.AdminNoticeService;
import com.jxufe.nzy.lease.web.admin.service.CommunityReportService;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportItemVo;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportQueryVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 帖子举报服务实现（管理端）。
 */
@Service
public class CommunityReportServiceImpl extends ServiceImpl<CommunityReportMapper, PostReport>
        implements CommunityReportService {

    private final CommunityReportMapper communityReportMapper;
    private final CommunityPostMapper communityPostMapper;
    private final AdminNoticeService adminNoticeService;

    public CommunityReportServiceImpl(CommunityReportMapper communityReportMapper,
                                      CommunityPostMapper communityPostMapper,
                                      AdminNoticeService adminNoticeService) {
        this.communityReportMapper = communityReportMapper;
        this.communityPostMapper = communityPostMapper;
        this.adminNoticeService = adminNoticeService;
    }

    @Override
    public IPage<PostReportItemVo> pagePostReport(Page<PostReportItemVo> page,
                                                  PostReportQueryVo queryVo) {
        return communityReportMapper.pagePostReport(page, queryVo);
    }

    @Override
    public PostReportDetailVo getDetailById(Long id) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "举报ID不能为空");
        }
        return communityReportMapper.selectDetailById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleReport(PostReportHandleDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "举报ID不能为空");
        }
        if (dto.getApproved() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "处理结果不能为空");
        }

        String handleRemark = dto.getHandleRemark() == null ? "" : dto.getHandleRemark().trim();
        if (!StringUtils.hasText(handleRemark)) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "处理说明不能为空");
        }
        if (handleRemark.length() > 200) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "处理说明不能超过200字");
        }

        PostReport report = this.getById(dto.getId());
        if (report == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "举报记录不存在");
        }
        if (report.getStatus() != PostReportStatus.PENDING) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "举报已处理，无法重复审核");
        }

        PostReportStatus targetStatus = dto.getApproved()
                ? PostReportStatus.APPROVED
                : PostReportStatus.REJECTED;
        Long adminId = LoginUserHolder.get().getUserId();
        LocalDateTime now = LocalDateTime.now();

        // CAS 更新，确保仅待处理记录可以流转到已处理状态
        LambdaUpdateWrapper<PostReport> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(PostReport::getId, dto.getId())
                .eq(PostReport::getStatus, PostReportStatus.PENDING)
                .set(PostReport::getStatus, targetStatus)
                .set(PostReport::getHandleUserId, adminId)
                .set(PostReport::getHandleRemark, handleRemark)
                .set(PostReport::getHandleTime, now);
        boolean updated = this.update(wrapper);
        if (!updated) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "举报状态已变更，请刷新后重试");
        }

        Post post = report.getPostId() == null ? null : communityPostMapper.selectById(report.getPostId());
        String postTitle = buildPostTitle(post, report.getPostId());

        // 举报通过后封禁帖子
        if (Boolean.TRUE.equals(dto.getApproved())
                && post != null
                && !PostStatus.BANNED.getCode().equals(post.getStatus())) {
            post.setStatus(PostStatus.BANNED.getCode());
            communityPostMapper.updateById(post);
        }

        sendNoticeToReporter(report.getReporterId(), Boolean.TRUE.equals(dto.getApproved()), postTitle,
                handleRemark, report.getPostId());
        if (Boolean.TRUE.equals(dto.getApproved())) {
            sendNoticeToReportedUser(report.getReportedUserId(), postTitle, handleRemark, report.getPostId());
        }
    }

    private void sendNoticeToReporter(Long reporterId,
                                      boolean approved,
                                      String postTitle,
                                      String handleRemark,
                                      Long postId) {
        if (reporterId == null) {
            return;
        }

        // 举报通过
        if (approved) {
            adminNoticeService.sendSystemNotice(
                    reporterId,
                    "举报成功",
                    String.format("您举报的帖子《%s》经核实已处理，处理说明：%s。", postTitle, handleRemark),
                    postId
            );
            return;
        }

        // 举报驳回
        adminNoticeService.sendSystemNotice(
                reporterId,
                "举报未通过",
                String.format("您举报的帖子《%s》未通过审核，驳回说明：%s。", postTitle, handleRemark),
                postId
        );
    }

    private void sendNoticeToReportedUser(Long reportedUserId,
                                          String postTitle,
                                          String handleRemark,
                                          Long postId) {
        if (reportedUserId == null) {
            return;
        }
        adminNoticeService.sendSystemNotice(
                reportedUserId,
                "违规处理",
                String.format("您发布的帖子《%s》因违规已被封禁，处理说明：%s。", postTitle, handleRemark),
                postId
        );
    }

    private String buildPostTitle(Post post, Long postId) {
        if (post != null && StringUtils.hasText(post.getTitle())) {
            return post.getTitle().trim();
        }
        if (postId != null) {
            return "帖子#" + postId;
        }
        return "未知帖子";
    }
}
