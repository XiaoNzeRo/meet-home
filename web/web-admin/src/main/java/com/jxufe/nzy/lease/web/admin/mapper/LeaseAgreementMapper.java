package com.jxufe.nzy.lease.web.admin.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.web.admin.vo.agreement.AgreementQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.agreement.AgreementVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

// 针对表【lease_agreement(租约信息表)】的数据库操作Mapper
public interface LeaseAgreementMapper extends BaseMapper<LeaseAgreement> {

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
}




