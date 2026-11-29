package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.RoomLabel;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

// 针对表【room_label(房间&标签关联表)】的数据库操作Service
public interface RoomLabelService extends IService<RoomLabel> {

    /**
     * 根据房间 id 删除房间标签关系
     * @param id 房间 id
     */
    void removeByRoomId(Long id);

    /**
     * 根据房间 id 和标签 id 列表，批量增加房间标签关系
     * @param id 房间 id
     * @param labelInfoIds 标签 id 列表
     */
    void saveBatchByRoomIdAndLabelInfoList(Long id, List<Long> labelInfoIds);
}
