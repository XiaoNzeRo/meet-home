package com.jxufe.nzy.lease.web.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.LeaseRenewalRequest;
import com.jxufe.nzy.lease.web.app.vo.agreement.LeaseRenewalApplyDto;

public interface LeaseRenewalRequestService extends IService<LeaseRenewalRequest> {

    /**
     * 申请或修改续约申请
     * @param applyDto 相关数据
     * @param userId 用户 id
     * @return 续约申请
     */
    LeaseRenewalRequest applyRenewal(LeaseRenewalApplyDto applyDto, String userId);

    /**
     * 根据公寓 id 获取（最新）待确认的续约申请
     * @param agreementId 公寓 id
     * @param userId 用户 id
     * @return （最新）待确认的续约申请
     */
    LeaseRenewalRequest getPendingByAgreementId(Long agreementId, String userId);

    /**
     * 取消续约申请
     * @param agreementId 租约 id
     * @param userId 用户 id
     */
    void cancelRenewal(Long agreementId, String userId);
}
