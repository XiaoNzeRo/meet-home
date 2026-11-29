package com.jxufe.nzy.lease.web.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.PaymentOrder;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillItemVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillQueryVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 账单管理 Mapper（管理端）。
 */
@Mapper
public interface BillManageMapper extends BaseMapper<PaymentOrder> {

    /**
     * 分页查询账单列表
     */
    IPage<BillItemVo> pageBill(Page<BillItemVo> page,
                               @Param("queryVo") BillQueryVo queryVo);

    /**
     * 查询账单详情
     */
    BillDetailVo selectDetailById(@Param("id") Long id);
}
