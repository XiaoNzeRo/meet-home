//package com.jxufe.nzy.lease.web.app.runner;
//
//import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
//import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
//import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
//import com.jxufe.nzy.lease.model.entity.LeaseRenewalRequest;
//import com.jxufe.nzy.lease.model.entity.PaymentOrder;
//import com.jxufe.nzy.lease.model.enums.LeaseRenewalStatus;
//import com.jxufe.nzy.lease.model.enums.LeaseSourceType;
//import com.jxufe.nzy.lease.model.enums.LeaseStatus;
//import com.jxufe.nzy.lease.model.enums.PayBizType;
//import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
//import com.jxufe.nzy.lease.web.app.mapper.LeaseAgreementMapper;
//import com.jxufe.nzy.lease.web.app.mapper.LeaseRenewalRequestMapper;
//import com.jxufe.nzy.lease.web.app.mapper.PaymentOrderMapper;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.boot.ApplicationRunner;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.PlatformTransactionManager;
//import org.springframework.transaction.support.TransactionTemplate;
//
//import java.util.List;
//
///**
// * 迁移历史“续约待付款”数据：直接应用续约并关闭旧的续约首期账单。
// * 该任务幂等，重复执行不会产生副作用。
// */
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class RenewalPaymentMigrationRunner implements ApplicationRunner {
//
//    private final LeaseAgreementMapper leaseAgreementMapper;
//    private final LeaseRenewalRequestMapper leaseRenewalRequestMapper;
//    private final PaymentOrderMapper paymentOrderMapper;
//    private final PlatformTransactionManager transactionManager;
//
//    @Override
//    public void run(ApplicationArguments args) {
//        migrateConfirmedRenewals();
//    }
//
//    public void migrateConfirmedRenewals() {
//        List<LeaseRenewalRequest> confirmedList = leaseRenewalRequestMapper.selectList(
//                new LambdaQueryWrapper<LeaseRenewalRequest>()
//                        .eq(LeaseRenewalRequest::getStatus, LeaseRenewalStatus.CONFIRMED)
//        );
//        if (confirmedList.isEmpty()) {
//            return;
//        }
//
//        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
//        for (LeaseRenewalRequest request : confirmedList) {
//            transactionTemplate.execute(status -> {
//                LeaseAgreement agreement = leaseAgreementMapper.selectById(request.getLeaseAgreementId());
//                if (agreement == null || agreement.getStatus() != LeaseStatus.WAITING_PAYMENT) {
//                    return null;
//                }
//
//                // 应用续约：更新租约
//                LambdaUpdateWrapper<LeaseAgreement> agreementWrapper = new LambdaUpdateWrapper<>();
//                agreementWrapper.eq(LeaseAgreement::getId, agreement.getId())
//                        .eq(LeaseAgreement::getStatus, LeaseStatus.WAITING_PAYMENT)
//                        .set(LeaseAgreement::getStatus, LeaseStatus.SIGNED)
//                        .set(LeaseAgreement::getLeaseStartDate, request.getRequestedLeaseStartDate())
//                        .set(LeaseAgreement::getLeaseEndDate, request.getRequestedLeaseEndDate())
//                        .set(LeaseAgreement::getLeaseTermId, request.getRequestedLeaseTermId())
//                        .set(LeaseAgreement::getPaymentTypeId, request.getRequestedPaymentTypeId())
//                        .set(LeaseAgreement::getRent, request.getRequestedRent())
//                        .set(LeaseAgreement::getSourceType, LeaseSourceType.RENEW);
//                int updated = leaseAgreementMapper.update(null, agreementWrapper);
//                if (updated == 0) {
//                    return null;
//                }
//
//                // 续约申请置为已应用
//                LambdaUpdateWrapper<LeaseRenewalRequest> requestWrapper = new LambdaUpdateWrapper<>();
//                requestWrapper.eq(LeaseRenewalRequest::getId, request.getId())
//                        .eq(LeaseRenewalRequest::getStatus, LeaseRenewalStatus.CONFIRMED)
//                        .set(LeaseRenewalRequest::getStatus, LeaseRenewalStatus.APPLIED);
//                leaseRenewalRequestMapper.update(null, requestWrapper);
//
//                // 关闭旧的续约首期租金订单（PENDING）
//                LambdaUpdateWrapper<PaymentOrder> orderWrapper = new LambdaUpdateWrapper<>();
//                orderWrapper.eq(PaymentOrder::getLeaseAgreementId, agreement.getId())
//                        .eq(PaymentOrder::getBizType, PayBizType.MONTHLY_RENT)
//                        .eq(PaymentOrder::getStatus, PayOrderStatus.PENDING)
//                        .set(PaymentOrder::getStatus, PayOrderStatus.CLOSED);
//                paymentOrderMapper.update(null, orderWrapper);
//                return null;
//            });
//        }
//
//        log.info("续约待付款迁移完成，处理条数：{}", confirmedList.size());
//    }
//}
