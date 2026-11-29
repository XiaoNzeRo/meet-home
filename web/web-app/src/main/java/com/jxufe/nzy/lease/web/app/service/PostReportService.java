package com.jxufe.nzy.lease.web.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.PostReport;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordDetailVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordItemVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordQueryVo;

/**
 * 举报记录服务（用户端）。
 */
public interface PostReportService extends IService<PostReport> {

    /**
     * 分页查询当前用户的举报记录。
     */
    IPage<PostReportRecordItemVo> pageMyReport(Page<PostReportRecordItemVo> page,
                                               PostReportRecordQueryVo queryVo);

    /**
     * 查询当前用户的举报记录详情。
     */
    PostReportRecordDetailVo getMyReportDetail(Long id);
}
