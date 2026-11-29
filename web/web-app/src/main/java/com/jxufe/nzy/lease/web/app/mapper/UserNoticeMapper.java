package com.jxufe.nzy.lease.web.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.UserNotice;
import com.jxufe.nzy.lease.web.app.vo.notice.UserNoticeVo;
import org.apache.ibatis.annotations.Param;

public interface UserNoticeMapper extends BaseMapper<UserNotice> {
    IPage<UserNoticeVo> pageNotice(Page<UserNoticeVo> page, @Param("userId") Long userId);
}

