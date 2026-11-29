package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.entity.PaymentOrder;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayChannel;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import com.jxufe.nzy.lease.web.admin.dto.bill.BillCreateDto;
import com.jxufe.nzy.lease.web.admin.dto.bill.BillUpdateDto;
import com.jxufe.nzy.lease.web.admin.mapper.BillManageMapper;
import com.jxufe.nzy.lease.web.admin.mapper.LeaseAgreementMapper;
import com.jxufe.nzy.lease.web.admin.service.BillManageService;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillItemVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillTenantOptionVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 账单管理服务实现（管理端）。
 */
@Service
public class BillManageServiceImpl extends ServiceImpl<BillManageMapper, PaymentOrder>
        implements BillManageService {

    private static final DateTimeFormatter ORDER_NO_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final BillManageMapper billManageMapper;
    private final LeaseAgreementMapper leaseAgreementMapper;

    public BillManageServiceImpl(BillManageMapper billManageMapper,
                                 LeaseAgreementMapper leaseAgreementMapper) {
        this.billManageMapper = billManageMapper;
        this.leaseAgreementMapper = leaseAgreementMapper;
    }

    @Override
    public IPage<BillItemVo> pageBill(Page<BillItemVo> page, BillQueryVo queryVo) {
        return billManageMapper.pageBill(page, queryVo);
    }

    @Override
    public BillDetailVo getDetailById(Long id) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "账单 id 不能为空");
        }
        return billManageMapper.selectDetailById(id);
    }

    @Override
    public void updatePendingBill(BillUpdateDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "账单 id 不能为空");
        }
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "账单金额必须大于 0");
        }

        PaymentOrder order = this.getById(dto.getId());
        if (order == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "账单不存在");
        }
        if (order.getStatus() != PayOrderStatus.PENDING) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "仅允许修改待支付账单");
        }

        LocalDate start = dto.getPeriodStartDate();
        LocalDate end = dto.getPeriodEndDate();
        if (start != null || end != null) {
            if (start == null || end == null) {
                throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                        "账单周期开始与结束时间必须同时填写");
            }
            if (!start.isBefore(end)) {
                throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                        "账单周期结束时间必须晚于开始时间");
            }
        }

        String remark = dto.getRemark();
        if (remark != null) {
            remark = remark.trim();
        }

        LambdaUpdateWrapper<PaymentOrder> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(PaymentOrder::getId, dto.getId())
                .set(PaymentOrder::getAmount, dto.getAmount())
                .set(remark != null, PaymentOrder::getRemark, remark)
                .set(start != null, PaymentOrder::getPeriodStartDate, start)
                .set(end != null, PaymentOrder::getPeriodEndDate, end);

        this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPendingBill(BillCreateDto dto) {
        if (dto == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "请求参数不能为空");
        }
        if (dto.getApartmentId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "公寓ID不能为空");
        }
        if (dto.getRoomId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "房间ID不能为空");
        }
        if (dto.getLeaseAgreementId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "租约ID不能为空");
        }
        if (dto.getUserId() == null || dto.getUserId().trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "租客ID不能为空");
        }
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "账单金额必须大于 0");
        }

        LocalDate start = dto.getPeriodStartDate();
        LocalDate end = dto.getPeriodEndDate();
        if (start != null || end != null) {
            if (start == null || end == null) {
                throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                        "账单周期开始与结束时间必须同时填写");
            }
            if (!start.isBefore(end)) {
                throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                        "账单周期结束时间必须晚于开始时间");
            }
        }

        PayBizType bizType = PayBizType.parseBizType(dto.getBizType());
        if (bizType != PayBizType.WATER
                && bizType != PayBizType.ELECTRIC
                && bizType != PayBizType.PROPERTY) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                    "业务类型仅支持水费、电费、物业费");
        }

        LeaseAgreement agreement = leaseAgreementMapper.selectById(dto.getLeaseAgreementId());
        if (agreement == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约不存在");
        }
        if (agreement.getUserId() == null || agreement.getUserId().trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约未绑定租客，无法新增账单");
        }
        if (!LeaseStatus.getOccupiedStatuses().contains(agreement.getStatus())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "当前租约状态不允许新增账单");
        }
        if (!Objects.equals(agreement.getApartmentId(), dto.getApartmentId())
                || !Objects.equals(agreement.getRoomId(), dto.getRoomId())
                || !Objects.equals(agreement.getUserId(), dto.getUserId().trim())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约归属校验失败，请重新选择租客");
        }

        String remark = dto.getRemark();
        if (remark != null) {
            remark = remark.trim();
        }

        PaymentOrder order = new PaymentOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(dto.getUserId().trim());
        order.setLeaseAgreementId(dto.getLeaseAgreementId());
        order.setRoomId(dto.getRoomId());
        order.setApartmentId(dto.getApartmentId());
        order.setBizType(bizType);
        order.setAmount(dto.getAmount());
        order.setStatus(PayOrderStatus.PENDING);
        order.setPayChannel(PayChannel.MOCK);
        order.setPeriodStartDate(start);
        order.setPeriodEndDate(end);
        order.setRemark((remark == null || remark.isEmpty()) ? null : remark);
        this.save(order);
    }

    @Override
    public List<BillTenantOptionVo> listTenantOptionsByRoomId(Long roomId) {
        if (roomId == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "房间ID不能为空");
        }

        LambdaQueryWrapper<LeaseAgreement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaseAgreement::getRoomId, roomId)
                .in(LeaseAgreement::getStatus, LeaseStatus.getOccupiedStatuses())
                .isNotNull(LeaseAgreement::getUserId)
                .orderByDesc(LeaseAgreement::getId);
        List<LeaseAgreement> agreements = leaseAgreementMapper.selectList(wrapper);

        return agreements.stream()
                .filter(item -> item.getUserId() != null && !item.getUserId().trim().isEmpty())
                .map(item -> {
                    BillTenantOptionVo vo = new BillTenantOptionVo();
                    vo.setLeaseAgreementId(item.getId());
                    vo.setUserId(item.getUserId());
                    vo.setTenantName(item.getName());
                    vo.setTenantPhone(item.getPhone());
                    if (item.getStatus() != null) {
                        vo.setStatus(item.getStatus().getCode());
                        vo.setStatusName(item.getStatus().getName());
                    }
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(ORDER_NO_TIME_FORMAT);
        String random = String.valueOf((int) (Math.random() * 900000 + 100000));
        return "PAY" + timestamp + random;
    }
}
