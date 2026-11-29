package com.jxufe.nzy.lease.web.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.web.admin.vo.agreement.AgreementQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.agreement.AgreementVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

// 针对表【lease_agreement(租约信息表)】的数据库操作Service
public interface LeaseAgreementService extends IService<LeaseAgreement> {

    /**
     * 根据 id 查询租约信息
     * @param id 租约 id
     * @return 查询结果
     */
    AgreementVo getAgreementVoById(Long id);

    /**
     * 根据条件分页查询租约列表
     * @param page 分页条件
     * @param queryVo 查询条件
     * @return 查询结果
     */
    IPage<AgreementVo> pageAgreementVo(Page<AgreementVo> page, AgreementQueryVo queryVo);

    /**
     * 检查并更新租约状态，将非法租约状态设置为ILLEGAL
     * @return 受影响的行数
     */
    int checkLeaseLegal();

    /**
     * 管理端确认续约：将续约租约置为待付款并生成续约账单（幂等）
     * @param id 续约租约 ID
     */
    void confirmRenewal(Long id);

    /**
     * 更新租约状态并在退租完成时发送通知。
     * @param id 租约ID
     * @param status 租约状态
     */
    void updateStatusWithNotice(Long id, LeaseStatus status);

    /**
     * 判断租约是否可以保存
     * @param leaseAgreement 租约信息
     * @return 是否可以保存
     */
    boolean checkCanSave(LeaseAgreement leaseAgreement);
}
