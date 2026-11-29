package com.jxufe.nzy.lease.web.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.PaymentOrder;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import com.jxufe.nzy.lease.web.app.vo.payment.PaymentOrderItemVo;

import java.util.List;

/**
 * 针对表【payment_order(支付订单表)】的数据库操作Service
 */
public interface PaymentOrderService extends IService<PaymentOrder> {

    /**
     * 创建签约首付订单
     * 幂等：同一租约同一业务类型若已有PENDING订单则直接返回
     *
     * @param agreementId 租约ID
     * @param userId      当前登录用户ID
     * @return 订单详情
     */
    PaymentOrderItemVo createSigningRentOrder(Long agreementId, String userId);

    /**
     * 根据用户ID查询订单列表
     *
     * @param userId  用户ID
     * @param bizType 业务类型（可为null）
     * @param status  订单状态（可为null）
     * @return 订单列表
     */
    List<PaymentOrderItemVo> listByUserId(String userId, PayBizType bizType, PayOrderStatus status);

    /**
     * 根据订单号查询订单详情
     *
     * @param orderNo 订单号
     * @return 订单详情
     */
    PaymentOrderItemVo getDetailByOrderNo(String orderNo);

    /**
     * 模拟支付成功
     *
     * @param orderNo 订单号
     * @param userId  当前登录用户ID
     */
    void mockPaySuccess(String orderNo, String userId);

    /**
     * 根据租约ID获取待支付订单（不区分biz_type）
     *
     * @param agreementId 租约ID
     * @param userId      当前登录用户ID
     * @return 待支付订单详情，若不存在返回null
     */
    PaymentOrderItemVo getPendingByAgreementId(Long agreementId, String userId);
}
