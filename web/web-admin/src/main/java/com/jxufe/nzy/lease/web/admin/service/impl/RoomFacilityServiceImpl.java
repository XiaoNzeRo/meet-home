package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.RoomAttrValue;
import com.jxufe.nzy.lease.model.entity.RoomFacility;
import com.jxufe.nzy.lease.web.admin.service.RoomFacilityService;
import com.jxufe.nzy.lease.web.admin.mapper.RoomFacilityMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

// 针对表【room_facility(房间&配套关联表)】的数据库操作Service实现
@Service
public class RoomFacilityServiceImpl extends ServiceImpl<RoomFacilityMapper, RoomFacility>
    implements RoomFacilityService{

    @Override
    public void removeByRoomId(Long id) {
        LambdaQueryWrapper<RoomFacility> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomFacility::getRoomId, id);
        this.remove(wrapper);
    }

    @Override
    public void saveBatchByRoomIdAndFacilityInfoList(Long id, List<Long> facilityInfoIds) {
        if (!CollectionUtils.isEmpty(facilityInfoIds)) {
            ArrayList<RoomFacility> list = new ArrayList<>();
            for (Long facilityInfoId : facilityInfoIds) {
                RoomFacility roomFacility = RoomFacility.builder().build();
                roomFacility.setRoomId(id);
                roomFacility.setFacilityId(facilityInfoId);

                list.add(roomFacility);
            }

            this.saveBatch(list);
        }
    }
}




