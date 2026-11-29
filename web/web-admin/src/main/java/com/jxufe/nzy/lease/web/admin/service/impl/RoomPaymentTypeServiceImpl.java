package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.RoomLabel;
import com.jxufe.nzy.lease.model.entity.RoomPaymentType;
import com.jxufe.nzy.lease.web.admin.service.RoomPaymentTypeService;
import com.jxufe.nzy.lease.web.admin.mapper.RoomPaymentTypeMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

// 针对表【room_payment_type(房间&支付方式关联表)】的数据库操作Service实现
@Service
public class RoomPaymentTypeServiceImpl extends ServiceImpl<RoomPaymentTypeMapper, RoomPaymentType>
    implements RoomPaymentTypeService{

    @Override
    public void removeByRoomId(Long id) {
        LambdaQueryWrapper<RoomPaymentType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomPaymentType::getRoomId, id);
        this.remove(wrapper);
    }

    @Override
    public void saveBatchByRoomIdAndPaymentTypeList(Long id, List<Long> paymentTypeIds) {
        if (!CollectionUtils.isEmpty(paymentTypeIds)) {
            ArrayList<RoomPaymentType> list = new ArrayList<>();
            for (Long paymentTypeId : paymentTypeIds) {
                RoomPaymentType roomPaymentType = RoomPaymentType.builder().build();
                roomPaymentType.setRoomId(id);
                roomPaymentType.setPaymentTypeId(paymentTypeId);

                list.add(roomPaymentType);
            }

            this.saveBatch(list);
        }
    }
}




