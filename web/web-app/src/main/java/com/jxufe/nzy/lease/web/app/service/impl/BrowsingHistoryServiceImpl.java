package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.BrowsingHistory;
import com.jxufe.nzy.lease.web.app.mapper.BrowsingHistoryMapper;
import com.jxufe.nzy.lease.web.app.service.BrowsingHistoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.app.vo.history.HistoryItemVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;


@Service
public class BrowsingHistoryServiceImpl extends ServiceImpl<BrowsingHistoryMapper, BrowsingHistory>
        implements BrowsingHistoryService {

    private BrowsingHistoryMapper browsingHistoryMapper;

    @Autowired
    public void setBrowsingHistoryMapper(BrowsingHistoryMapper browsingHistoryMapper) {
        this.browsingHistoryMapper = browsingHistoryMapper;
    }

    @Override
    public IPage<HistoryItemVo> pageHistoryItemVoByUserId(Page<HistoryItemVo> page, Long userId) {
        return browsingHistoryMapper.pageHistoryItemVoByUserId(page, userId);
    }

    @Override
    @Async
    public void saveHistory(Long userId, Long roomId) {
        LambdaQueryWrapper<BrowsingHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BrowsingHistory::getUserId, userId)
                        .eq(BrowsingHistory::getRoomId, roomId);

        BrowsingHistory browsingHistory = browsingHistoryMapper.selectOne(wrapper);

        if (browsingHistory != null) {
            browsingHistory.setBrowseTime(new Date());

            browsingHistoryMapper.updateById(browsingHistory);
        } else {
            browsingHistory = new BrowsingHistory();
            browsingHistory.setRoomId(roomId);
            browsingHistory.setUserId(userId);
            browsingHistory.setBrowseTime(new Date());

            browsingHistoryMapper.insert(browsingHistory);
        }
    }
}