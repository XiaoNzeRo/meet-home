package com.jxufe.nzy.lease.web.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.PostReport;
import com.jxufe.nzy.lease.web.admin.dto.community.PostReportHandleDto;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportItemVo;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportQueryVo;

/**
 * 帖子举报服务（管理端）。
 */
public interface CommunityReportService extends IService<PostReport> {

    /**
     * 分页查询举报列表
     */
    IPage<PostReportItemVo> pagePostReport(Page<PostReportItemVo> page,
                                           PostReportQueryVo queryVo);

    /**
     * 查询举报详情
     */
    PostReportDetailVo getDetailById(Long id);

    /**
     * 处理举报（通过/驳回）
     */
    void handleReport(PostReportHandleDto dto);
}
