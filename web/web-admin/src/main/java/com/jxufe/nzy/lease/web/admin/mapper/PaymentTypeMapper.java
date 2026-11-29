package com.jxufe.nzy.lease.web.admin.mapper;

import com.jxufe.nzy.lease.model.entity.PaymentType;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

// 针对表【payment_type(支付方式表)】的数据库操作Mapper
public interface PaymentTypeMapper extends BaseMapper<PaymentType> {

    /**
     * 根据房间 id 查询支付方式列表
     * @param id 房间 id
     * @return 支付方式列表
     */
    List<PaymentType> getListByRoomId(Long id);
}




