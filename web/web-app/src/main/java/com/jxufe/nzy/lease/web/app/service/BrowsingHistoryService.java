package com.jxufe.nzy.lease.web.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.login.LoginUser;
import com.jxufe.nzy.lease.model.entity.BrowsingHistory;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.web.app.vo.history.HistoryItemVo;

// 针对表【browsing_history(浏览历史)】的数据库操作Service
public interface BrowsingHistoryService extends IService<BrowsingHistory> {

    /**
     * 根据用户 id 获取指定用户的浏览记录
     * @param page 分页条件
     * @param userId 用户 id
     * @return 指定用户的浏览记录
     */
    IPage<HistoryItemVo> pageHistoryItemVoByUserId(Page<HistoryItemVo> page, Long userId);


    /**
     * 根据用户 id 和用户浏览的房间 id 保存用户的浏览历史
     * @param userId 用户 id
     * @param roomId 房间 id
     */
    void saveHistory(Long userId, Long roomId);
}
