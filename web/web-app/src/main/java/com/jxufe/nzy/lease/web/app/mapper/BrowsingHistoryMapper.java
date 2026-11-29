package com.jxufe.nzy.lease.web.app.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.BrowsingHistory;
import com.jxufe.nzy.lease.web.app.vo.history.HistoryItemVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

// 针对表【browsing_history(浏览历史)】的数据库操作Mapper
public interface BrowsingHistoryMapper extends BaseMapper<BrowsingHistory> {

    /**
     * 根据用户 id 获取指定用户的浏览记录
     * @param page 分页条件
     * @param userId 用户 id
     * @return 指定用户的浏览记录
     */
    IPage<HistoryItemVo> pageHistoryItemVoByUserId(Page<HistoryItemVo> page, Long userId);
}




