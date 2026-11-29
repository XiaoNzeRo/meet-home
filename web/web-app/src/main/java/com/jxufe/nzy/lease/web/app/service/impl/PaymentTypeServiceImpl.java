package com.jxufe.nzy.lease.web.app.service.impl;

import com.jxufe.nzy.lease.model.entity.PaymentType;
import com.jxufe.nzy.lease.web.app.mapper.PaymentTypeMapper;
import com.jxufe.nzy.lease.web.app.mapper.RoomPaymentTypeMapper;
import com.jxufe.nzy.lease.web.app.service.PaymentTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class PaymentTypeServiceImpl extends ServiceImpl<PaymentTypeMapper, PaymentType>
    implements PaymentTypeService{

    PaymentTypeMapper paymentTypeMapper;

    @Autowired
    public void setPaymentTypeMapper(PaymentTypeMapper paymentTypeMapper) {
        this.paymentTypeMapper = paymentTypeMapper;
    }

    @Override
    public List<PaymentType> getListByRoomId(Long id) {
        return paymentTypeMapper.getListByRoomId(id);
    }
}




