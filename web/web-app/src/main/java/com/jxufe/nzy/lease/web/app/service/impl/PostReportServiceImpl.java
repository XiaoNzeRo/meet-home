package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.PostReport;
import com.jxufe.nzy.lease.web.app.mapper.PostReportMapper;
import com.jxufe.nzy.lease.web.app.service.PostReportService;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordDetailVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordItemVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordQueryVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 举报记录服务实现（用户端）。
 */
@Service
@RequiredArgsConstructor
public class PostReportServiceImpl extends ServiceImpl<PostReportMapper, PostReport>
        implements PostReportService {

    private final PostReportMapper postReportMapper;

    @Override
    public IPage<PostReportRecordItemVo> pageMyReport(Page<PostReportRecordItemVo> page,
                                                      PostReportRecordQueryVo queryVo) {
        Long userId = LoginUserHolder.get().getUserId();
        return postReportMapper.pageMyReport(page, userId, queryVo);
    }

    @Override
    public PostReportRecordDetailVo getMyReportDetail(Long id) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "举报ID不能为空");
        }
        Long userId = LoginUserHolder.get().getUserId();
        PostReportRecordDetailVo detailVo = postReportMapper.selectMyReportDetail(id, userId);
        if (detailVo == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "举报记录不存在");
        }
        return detailVo;
    }
}
