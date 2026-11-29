package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.RoomAttrValue;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

// 针对表【room_attr_value(房间&基本属性值关联表)】的数据库操作Service
public interface RoomAttrValueService extends IService<RoomAttrValue> {

    /**
     * 根据房间 id 删除房间属性关系
     * @param id 房间 id
     */
    void removeByRoomId(Long id);

    /**
     * 根据房间 id 和属性值 id 列表，保存房间属性值关系
     * @param id 房间 id
     * @param attrValueIds 属性值列表
     */
    void saveBatchByRoomIdAndAttrValueList(Long id, List<Long> attrValueIds);
}
