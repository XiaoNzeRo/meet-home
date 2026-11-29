package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.RoomPaymentType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

// 针对表【room_payment_type(房间&支付方式关联表)】的数据库操作Service
public interface RoomPaymentTypeService extends IService<RoomPaymentType> {

    /**
     * 根据房间 id 删除房间支付方式关系
     * @param id 房间 id
     */
    void removeByRoomId(Long id);

    /**
     * 根据房间 id 和支付方式 id 列表，批量插入房间支付方式关系
     * @param id 房间 id
     * @param paymentTypeIds 支付方式 id 列表
     */
    void saveBatchByRoomIdAndPaymentTypeList(Long id, List<Long> paymentTypeIds);
}
