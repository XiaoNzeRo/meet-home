package com.jxufe.nzy.lease.web.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.PostReport;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordDetailVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordItemVo;
import com.jxufe.nzy.lease.web.app.vo.post.PostReportRecordQueryVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 帖子举报 Mapper（用户端）。
 */
@Mapper
public interface PostReportMapper extends BaseMapper<PostReport> {

    /**
     * 分页查询当前登录用户的举报记录。
     */
    IPage<PostReportRecordItemVo> pageMyReport(Page<PostReportRecordItemVo> page,
                                               @Param("userId") Long userId,
                                               @Param("queryVo") PostReportRecordQueryVo queryVo);

    /**
     * 查询当前登录用户的举报详情。
     */
    PostReportRecordDetailVo selectMyReportDetail(@Param("id") Long id,
                                                  @Param("userId") Long userId);
}
