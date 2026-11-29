package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.RoomLeaseTerm;
import com.jxufe.nzy.lease.model.entity.RoomPaymentType;
import com.jxufe.nzy.lease.web.admin.service.RoomLeaseTermService;
import com.jxufe.nzy.lease.web.admin.mapper.RoomLeaseTermMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

// 针对表【room_lease_term(房间租期管理表)】的数据库操作Service实现
@Service
public class RoomLeaseTermServiceImpl extends ServiceImpl<RoomLeaseTermMapper, RoomLeaseTerm>
    implements RoomLeaseTermService{

    @Override
    public void removeByRoomId(Long id) {
        LambdaQueryWrapper<RoomLeaseTerm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomLeaseTerm::getRoomId, id);
        this.remove(wrapper);
    }

    @Override
    public void saveBatchByRoomIdAndLeaseTermList(Long id, List<Long> leaseTermIds) {
        if (!CollectionUtils.isEmpty(leaseTermIds)) {
            ArrayList<RoomLeaseTerm> list = new ArrayList<>();
            for (Long leaseTermId : leaseTermIds) {
                RoomLeaseTerm roomLeaseTerm = RoomLeaseTerm.builder().build();
                roomLeaseTerm.setRoomId(id);
                roomLeaseTerm.setLeaseTermId(leaseTermId);

                list.add(roomLeaseTerm);
            }

            this.saveBatch(list);
        }
    }
}




