package com.jxufe.nzy.lease.web.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.RepairOrder;
import com.jxufe.nzy.lease.web.admin.dto.repair.RepairAuditDto;
import com.jxufe.nzy.lease.web.admin.dto.repair.RepairScheduleDto;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderVo;

/**
 * 报修工单服务（管理端）。
 */
public interface RepairOrderService extends IService<RepairOrder> {

    /**
     * 分页查询报修工单。
     * @param page 分页对象
     * @param queryVo 查询条件
     * @return 分页结果
     */
    IPage<RepairOrderVo> pageRepairOrderVo(Page<RepairOrderVo> page, RepairOrderQueryVo queryVo);

    /**
     * 获取工单详情（含图片）。
     * @param id 工单 id
     * @return 工单详情
     */
    RepairOrderDetailVo getDetailById(Long id);

    /**
     * 审核报修工单（通过/驳回）。
     * @param auditDto 审核参数
     */
    void audit(RepairAuditDto auditDto);

    /**
     * 设置预约上门时间并派工。
     * @param scheduleDto 预约参数
     */
    void schedule(RepairScheduleDto scheduleDto);

    /**
     * 标记维修完成（待验收）。
     * @param id 工单 id
     */
    void finish(Long id);
}
