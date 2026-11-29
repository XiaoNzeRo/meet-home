package com.jxufe.nzy.lease.ai.mapper;

import com.jxufe.nzy.lease.model.entity.PaymentType;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.ai.RagRoomPaymentTypeVo;

import java.util.List;

// 针对表【payment_type(支付方式表)】的数据库操作Mapper
public interface AIPaymentTypeMapper extends BaseMapper<PaymentType> {

    /**
     * 根据房间 id 获取可选支付方式列表（RAG）
     * @param id 房间 id
     * @return 可选支付方式列表（RAG）
     */
    List<RagRoomPaymentTypeVo> selectRagListByRoomId(Long id);
}
