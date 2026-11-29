package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.entity.PaymentOrder;
import com.jxufe.nzy.lease.model.entity.PaymentType;
import com.jxufe.nzy.lease.model.entity.UserNotice;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayChannel;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import com.jxufe.nzy.lease.model.enums.UserNoticeType;
import com.jxufe.nzy.lease.web.app.mapper.LeaseAgreementMapper;
import com.jxufe.nzy.lease.web.app.mapper.PaymentOrderMapper;
import com.jxufe.nzy.lease.web.app.mapper.PaymentTypeMapper;
import com.jxufe.nzy.lease.web.app.service.RentBillService;
import com.jxufe.nzy.lease.web.app.service.UserNoticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RentBillServiceImpl implements RentBillService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final LeaseAgreementMapper leaseAgreementMapper;
    private final PaymentOrderMapper paymentOrderMapper;
    private final PaymentTypeMapper paymentTypeMapper;
    private final UserNoticeService userNoticeService;
    private final PlatformTransactionManager transactionManager;

    @Override
    public void generateRentBills() {
        // 获取所有有效租约
        List<LeaseAgreement> agreements = leaseAgreementMapper.selectList(
                new LambdaQueryWrapper<LeaseAgreement>()
                        .in(LeaseAgreement::getStatus, LeaseStatus.getOccupiedStatuses())
                        .isNotNull(LeaseAgreement::getUserId)
                        .eq(LeaseAgreement::getIsDeleted, 0)
        );

        if (agreements.isEmpty()) {
            return;
        }

        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
        for (LeaseAgreement agreement : agreements) {
            transactionTemplate.execute(status -> {
                try {
                    generateSingleAgreementBill(agreement);
                } catch (Exception e) {
                    status.setRollbackOnly();
                    log.error("租金账单生成失败，leaseAgreementId={}", agreement.getId(), e);
                }
                return null;
            });
        }
    }

    private void generateSingleAgreementBill(LeaseAgreement agreement) {
        // 租约及其相关信息需要存在
        if (agreement == null
                || agreement.getLeaseStartDate() == null
                || agreement.getLeaseEndDate() == null
                || agreement.getPaymentTypeId() == null
                || agreement.getRent() == null) {
            return;
        }

        // 若已有未支付租金订单，则不重复出账
        if (hasPendingRentOrder(agreement.getId())) {
            return;
        }

        // 时间存在且合法
        LocalDate leaseStart = toLocalDate(agreement.getLeaseStartDate());
        LocalDate leaseEnd = toLocalDate(agreement.getLeaseEndDate());
        if (leaseStart == null || leaseEnd == null || !leaseEnd.isAfter(leaseStart)) {
            return;
        }

        // 每次支付月份存在且合法
        int payMonthCount = resolvePayMonthCount(agreement.getPaymentTypeId());
        if (payMonthCount <= 0) {
            return;
        }

        // 获取最近未覆盖（缴费）开始日期
        LocalDate paidThrough = resolvePaidThrough(agreement.getId(), leaseStart, payMonthCount);
        if (paidThrough == null) {
            return;
        }

        // 若当前时间还未超过已覆盖（缴费）日期则跳过
        if (!LocalDate.now().isAfter(paidThrough) && !LocalDate.now().isEqual(paidThrough)) {
            return;
        }

        // 若下一期账单超过了租约的终止日期，则跳过
        if (!paidThrough.isBefore(leaseEnd)) {
            return;
        }

        // 计算新账单的开始和结束日期
        LocalDate periodStart = paidThrough;
        LocalDate periodEnd = paidThrough.plusMonths(payMonthCount);
        if (periodEnd.isAfter(leaseEnd)) {
            periodEnd = leaseEnd;
        }

        // 计算账单覆盖的月份数
        long months = ChronoUnit.MONTHS.between(periodStart, periodEnd);
        if (months <= 0) {
            return;
        }

        // 计算账单金额
        BigDecimal amount = agreement.getRent().multiply(BigDecimal.valueOf(months));

        // 创建账单
        PaymentOrder order = new PaymentOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(agreement.getUserId());
        order.setLeaseAgreementId(agreement.getId());
        order.setRoomId(agreement.getRoomId());
        order.setApartmentId(agreement.getApartmentId());
        order.setBizType(PayBizType.MONTHLY_RENT);
        order.setAmount(amount);
        order.setStatus(PayOrderStatus.PENDING);
        order.setPayChannel(PayChannel.MOCK);
        order.setPeriodStartDate(periodStart);
        order.setPeriodEndDate(periodEnd);
        order.setRemark(String.format("租金账单：%s × %d月（%s至%s）",
                agreement.getRent(), months,
                DATE_FORMAT.format(periodStart),
                DATE_FORMAT.format(periodEnd)));

        paymentOrderMapper.insert(order);

        // 发送通知给客户
        sendRentBillNotice(order, periodStart, periodEnd, amount);
    }

    /**
     * 判断对应租约是否存在未支付完成的账单（不包含杂费等）
     * @param agreementId 租约 id
     * @return true or false
     */
    private boolean hasPendingRentOrder(Long agreementId) {
        LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentOrder::getLeaseAgreementId, agreementId)
                .in(PaymentOrder::getBizType, PayBizType.SIGNING_RENT, PayBizType.MONTHLY_RENT)
                .eq(PaymentOrder::getStatus, PayOrderStatus.PENDING)
                .last("limit 1");

        return paymentOrderMapper.selectOne(wrapper) != null;
    }

    /**
     * 获取最后一个已支付账单所覆盖到的最后日期
     * @param agreementId 租约 id
     * @param leaseStart 租约开始时间
     * @param payMonthCount 每次支付月份数
     * @return 最后一个已支付账单所覆盖到的最后日期
     */
    private LocalDate resolvePaidThrough(Long agreementId, LocalDate leaseStart, int payMonthCount) {
        // 优先读取已支付订单的 period_end_date
        LambdaQueryWrapper<PaymentOrder> paidWithPeriod = new LambdaQueryWrapper<>();
        paidWithPeriod.eq(PaymentOrder::getLeaseAgreementId, agreementId)
                .in(PaymentOrder::getBizType, PayBizType.SIGNING_RENT, PayBizType.MONTHLY_RENT)
                .eq(PaymentOrder::getStatus, PayOrderStatus.PAID)
                .isNotNull(PaymentOrder::getPeriodEndDate)
                .orderByDesc(PaymentOrder::getPeriodEndDate)
                .last("limit 1")
                .select(PaymentOrder::getPeriodEndDate);
        PaymentOrder latest = paymentOrderMapper.selectOne(paidWithPeriod);
        if (latest != null && latest.getPeriodEndDate() != null) {
            return latest.getPeriodEndDate();
        }

        // 兼容旧数据：若存在已支付签约首付但无周期字段，则用租约开始日 + payMonthCount 推导
        LambdaQueryWrapper<PaymentOrder> paidSigning = new LambdaQueryWrapper<>();
        paidSigning.eq(PaymentOrder::getLeaseAgreementId, agreementId)
                .eq(PaymentOrder::getBizType, PayBizType.SIGNING_RENT)
                .eq(PaymentOrder::getStatus, PayOrderStatus.PAID)
                .orderByDesc(PaymentOrder::getPayTime)
                .last("limit 1");
        if (paymentOrderMapper.selectOne(paidSigning) == null) {
            return null;
        }

        return leaseStart.plusMonths(payMonthCount);
    }

    private int resolvePayMonthCount(Long paymentTypeId) {
        PaymentType paymentType = paymentTypeMapper.selectById(paymentTypeId);
        if (paymentType == null || paymentType.getPayMonthCount() == null) {
            return 1;
        }
        try {
            return Integer.parseInt(paymentType.getPayMonthCount());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private void sendRentBillNotice(PaymentOrder order,
                                    LocalDate periodStart,
                                    LocalDate periodEnd,
                                    BigDecimal amount) {
        Long userId = parseUserId(order.getUserId());
        if (userId == null) {
            return;
        }

        String content = String.format("租金账单已生成（订单号：%s，金额：%s元，周期：%s 至 %s）。请前往账单页完成支付。",
                order.getOrderNo(),
                amount,
                DATE_FORMAT.format(periodStart),
                DATE_FORMAT.format(periodEnd));
        UserNotice notice = new UserNotice();
        notice.setUserId(userId);
        notice.setType(UserNoticeType.SYSTEM);
        notice.setTitle("租金账单已生成");
        notice.setContent(content);
        notice.setTargetId(order.getId());
        notice.setIsRead(false);
        userNoticeService.saveNotice(notice);
    }

    private String generateOrderNo() {
        String timestamp = java.time.LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.valueOf((int) (Math.random() * 900000 + 100000));
        return "PAY" + timestamp + random;
    }

    private LocalDate toLocalDate(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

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
}
