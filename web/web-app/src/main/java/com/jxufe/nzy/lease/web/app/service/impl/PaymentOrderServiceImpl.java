package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.entity.PaymentOrder;
import com.jxufe.nzy.lease.model.entity.PaymentType;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayChannel;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import com.jxufe.nzy.lease.web.app.mapper.LeaseAgreementMapper;
import com.jxufe.nzy.lease.web.app.mapper.PaymentOrderMapper;
import com.jxufe.nzy.lease.web.app.mapper.PaymentTypeMapper;
import com.jxufe.nzy.lease.model.enums.UserNoticeType;
import com.jxufe.nzy.lease.model.entity.UserNotice;
import com.jxufe.nzy.lease.web.app.service.PaymentOrderService;
import com.jxufe.nzy.lease.web.app.service.UserNoticeService;
import com.jxufe.nzy.lease.web.app.vo.payment.PaymentOrderItemVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentOrderServiceImpl extends ServiceImpl<PaymentOrderMapper, PaymentOrder>
        implements PaymentOrderService {

    private final PaymentOrderMapper paymentOrderMapper;
    private final LeaseAgreementMapper leaseAgreementMapper;
    private final PaymentTypeMapper paymentTypeMapper;
    private final UserNoticeService userNoticeService;

    @Autowired
    public PaymentOrderServiceImpl(PaymentOrderMapper paymentOrderMapper,
                                   LeaseAgreementMapper leaseAgreementMapper,
                                   PaymentTypeMapper paymentTypeMapper,
                                   UserNoticeService userNoticeService) {
        this.paymentOrderMapper = paymentOrderMapper;
        this.leaseAgreementMapper = leaseAgreementMapper;
        this.paymentTypeMapper = paymentTypeMapper;
        this.userNoticeService = userNoticeService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentOrderItemVo createSigningRentOrder(Long agreementId, String userId) {
        // 1. 查询租约信息
        LeaseAgreement agreement = leaseAgreementMapper.selectById(agreementId);
        if (agreement == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约不存在");
        }

        // 2. 校验租约状态必须是 SIGNING（签约待确认）
        if (agreement.getStatus() != LeaseStatus.SIGNING) {
            // 如果已经是 WAITING_PAYMENT，检查是否有PENDING订单
            if (agreement.getStatus() == LeaseStatus.WAITING_PAYMENT) {
                PaymentOrderItemVo existingOrder = getExistingPendingOrder(agreementId,
                        PayBizType.SIGNING_RENT);
                if (existingOrder != null) {
                    return existingOrder;
                }
            }
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约状态不正确，无法创建支付订单");
        }

        // 3. 幂等检查：同一租约+业务类型是否已有PENDING订单
        PaymentOrderItemVo existingOrder = getExistingPendingOrder(agreementId, PayBizType.SIGNING_RENT);
        if (existingOrder != null) {
            return existingOrder;
        }

        // 4. 计算金额：押金 + 租金 * payMonthCount
        BigDecimal deposit = agreement.getDeposit();
        BigDecimal rent = agreement.getRent();
        
        PaymentType paymentType = paymentTypeMapper.selectById(agreement.getPaymentTypeId());
        int payMonthCount = 1;
        if (paymentType != null && paymentType.getPayMonthCount() != null) {
            try {
                payMonthCount = Integer.parseInt(paymentType.getPayMonthCount());
            } catch (NumberFormatException e) {
                payMonthCount = 1;
            }
        }
        
        BigDecimal amount = deposit.add(rent.multiply(BigDecimal.valueOf(payMonthCount)));

        // 5. 生成订单号
        String orderNo = generateOrderNo();

        // 6. 创建支付订单
        PaymentOrder order = new PaymentOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setLeaseAgreementId(agreementId);
        order.setRoomId(agreement.getRoomId());
        order.setApartmentId(agreement.getApartmentId());
        order.setBizType(PayBizType.SIGNING_RENT);
        order.setAmount(amount);
        order.setStatus(PayOrderStatus.PENDING);
        order.setPayChannel(PayChannel.MOCK);
        order.setRemark("签约首付：押金" + deposit + "元 + 首期租金" + rent + "×" + payMonthCount + "月");
        LocalDate leaseStart = toLocalDate(agreement.getLeaseStartDate());
        if (leaseStart != null) {
            order.setPeriodStartDate(leaseStart);
            order.setPeriodEndDate(leaseStart.plusMonths(payMonthCount));
        }
        
        paymentOrderMapper.insert(order);

        // 7. 更新租约状态为 WAITING_PAYMENT
        LambdaUpdateWrapper<LeaseAgreement> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(LeaseAgreement::getId, agreementId)
                .eq(LeaseAgreement::getStatus, LeaseStatus.SIGNING) // 乐观锁条件
                .set(LeaseAgreement::getStatus, LeaseStatus.WAITING_PAYMENT);
        int updated = leaseAgreementMapper.update(null, updateWrapper);
        if (updated == 0) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约状态已变更，请刷新后重试");
        }

        // 8. 返回订单详情
        return paymentOrderMapper.getDetailByOrderNo(orderNo);
    }

    @Override
    public List<PaymentOrderItemVo> listByUserId(String userId, PayBizType bizType, PayOrderStatus status) {
        return paymentOrderMapper.listByUserId(userId, bizType, status);
    }

    @Override
    public PaymentOrderItemVo getDetailByOrderNo(String orderNo) {
        return paymentOrderMapper.getDetailByOrderNo(orderNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void mockPaySuccess(String orderNo, String userId) {
        // 1. 查询订单
        LambdaQueryWrapper<PaymentOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaymentOrder::getOrderNo, orderNo);
        PaymentOrder order = paymentOrderMapper.selectOne(queryWrapper);

        if (order == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "订单不存在");
        }

        // 2. 校验订单属于当前用户
        if (!userId.equals(order.getUserId())) {
            throw new LeaseException(ResultCodeEnum.ILLEGAL_REQUEST.getCode(), "无权操作此订单");
        }

        // 3. 校验订单状态为 PENDING
        if (order.getStatus() != PayOrderStatus.PENDING) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "订单状态不正确，无法支付");
        }

        // 4. 更新订单状态为 PAID
        String mockTradeNo = "MOCK_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
        
        LambdaUpdateWrapper<PaymentOrder> orderUpdateWrapper = new LambdaUpdateWrapper<>();
        orderUpdateWrapper.eq(PaymentOrder::getId, order.getId())
                .eq(PaymentOrder::getStatus, PayOrderStatus.PENDING) // 乐观锁
                .set(PaymentOrder::getStatus, PayOrderStatus.PAID)
                .set(PaymentOrder::getPayTime, LocalDateTime.now())
                .set(PaymentOrder::getMockTradeNo, mockTradeNo);
        int orderUpdated = paymentOrderMapper.update(null, orderUpdateWrapper);
        if (orderUpdated == 0) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "订单已被处理，请刷新后重试");
        }

        // 4.1 发送支付成功系统通知
        sendPaymentSuccessNotice(order);

        // 5. 如果是签约首付，更新租约状态为 SIGNED
        if (order.getBizType() == PayBizType.SIGNING_RENT) {
            LambdaUpdateWrapper<LeaseAgreement> agreementUpdateWrapper = new LambdaUpdateWrapper<>();
            agreementUpdateWrapper.eq(LeaseAgreement::getId, order.getLeaseAgreementId())
                    .eq(LeaseAgreement::getStatus, LeaseStatus.WAITING_PAYMENT) // 乐观锁
                    .set(LeaseAgreement::getStatus, LeaseStatus.SIGNED)
                    .set(LeaseAgreement::getUserId, userId);
            int agreementUpdated = leaseAgreementMapper.update(null, agreementUpdateWrapper);
            if (agreementUpdated == 0) {
                throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约状态已变更，请刷新后重试");
            }
        }

    }

    @Override
    public PaymentOrderItemVo getPendingByAgreementId(Long agreementId, String userId) {
        // 查询该租约下最新的 PENDING 订单（不区分biz_type）
        LambdaQueryWrapper<PaymentOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaymentOrder::getLeaseAgreementId, agreementId)
                .eq(PaymentOrder::getUserId, userId)
                .eq(PaymentOrder::getStatus, PayOrderStatus.PENDING)
                .orderByDesc(PaymentOrder::getCreateTime)
                .last("limit 1");
        
        PaymentOrder order = paymentOrderMapper.selectOne(queryWrapper);
        if (order == null) {
            return null;
        }
        
        return paymentOrderMapper.getDetailByOrderNo(order.getOrderNo());
    }

    /**
     * 查询已存在的 PENDING 订单
     */
    private PaymentOrderItemVo getExistingPendingOrder(Long agreementId, PayBizType bizType) {
        LambdaQueryWrapper<PaymentOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaymentOrder::getLeaseAgreementId, agreementId)
                .eq(PaymentOrder::getBizType, bizType)
                .eq(PaymentOrder::getStatus, PayOrderStatus.PENDING);

        PaymentOrder existing = paymentOrderMapper.selectOne(queryWrapper);
        if (existing != null) {
            return paymentOrderMapper.getDetailByOrderNo(existing.getOrderNo());
        }

        return null;
    }

    /**
     * 发送支付成功系统通知。
     * @param order 支付订单
     */
    private void sendPaymentSuccessNotice(PaymentOrder order) {
        if (order == null) {
            return;
        }
        String bizText = order.getBizType() == PayBizType.SIGNING_RENT ? "签约首付" : "租金账单";
        String content = String.format("您的%s支付已完成（订单号：%s，金额：%s元）。如有疑问请联系管理员。",
                bizText,
                order.getOrderNo(),
                order.getAmount());
        Long noticeUserId = parseUserId(order.getUserId());
        if (noticeUserId == null) {
            return;
        }
        UserNotice notice = new UserNotice();
        notice.setUserId(noticeUserId);
        notice.setType(UserNoticeType.SYSTEM);
        notice.setTitle("支付成功通知");
        notice.setContent(content);
        notice.setTargetId(order.getId());
        notice.setIsRead(false);
        userNoticeService.saveNotice(notice);
    }

    /**
     * 解析用户ID字符串为 Long。
     * @param userId 用户ID字符串
     * @return Long 用户ID（解析失败返回 null）
     */
    private Long parseUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(userId);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * 生成订单号：时间戳 + 随机数
     */
    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String random = String.valueOf((int) (Math.random() * 900000 + 100000));
        return "PAY" + timestamp + random;
    }

    private LocalDate toLocalDate(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
