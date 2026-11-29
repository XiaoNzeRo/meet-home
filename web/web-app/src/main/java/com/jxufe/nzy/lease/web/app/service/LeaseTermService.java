package com.jxufe.nzy.lease.web.app.service;

import com.jxufe.nzy.lease.model.entity.LeaseTerm;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

// 针对表【lease_term(租期)】的数据库操作Service
public interface LeaseTermService extends IService<LeaseTerm> {

    /**
     * 根据房间 id 获取可选获取租期列表
     * @param id 房间 id
     * @return 可选获取租期列表
     */
    List<LeaseTerm> getListByRoomId(Long id);
}
