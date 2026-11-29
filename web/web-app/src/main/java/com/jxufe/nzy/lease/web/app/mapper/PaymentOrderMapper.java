package com.jxufe.nzy.lease.web.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.entity.PaymentOrder;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import com.jxufe.nzy.lease.web.app.vo.payment.PaymentOrderItemVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 针对表【payment_order(支付订单表)】的数据库操作Mapper
 */
public interface PaymentOrderMapper extends BaseMapper<PaymentOrder> {

    /**
     * 根据用户ID查询支付订单列表（带房间公寓信息）
     *
     * @param userId  用户ID
     * @param bizType 业务类型（可为null，表示不限）
     * @param status  订单状态（可为null，表示不限）
     * @return 支付订单列表
     */
    List<PaymentOrderItemVo> listByUserId(@Param("userId") String userId,
                                          @Param("bizType") PayBizType bizType,
                                          @Param("status") PayOrderStatus status);

    /**
     * 根据订单号查询订单详情（带房间公寓信息）
     *
     * @param orderNo 订单号
     * @return 订单详情
     */
    PaymentOrderItemVo getDetailByOrderNo(@Param("orderNo") String orderNo);
}
