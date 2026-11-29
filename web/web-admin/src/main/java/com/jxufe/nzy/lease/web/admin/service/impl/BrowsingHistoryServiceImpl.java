package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.BrowsingHistory;
import com.jxufe.nzy.lease.web.admin.service.BrowsingHistoryService;
import com.jxufe.nzy.lease.web.admin.mapper.BrowsingHistoryMapper;
import org.springframework.stereotype.Service;

// 针对表【browsing_history(浏览历史)】的数据库操作Service实现
@Service
public class BrowsingHistoryServiceImpl extends ServiceImpl<BrowsingHistoryMapper, BrowsingHistory>
    implements BrowsingHistoryService{

}




