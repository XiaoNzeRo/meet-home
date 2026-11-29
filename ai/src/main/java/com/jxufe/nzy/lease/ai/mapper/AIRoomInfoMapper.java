package com.jxufe.nzy.lease.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.entity.RoomInfo;

import java.util.List;

public interface AIRoomInfoMapper extends BaseMapper<RoomInfo> {

    /**
     * 查询所有已发布的房间 id
     * @return 所有房间 id 列表
     */
    List<Long> selectRoomIds();
}
