package com.jxufe.nzy.lease.web.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.PostReport;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportItemVo;
import com.jxufe.nzy.lease.web.admin.vo.community.PostReportQueryVo;
import org.apache.ibatis.annotations.Param;

/**
 * 帖子举报 Mapper（管理端）。
 */
public interface CommunityReportMapper extends BaseMapper<PostReport> {

    /**
     * 分页查询举报列表
     */
    IPage<PostReportItemVo> pagePostReport(Page<PostReportItemVo> page,
                                           @Param("queryVo") PostReportQueryVo queryVo);

    /**
     * 查询举报详情
     */
    PostReportDetailVo selectDetailById(@Param("id") Long id);
}
