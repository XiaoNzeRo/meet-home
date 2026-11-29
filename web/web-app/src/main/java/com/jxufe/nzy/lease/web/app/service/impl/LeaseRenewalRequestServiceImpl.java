package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.entity.LeaseRenewalRequest;
import com.jxufe.nzy.lease.model.entity.PaymentOrder;
import com.jxufe.nzy.lease.model.enums.LeaseRenewalStatus;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import com.jxufe.nzy.lease.web.app.mapper.LeaseAgreementMapper;
import com.jxufe.nzy.lease.web.app.mapper.LeaseRenewalRequestMapper;
import com.jxufe.nzy.lease.web.app.mapper.PaymentOrderMapper;
import com.jxufe.nzy.lease.web.app.service.LeaseRenewalRequestService;
import com.jxufe.nzy.lease.web.app.vo.agreement.LeaseRenewalApplyDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;

@Service
public class LeaseRenewalRequestServiceImpl extends ServiceImpl<LeaseRenewalRequestMapper, LeaseRenewalRequest>
        implements LeaseRenewalRequestService {

    private final LeaseRenewalRequestMapper leaseRenewalRequestMapper;
    private final LeaseAgreementMapper leaseAgreementMapper;
    private final PaymentOrderMapper paymentOrderMapper;

    @Autowired
    public LeaseRenewalRequestServiceImpl(LeaseRenewalRequestMapper leaseRenewalRequestMapper,
                                          LeaseAgreementMapper leaseAgreementMapper,
                                          PaymentOrderMapper paymentOrderMapper) {
        this.leaseRenewalRequestMapper = leaseRenewalRequestMapper;
        this.leaseAgreementMapper = leaseAgreementMapper;
        this.paymentOrderMapper = paymentOrderMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaseRenewalRequest applyRenewal(LeaseRenewalApplyDto applyDto, String userId) {
        if (applyDto == null || applyDto.getAgreementId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "租约信息不能为空");
        }

        LeaseAgreement agreement = leaseAgreementMapper.selectById(applyDto.getAgreementId());
        if (agreement == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约不存在");
        }

        if (!userId.equals(agreement.getUserId())) {
            throw new LeaseException(ResultCodeEnum.ILLEGAL_REQUEST.getCode(), "无权操作该租约");
        }

        if (agreement.getStatus() != LeaseStatus.SIGNED && agreement.getStatus() != LeaseStatus.RENEWING) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "当前租约状态不支持续约");
        }

        if (hasPendingRentOrder(agreement.getId())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(),
                    "当前租约存在待支付租金账单，请先完成支付后再续约");
        }

        if (agreement.getLeaseStartDate() == null
                || agreement.getLeaseEndDate() == null
                || applyDto.getLeaseStartDate() == null
                || applyDto.getLeaseEndDate() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "续约起止日期不能为空");
        }

        // 续约（延长）规则：开始日期保持不变；结束日期必须延长
        if (!isSameDay(agreement.getLeaseStartDate(), applyDto.getLeaseStartDate())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "续约开始日期必须等于当前租约开始日期");
        }
        if (!applyDto.getLeaseEndDate().after(agreement.getLeaseEndDate())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "续约结束日期必须晚于当前租约结束日期");
        }

        if (agreement.getLeaseEndDate().before(truncateTime(new Date()))) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约已到期，无法续约");
        }

        // 续约仅允许调整租期，禁止变更支付方式（服务端强校验）
        Long currentPaymentTypeId = agreement.getPaymentTypeId();
        if (currentPaymentTypeId == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "当前租约支付方式缺失，无法续约");
        }
        if (applyDto.getPaymentTypeId() != null
                && !currentPaymentTypeId.equals(applyDto.getPaymentTypeId())) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "续约不支持修改支付方式");
        }

        LeaseRenewalRequest request = getLatestPendingRequest(agreement.getId());
        if (request == null) {
            request = new LeaseRenewalRequest();
            request.setLeaseAgreementId(agreement.getId());
            request.setStatus(LeaseRenewalStatus.PENDING);
        }
        request.setRequestedLeaseTermId(applyDto.getLeaseTermId());
        request.setRequestedPaymentTypeId(currentPaymentTypeId);
        request.setRequestedRent(applyDto.getRent() != null ? applyDto.getRent() : agreement.getRent());
        request.setRequestedLeaseStartDate(applyDto.getLeaseStartDate());
        request.setRequestedLeaseEndDate(applyDto.getLeaseEndDate());

        if (request.getId() == null) {
            leaseRenewalRequestMapper.insert(request);
        } else {
            leaseRenewalRequestMapper.updateById(request);
        }

        if (agreement.getStatus() == LeaseStatus.SIGNED) {
            LambdaUpdateWrapper<LeaseAgreement> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(LeaseAgreement::getId, agreement.getId())
                    .eq(LeaseAgreement::getStatus, LeaseStatus.SIGNED)
                    .set(LeaseAgreement::getStatus, LeaseStatus.RENEWING);
            int updated = leaseAgreementMapper.update(null, updateWrapper);
            if (updated == 0) {
                throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约状态已变更，请刷新后重试");
            }
        }

        return request;
    }

    @Override
    public LeaseRenewalRequest getPendingByAgreementId(Long agreementId, String userId) {
        LeaseAgreement agreement = leaseAgreementMapper.selectById(agreementId);
        if (agreement == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约不存在");
        }

        if (!userId.equals(agreement.getUserId())) {
            throw new LeaseException(ResultCodeEnum.ILLEGAL_REQUEST.getCode(), "无权查看该租约");
        }

        return getLatestPendingRequest(agreementId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelRenewal(Long agreementId, String userId) {
        LeaseAgreement agreement = leaseAgreementMapper.selectById(agreementId);
        if (agreement == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约不存在");
        }
        if (!userId.equals(agreement.getUserId())) {
            throw new LeaseException(ResultCodeEnum.ILLEGAL_REQUEST.getCode(), "无权操作该租约");
        }
        if (agreement.getStatus() != LeaseStatus.RENEWING) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "当前租约状态不支持取消续约");
        }
        LeaseRenewalRequest pending = getLatestPendingRequest(agreementId);
        if (pending == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "未找到待确认的续约申请");
        }

        LambdaUpdateWrapper<LeaseRenewalRequest> requestWrapper = new LambdaUpdateWrapper<>();
        requestWrapper.eq(LeaseRenewalRequest::getId, pending.getId())
                .eq(LeaseRenewalRequest::getStatus, LeaseRenewalStatus.PENDING)
                .set(LeaseRenewalRequest::getStatus, LeaseRenewalStatus.CANCELED);
        int requestUpdated = leaseRenewalRequestMapper.update(null, requestWrapper);
        if (requestUpdated == 0) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "续约申请已变更，请刷新后重试");
        }

        LambdaUpdateWrapper<LeaseAgreement> agreementWrapper = new LambdaUpdateWrapper<>();
        agreementWrapper.eq(LeaseAgreement::getId, agreementId)
                .eq(LeaseAgreement::getStatus, LeaseStatus.RENEWING)
                .set(LeaseAgreement::getStatus, LeaseStatus.SIGNED);
        leaseAgreementMapper.update(null, agreementWrapper);
    }

    private LeaseRenewalRequest getLatestPendingRequest(Long agreementId) {
        LambdaQueryWrapper<LeaseRenewalRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaseRenewalRequest::getLeaseAgreementId, agreementId)
                .eq(LeaseRenewalRequest::getStatus, LeaseRenewalStatus.PENDING)
                .orderByDesc(LeaseRenewalRequest::getUpdateTime)
                .last("limit 1");

        return leaseRenewalRequestMapper.selectOne(wrapper);
    }

    private boolean hasPendingRentOrder(Long agreementId) {
        LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentOrder::getLeaseAgreementId, agreementId)
                .in(PaymentOrder::getBizType, PayBizType.SIGNING_RENT, PayBizType.MONTHLY_RENT)
                .eq(PaymentOrder::getStatus, PayOrderStatus.PENDING)
                .last("limit 1");
        return paymentOrderMapper.selectOne(wrapper) != null;
    }

    private boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return false;
        }
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private Date truncateTime(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }
}
