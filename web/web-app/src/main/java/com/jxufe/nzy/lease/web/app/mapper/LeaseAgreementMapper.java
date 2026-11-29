package com.jxufe.nzy.lease.web.app.mapper;

import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.web.app.vo.agreement.AgreementItemVo;
import com.jxufe.nzy.lease.web.app.vo.agreement.LeaseExpireReminderItemVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Date;

// 针对表【lease_agreement(租约信息表)】的数据库操作Mapper
public interface LeaseAgreementMapper extends BaseMapper<LeaseAgreement> {

    /**
     * 根据手机号获取个人租约基本信息列表
     * @param phone 手机号
     * @return 个人租约基本信息列表
     */
    List<AgreementItemVo> listItemByPhone(String phone);

    /**
     * 根据身份证号获取个人租约基本信息列表
     * @param identificationNumber 身份证号
     * @return 个人租约基本信息列表
     */
    List<AgreementItemVo> listItemByIdentificationNumber(String identificationNumber);

    /**
     * 查询租约到期提醒候选数据（未发送过对应提醒）。
     * @param targetDate 目标到期日期
     * @param statusCodes 租约状态码列表
     * @param daysBefore 提前天数
     * @return 待提醒租约列表
     */
    List<LeaseExpireReminderItemVo> listExpireReminderCandidates(@Param("targetDate") Date targetDate,
                                                                 @Param("statusCodes") List<Integer> statusCodes,
                                                                 @Param("daysBefore") Integer daysBefore);
}




