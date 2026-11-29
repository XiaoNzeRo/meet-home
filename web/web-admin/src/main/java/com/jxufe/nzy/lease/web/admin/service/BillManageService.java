package com.jxufe.nzy.lease.web.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.PaymentOrder;
import com.jxufe.nzy.lease.web.admin.dto.bill.BillCreateDto;
import com.jxufe.nzy.lease.web.admin.dto.bill.BillUpdateDto;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillItemVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillTenantOptionVo;

import java.util.List;

/**
 * 账单管理服务（管理端）。
 */
public interface BillManageService extends IService<PaymentOrder> {

    /**
     * 分页查询账单列表
     */
    IPage<BillItemVo> pageBill(Page<BillItemVo> page, BillQueryVo queryVo);

    /**
     * 查询账单详情
     */
    BillDetailVo getDetailById(Long id);

    /**
     * 更新待支付账单信息
     */
    void updatePendingBill(BillUpdateDto dto);

    /**
     * 新增待支付账单
     */
    void createPendingBill(BillCreateDto dto);

    /**
     * 查询房间下可选租客（租约）选项
     */
    List<BillTenantOptionVo> listTenantOptionsByRoomId(Long roomId);
}
