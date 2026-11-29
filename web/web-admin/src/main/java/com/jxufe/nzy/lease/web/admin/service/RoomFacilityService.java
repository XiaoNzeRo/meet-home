package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.RoomFacility;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

// 针对表【room_facility(房间&配套关联表)】的数据库操作Service
public interface RoomFacilityService extends IService<RoomFacility> {

    /**
     * 根据房间 id 删除房间配套关系
     * @param id 房间 id
     */
    void removeByRoomId(Long id);

    /**
     * 根据房间 id 和配套 id 列表，批量增加房间配套关系
     * @param id 房间 id
     * @param facilityInfoIds 配套 id 列表
     */
    void saveBatchByRoomIdAndFacilityInfoList(Long id, List<Long> facilityInfoIds);
}
