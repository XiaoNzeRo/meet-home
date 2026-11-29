package com.jxufe.nzy.lease.web.app.service;

import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.web.app.vo.agreement.AgreementDetailVo;
import com.jxufe.nzy.lease.web.app.vo.agreement.AgreementItemVo;

import java.util.List;

// 针对表【lease_agreement(租约信息表)】的数据库操作Service
public interface LeaseAgreementService extends IService<LeaseAgreement> {

    /**
     * 根据手机号获取个人租约基本信息列表
     * @param phone 手机号
     * @return 个人租约基本信息列表
     */
    List<AgreementItemVo> listItemByPhone(String phone);

    /**
     * 根据 id 获取租约详细信息
     * @param id 租约 id
     * @return 租约详细信息
     */
    AgreementDetailVo getDetailById(Long id);

    /**
     * 根据身份证号获取个人租约基本信息列表
     * @param identificationNumber 身份证号
     * @return 个人租约基本信息列表
     */
    List<AgreementItemVo> listItemByIdentificationNumber(String identificationNumber);

    /**
     * 保存或更新租约，带续约校验
     * 若为续约请求：
     * 1. 校验只能基于最新一期已签约租约续约
     * 2. 同周期幂等，若已存在则返回已有记录
     *
     * @param leaseAgreement 租约信息
     * @return 保存/更新后的租约（续约幂等时返回已有记录）
     */
    LeaseAgreement saveOrUpdateWithRenewalCheck(LeaseAgreement leaseAgreement);
}
