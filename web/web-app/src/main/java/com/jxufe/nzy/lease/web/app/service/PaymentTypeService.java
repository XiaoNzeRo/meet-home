package com.jxufe.nzy.lease.web.app.service;

import com.jxufe.nzy.lease.model.entity.PaymentType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

// 针对表【payment_type(支付方式表)】的数据库操作Service
public interface PaymentTypeService extends IService<PaymentType> {

    /**
     * 根据房间 id 获取可选支付方式列表
     * @param id 房间 id
     * @return 可选支付方式列表
     */
    List<PaymentType> getListByRoomId(Long id);

}
