package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.RoomAttrValue;
import com.jxufe.nzy.lease.web.admin.service.RoomAttrValueService;
import com.jxufe.nzy.lease.web.admin.mapper.RoomAttrValueMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

// 针对表【room_attr_value(房间&基本属性值关联表)】的数据库操作Service实现
@Service
public class RoomAttrValueServiceImpl extends ServiceImpl<RoomAttrValueMapper, RoomAttrValue>
    implements RoomAttrValueService{

    @Override
    public void removeByRoomId(Long id) {
        LambdaQueryWrapper<RoomAttrValue> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomAttrValue::getRoomId, id);
        this.remove(wrapper);
    }

    @Override
    public void saveBatchByRoomIdAndAttrValueList(Long id, List<Long> attrValueIds) {
        if (!CollectionUtils.isEmpty(attrValueIds)) {
            ArrayList<RoomAttrValue> list = new ArrayList<>();
            for (Long attrValueId : attrValueIds) {
                RoomAttrValue roomAttrValue = RoomAttrValue.builder().build();
                roomAttrValue.setRoomId(id);
                roomAttrValue.setAttrValueId(attrValueId);

                list.add(roomAttrValue);
            }

            this.saveBatch(list);
        }
    }
}




