package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.RoomLeaseTerm;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

// 针对表【room_lease_term(房间租期管理表)】的数据库操作Service
public interface RoomLeaseTermService extends IService<RoomLeaseTerm> {

    /**
     * 根据房间 id 删除房间租期关系
     * @param id 房间 id
     */
    void removeByRoomId(Long id);

    /**
     * 根据房间 id 和租期 id 列表，批量插入房间租期关系
     * @param id 房间 id
     * @param leaseTermIds 租期 id 列表
     */
    void saveBatchByRoomIdAndLeaseTermList(Long id, List<Long> leaseTermIds);
}
