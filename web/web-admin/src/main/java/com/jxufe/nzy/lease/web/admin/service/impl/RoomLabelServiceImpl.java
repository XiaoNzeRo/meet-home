package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.RoomAttrValue;
import com.jxufe.nzy.lease.model.entity.RoomFacility;
import com.jxufe.nzy.lease.model.entity.RoomLabel;
import com.jxufe.nzy.lease.web.admin.service.RoomLabelService;
import com.jxufe.nzy.lease.web.admin.mapper.RoomLabelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

// 针对表【room_label(房间&标签关联表)】的数据库操作Service实现
@Service
public class RoomLabelServiceImpl extends ServiceImpl<RoomLabelMapper, RoomLabel>
    implements RoomLabelService{

    @Override
    public void removeByRoomId(Long id) {
        LambdaQueryWrapper<RoomLabel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomLabel::getRoomId, id);
        this.remove(wrapper);
    }

    @Override
    public void saveBatchByRoomIdAndLabelInfoList(Long id, List<Long> labelInfoIds) {
        if (!CollectionUtils.isEmpty(labelInfoIds)) {
            ArrayList<RoomLabel> list = new ArrayList<>();
            for (Long labelInfoId : labelInfoIds) {
                RoomLabel roomLabel = RoomLabel.builder().build();
                roomLabel.setRoomId(id);
                roomLabel.setLabelId(labelInfoId);

                list.add(roomLabel);
            }

            this.saveBatch(list);
        }
    }
}




