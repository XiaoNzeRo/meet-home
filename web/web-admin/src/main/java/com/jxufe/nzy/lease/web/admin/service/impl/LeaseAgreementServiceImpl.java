package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.*;
import com.jxufe.nzy.lease.model.enums.LeaseRenewalStatus;
import com.jxufe.nzy.lease.model.enums.LeaseSourceType;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import com.jxufe.nzy.lease.web.admin.mapper.*;
import com.jxufe.nzy.lease.web.admin.service.AdminNoticeService;
import com.jxufe.nzy.lease.web.admin.service.LeaseAgreementService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.admin.vo.agreement.AgreementQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.agreement.AgreementVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

// 针对表【lease_agreement(租约信息表)】的数据库操作Service实现
@Service
public class LeaseAgreementServiceImpl extends ServiceImpl<LeaseAgreementMapper, LeaseAgreement>
        implements LeaseAgreementService {

    private LeaseAgreementMapper leaseAgreementMapper;

    private ApartmentInfoMapper apartmentInfoMapper;

    private RoomInfoMapper roomInfoMapper;

    private PaymentTypeMapper paymentTypeMapper;

    private LeaseTermMapper leaseTermMapper;

    private PaymentOrderMapper paymentOrderMapper;

    private LeaseRenewalRequestMapper leaseRenewalRequestMapper;

    private UserInfoMapper userInfoMapper;

    private AdminNoticeService adminNoticeService;

    @Autowired
    public LeaseAgreementServiceImpl(LeaseAgreementMapper leaseAgreementMapper,
                                     ApartmentInfoMapper apartmentInfoMapper,
                                     RoomInfoMapper roomInfoMapper,
                                     PaymentTypeMapper paymentTypeMapper,
                                     LeaseTermMapper leaseTermMapper,
                                     PaymentOrderMapper paymentOrderMapper,
                                     LeaseRenewalRequestMapper leaseRenewalRequestMapper,
                                     UserInfoMapper userInfoMapper,
                                     AdminNoticeService adminNoticeService) {
        this.leaseAgreementMapper = leaseAgreementMapper;
        this.apartmentInfoMapper = apartmentInfoMapper;
        this.roomInfoMapper = roomInfoMapper;
        this.paymentTypeMapper = paymentTypeMapper;
        this.leaseTermMapper = leaseTermMapper;
        this.paymentOrderMapper = paymentOrderMapper;
        this.leaseRenewalRequestMapper = leaseRenewalRequestMapper;
        this.userInfoMapper = userInfoMapper;
        this.adminNoticeService = adminNoticeService;
    }

    /**
     * 保存或更新租约前，校验支付方式/租期必须属于该房间配置
     */
    @Override
    public boolean saveOrUpdate(LeaseAgreement entity) {
        boolean isSave = entity != null && entity.getId() == null;
        validateRoomOptions(entity);
        boolean saved = super.saveOrUpdate(entity);

        if (saved && isSave) {
            sendLeaseCreatedNotice(entity);
        }

        return saved;
    }

    /**
     * 校验：租约中选择的 paymentTypeId / leaseTermId 必须在 roomId 对应的可选项中
     */
    private void validateRoomOptions(LeaseAgreement agreement) {
        if (agreement == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "租约参数不能为空");
        }
        if (agreement.getRoomId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "请选择房间");
        }
        if (agreement.getPaymentTypeId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "请选择支付方式");
        }
        if (agreement.getLeaseTermId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "请选择租期");
        }

        Long roomId = agreement.getRoomId();

        // 校验支付方式
        boolean paymentOk = paymentTypeMapper.getListByRoomId(roomId).stream()
                .anyMatch(p -> p != null && agreement.getPaymentTypeId().equals(p.getId()));
        if (!paymentOk) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "该房间不支持所选支付方式");
        }

        // 校验租期
        boolean termOk = leaseTermMapper.getListByRoomId(roomId).stream()
                .anyMatch(t -> t != null && agreement.getLeaseTermId().equals(t.getId()));
        if (!termOk) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "该房间不支持所选租期");
        }

        // 校验：租期应由支付方式决定（租期月数必须 >= 支付方式月数，且为其整数倍）
        PaymentType paymentType = paymentTypeMapper.selectById(agreement.getPaymentTypeId());
        LeaseTerm leaseTerm = leaseTermMapper.selectById(agreement.getLeaseTermId());
        int payMonthCount = 0;
        if (paymentType != null && paymentType.getPayMonthCount() != null) {
            try {
                payMonthCount = Integer.parseInt(paymentType.getPayMonthCount());
            } catch (NumberFormatException e) {
                throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "支付方式月数配置有误");
            }
        }
        Integer leaseMonthCount = leaseTerm != null ? leaseTerm.getMonthCount() : null;
        if (payMonthCount > 0 && leaseMonthCount != null) {
            if (leaseMonthCount < payMonthCount || leaseMonthCount % payMonthCount != 0) {
                throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "租期必须为支付方式月数的整数倍，且不得小于支付方式月数");
            }
        }

        // 校验：结束时间必须由开始时间 + 租期计算得出
        if (agreement.getLeaseStartDate() == null || agreement.getLeaseEndDate() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "请选择租约开始时间与结束时间");
        }
        if (leaseMonthCount == null || leaseMonthCount <= 0) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "租期配置有误");
        }
        LocalDate start = agreement.getLeaseStartDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate expectedEnd = start.plusMonths(leaseMonthCount);
        LocalDate actualEnd = agreement.getLeaseEndDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        if (!expectedEnd.equals(actualEnd)) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "结束时间必须由开始时间与租期自动计算");
        }
    }

    @Override
    public AgreementVo getAgreementVoById(Long id) {
        // 租约信息
        LeaseAgreement leaseAgreement = leaseAgreementMapper.selectById(id);

        // 签约公寓信息
        ApartmentInfo apartmentInfo = apartmentInfoMapper.selectById(leaseAgreement.getApartmentId());

        // 签约房间信息
        RoomInfo roomInfo = roomInfoMapper.selectById(leaseAgreement.getRoomId());

        // 支付方式
        PaymentType paymentType = paymentTypeMapper.selectById(leaseAgreement.getPaymentTypeId());

        // 租期
        LeaseTerm leaseTerm = leaseTermMapper.selectById(leaseAgreement.getLeaseTermId());

        // 赋值
        AgreementVo agreementVo = new AgreementVo();
        BeanUtils.copyProperties(leaseAgreement, agreementVo);
        agreementVo.setApartmentInfo(apartmentInfo);
        agreementVo.setRoomInfo(roomInfo);
        agreementVo.setPaymentType(paymentType);
        agreementVo.setLeaseTerm(leaseTerm);

        return agreementVo;
    }

    @Override
    public IPage<AgreementVo> pageAgreementVo(Page<AgreementVo> page, AgreementQueryVo queryVo) {
        return leaseAgreementMapper.pageAgreementVo(page, queryVo);
    }

    @Override
    public int checkLeaseLegal() {
        return leaseAgreementMapper.checkLeaseLegal();
    }

    /**
     * 管理端确认续约：将续约租约置为待付款并创建续约账单（幂等）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmRenewal(Long id) {
        LeaseAgreement agreement = leaseAgreementMapper.selectById(id);
        if (agreement == null) {
            throw new IllegalArgumentException("续约租约不存在");
        }
        if (agreement.getStatus() != LeaseStatus.RENEWING) {
            throw new IllegalStateException("当前租约状态非续约待确认，无法确认续约");
        }
        if (hasPendingRentOrder(agreement.getId())) {
            throw new IllegalStateException("该租约存在未支付租金账单，请先完成支付后再确认续约");
        }

        // 获取待确认续约申请
        LeaseRenewalRequest renewalRequest = getLatestPendingRenewal(id);
        if (renewalRequest == null) {
            throw new IllegalStateException("未找到待确认的续约申请");
        }

        // 更新续约申请状态为已应用
        LambdaUpdateWrapper<LeaseRenewalRequest> requestWrapper = new LambdaUpdateWrapper<>();
        requestWrapper.eq(LeaseRenewalRequest::getId, renewalRequest.getId())
                .eq(LeaseRenewalRequest::getStatus, LeaseRenewalStatus.PENDING)
                .set(LeaseRenewalRequest::getStatus, LeaseRenewalStatus.APPLIED);
        int requestUpdated = leaseRenewalRequestMapper.update(null, requestWrapper);
        if (requestUpdated == 0) {
            throw new IllegalStateException("续约申请已变更，请刷新后重试");
        }

        // 直接应用续约并恢复为已签约（续约仅允许变更租期，支付方式沿用原租约）
        LambdaUpdateWrapper<LeaseAgreement> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(LeaseAgreement::getId, agreement.getId())
                .eq(LeaseAgreement::getStatus, LeaseStatus.RENEWING)
                .set(LeaseAgreement::getStatus, LeaseStatus.SIGNED)
                .set(LeaseAgreement::getLeaseEndDate, renewalRequest.getRequestedLeaseEndDate())
                .set(LeaseAgreement::getLeaseTermId, renewalRequest.getRequestedLeaseTermId())
                .set(LeaseAgreement::getRent, renewalRequest.getRequestedRent())
                .set(LeaseAgreement::getSourceType, LeaseSourceType.RENEW);
        int updated = leaseAgreementMapper.update(null, updateWrapper);
        if (updated == 0) {
            throw new IllegalStateException("租约状态已变更，请刷新后重试");
        }

        // 发送系统通知，提醒用户续约已生效
        String content = "您的续约申请已确认并生效，后续租金账单将按支付周期自动生成。";
        Long noticeUserId = parseUserId(agreement.getUserId());
        if (noticeUserId != null) {
            adminNoticeService.sendSystemNotice(
                    noticeUserId,
                    "续约已确认",
                    content,
                    agreement.getId()
            );
        }
    }

    private boolean hasPendingRentOrder(Long agreementId) {
        LambdaQueryWrapper<PaymentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentOrder::getLeaseAgreementId, agreementId)
                .in(PaymentOrder::getBizType, PayBizType.SIGNING_RENT, PayBizType.MONTHLY_RENT)
                .eq(PaymentOrder::getStatus, PayOrderStatus.PENDING)
                .last("limit 1");
        return paymentOrderMapper.selectOne(wrapper) != null;
    }

    @Override
    public void updateStatusWithNotice(Long id, LeaseStatus status) {
        if (id == null || status == null) {
            return;
        }

        // 仅在退租完成时发送通知
        LambdaUpdateWrapper<LeaseAgreement> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(LeaseAgreement::getId, id)
                .set(LeaseAgreement::getStatus, status);
        if (status == LeaseStatus.WITHDRAWN) {
            wrapper.ne(LeaseAgreement::getStatus, LeaseStatus.WITHDRAWN);
        }

        boolean updated = this.update(wrapper);
        if (!updated || status != LeaseStatus.WITHDRAWN) {
            return;
        }

        LeaseAgreement agreement = leaseAgreementMapper.selectById(id);
        if (agreement == null) {
            return;
        }

        Long noticeUserId = getUserIdByIdentificationNumber(agreement.getIdentificationNumber());
        if (noticeUserId == null) {
            return;
        }

        String content = "您的退租申请已处理完成，请尽快与管理员联系办理交接手续。";
        adminNoticeService.sendSystemNotice(
                noticeUserId,
                "退租已确认",
                content,
                agreement.getId()
        );
    }

    @Override
    public boolean checkCanSave(LeaseAgreement leaseAgreement) {
        // 若该租约对应的房间已经有人入住，则不允许新建租约
        LambdaQueryWrapper<LeaseAgreement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaseAgreement::getRoomId, leaseAgreement.getRoomId())
                .select(LeaseAgreement::getStatus);

        boolean checkedIn = leaseAgreementMapper.selectList(wrapper)
                .stream()
                .anyMatch(la -> LeaseStatus.isCheckIn(la.getStatus()));
        if (checkedIn) {
            throw new LeaseException(ResultCodeEnum.ADMIN_AGREEMENT_ROOM_CONFLICT);
        }

        return true;
    }

    private LeaseRenewalRequest getLatestPendingRenewal(Long agreementId) {
        LambdaQueryWrapper<LeaseRenewalRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaseRenewalRequest::getLeaseAgreementId, agreementId)
                .eq(LeaseRenewalRequest::getStatus, LeaseRenewalStatus.PENDING)
                .orderByDesc(LeaseRenewalRequest::getUpdateTime)
                .last("limit 1");
        return leaseRenewalRequestMapper.selectOne(wrapper);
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
     * 新建租约后发送系统通知，提醒用户确认并缴费。
     * @param agreement 租约信息
     */
    private void sendLeaseCreatedNotice(LeaseAgreement agreement) {
        if (agreement == null) {
            return;
        }
        Long noticeUserId = getUserIdByIdentificationNumber(agreement.getIdentificationNumber());
        if (noticeUserId == null) {
            return;
        }
        String content = "管理员已为您创建租约，请及时登录App确认租约并完成缴费。";
        adminNoticeService.sendSystemNotice(
                noticeUserId,
                "租约已创建，请确认并缴费",
                content,
                agreement.getId()
        );
    }

    /**
     * 根据身份证号查询用户ID。
     * @param identificationNumber 身份证号
     * @return 用户ID（查不到返回 null）
     */
    private Long getUserIdByIdentificationNumber(String identificationNumber) {
        if (identificationNumber == null || identificationNumber.trim().isEmpty()) {
            return null;
        }
        UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getIdentificationNumber, identificationNumber)
                .select(UserInfo::getId));
        return userInfo == null ? null : userInfo.getId();
    }
}




