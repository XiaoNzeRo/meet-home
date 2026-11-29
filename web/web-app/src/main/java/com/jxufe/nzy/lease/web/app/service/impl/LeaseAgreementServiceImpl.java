package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.entity.LeaseTerm;
import com.jxufe.nzy.lease.model.enums.ItemType;
import com.jxufe.nzy.lease.model.enums.LeaseSourceType;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.web.app.mapper.*;
import com.jxufe.nzy.lease.web.app.service.LeaseAgreementService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.app.service.PaymentTypeService;
import com.jxufe.nzy.lease.web.app.vo.agreement.AgreementDetailVo;
import com.jxufe.nzy.lease.web.app.vo.agreement.AgreementItemVo;
import com.jxufe.nzy.lease.web.app.vo.graph.GraphVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Date;
import java.util.List;


@Service
public class LeaseAgreementServiceImpl extends ServiceImpl<LeaseAgreementMapper, LeaseAgreement>
        implements LeaseAgreementService {

    private LeaseAgreementMapper leaseAgreementMapper;

    private ApartmentInfoMapper apartmentInfoMapper;

    private GraphInfoMapper graphInfoMapper;

    private RoomInfoMapper roomInfoMapper;

    private PaymentTypeService paymentTypeService;

    private LeaseTermMapper leaseTermMapper;

    private PaymentTypeMapper paymentTypeMapper;

    @Autowired
    public LeaseAgreementServiceImpl(LeaseAgreementMapper leaseAgreementMapper,
                                     ApartmentInfoMapper apartmentInfoMapper,
                                     GraphInfoMapper graphInfoMapper,
                                     RoomInfoMapper roomInfoMapper,
                                     PaymentTypeService paymentTypeService,
                                     LeaseTermMapper leaseTermMapper,
                                     PaymentTypeMapper paymentTypeMapper) {
        this.leaseAgreementMapper = leaseAgreementMapper;
        this.apartmentInfoMapper = apartmentInfoMapper;
        this.graphInfoMapper = graphInfoMapper;
        this.roomInfoMapper = roomInfoMapper;
        this.paymentTypeService = paymentTypeService;
        this.leaseTermMapper = leaseTermMapper;
        this.paymentTypeMapper = paymentTypeMapper;
    }

    @Override
    public List<AgreementItemVo> listItemByPhone(String phone) {
        return leaseAgreementMapper.listItemByPhone(phone);
    }

    @Override
    public AgreementDetailVo getDetailById(Long id) {
        // 获取租约信息
        LeaseAgreement leaseAgreement = leaseAgreementMapper.selectById(id);

        // 获取公寓名称
        String apartmentName = apartmentInfoMapper.getApartmentNameById(leaseAgreement.getApartmentId());

        // 获取公寓图片列表
        List<GraphVo> apartmentGraphVos = graphInfoMapper
                .selectListByItemTypeAndId(ItemType.APARTMENT, leaseAgreement.getApartmentId());

        // 获取房间号
        String roomNumber = roomInfoMapper.selectRoomNumberById(leaseAgreement.getRoomId());

        // 获取房间图片列表
        List<GraphVo> roomGraphVos = graphInfoMapper
                .selectListByItemTypeAndId(ItemType.ROOM, leaseAgreement.getRoomId());

        // 获取支付方式
        String paymentTypeName = paymentTypeMapper
                .selectPaymentTypeNameById(leaseAgreement.getPaymentTypeId());

        // 获取租期
        LeaseTerm leaseTerm = leaseTermMapper.selectById(leaseAgreement.getLeaseTermId());

        AgreementDetailVo agreementDetailVo = new AgreementDetailVo();
        BeanUtils.copyProperties(leaseAgreement, agreementDetailVo);
        agreementDetailVo.setApartmentName(apartmentName);
        agreementDetailVo.setApartmentGraphVoList(apartmentGraphVos);
        agreementDetailVo.setRoomNumber(roomNumber);
        agreementDetailVo.setRoomGraphVoList(roomGraphVos);
        agreementDetailVo.setPaymentTypeName(paymentTypeName);
        agreementDetailVo.setLeaseTermUnit(leaseTerm.getUnit());
        agreementDetailVo.setLeaseTermMonthCount(leaseTerm.getMonthCount());

        return agreementDetailVo;
    }

    @Override
    public List<AgreementItemVo> listItemByIdentificationNumber(String identificationNumber) {
        return leaseAgreementMapper.listItemByIdentificationNumber(identificationNumber);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaseAgreement saveOrUpdateWithRenewalCheck(LeaseAgreement leaseAgreement) {
        // 判断是否为新建续约请求
        boolean isNewRenewal = leaseAgreement.getId() == null 
                && leaseAgreement.getSourceType() == LeaseSourceType.RENEW;
        
        if (isNewRenewal) {
            // 1. 同周期幂等检查：查询是否已存在相同条件的续约记录
            LambdaQueryWrapper<LeaseAgreement> existingWrapper = new LambdaQueryWrapper<>();
            existingWrapper.eq(LeaseAgreement::getRoomId, leaseAgreement.getRoomId())
                    .eq(LeaseAgreement::getIdentificationNumber, leaseAgreement.getIdentificationNumber())
                    .eq(LeaseAgreement::getLeaseStartDate, leaseAgreement.getLeaseStartDate())
                    .eq(LeaseAgreement::getSourceType, LeaseSourceType.RENEW)
                    .in(LeaseAgreement::getStatus, Arrays.asList(
                            LeaseStatus.RENEWING,
                            LeaseStatus.WAITING_PAYMENT,
                            LeaseStatus.SIGNED
                    ))
                    .last("limit 1");
            
            LeaseAgreement existing = leaseAgreementMapper.selectOne(existingWrapper);
            if (existing != null) {
                // 幂等：直接返回已有记录
                return existing;
            }

            // 2. 校验只能续"最新一期"：查询该用户该房间下已签约租约的最大 lease_end_date
            LambdaQueryWrapper<LeaseAgreement> latestWrapper = new LambdaQueryWrapper<>();
            latestWrapper.eq(LeaseAgreement::getRoomId, leaseAgreement.getRoomId())
                    .eq(LeaseAgreement::getIdentificationNumber, leaseAgreement.getIdentificationNumber())
                    .eq(LeaseAgreement::getStatus, LeaseStatus.SIGNED)
                    .orderByDesc(LeaseAgreement::getLeaseEndDate)
                    .last("limit 1");
            
            LeaseAgreement latestSigned = leaseAgreementMapper.selectOne(latestWrapper);
            if (latestSigned == null) {
                throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "未找到可续约的已签约租约");
            }

            // 续约的起始日期必须等于最新租约的结束日期（即只能基于最新租约续约）
            Date requestStartDate = leaseAgreement.getLeaseStartDate();
            Date latestEndDate = latestSigned.getLeaseEndDate();
            
            if (requestStartDate == null || latestEndDate == null
                    || !isSameDay(requestStartDate, latestEndDate)) {
                throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), 
                        "请在最新租约上续约，当前最新租约结束日期为：" + latestEndDate);
            }
        }
        
        // 正常保存或更新
        this.saveOrUpdate(leaseAgreement);
        return leaseAgreement;
    }

    /**
     * 判断两个日期是否是同一天
     */
    private boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return false;
        }
        java.util.Calendar cal1 = java.util.Calendar.getInstance();
        cal1.setTime(date1);
        java.util.Calendar cal2 = java.util.Calendar.getInstance();
        cal2.setTime(date2);
        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR)
                && cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR);
    }
}




