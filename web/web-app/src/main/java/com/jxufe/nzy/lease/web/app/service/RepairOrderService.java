package com.jxufe.nzy.lease.web.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.RepairOrder;
import com.jxufe.nzy.lease.web.app.dto.repair.RepairApplyDto;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairLeaseOptionVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairOrderDetailVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairOrderItemVo;

import java.util.List;

/**
 * 报修工单服务。
 */
public interface RepairOrderService extends IService<RepairOrder> {

    /**
     * 获取当前用户的有效租约选项（用于报修预填）。
     * @param userId 用户 id
     * @return 租约选项列表
     */
    List<RepairLeaseOptionVo> listLeaseOptionsByUser(Long userId);

    /**
     * 提交报修申请。
     * @param userId 用户 id
     * @param applyDto 报修参数
     */
    void applyRepair(Long userId, RepairApplyDto applyDto);

    /**
     * 获取当前用户的报修列表。
     * @param userId 用户 id
     * @return 报修列表
     */
    List<RepairOrderItemVo> listItemByUserId(Long userId);

    /**
     * 获取报修详情（需校验归属）。
     * @param userId 用户 id
     * @param id 工单 id
     * @return 报修详情
     */
    RepairOrderDetailVo getDetailById(Long userId, Long id);

    /**
     * 取消报修（仅待审核状态可取消）。
     * @param userId 用户 id
     * @param id 工单 id
     */
    void cancelById(Long userId, Long id);

    /**
     * 租客验收报修（仅待验收状态可确认）。
     * @param userId 用户 id
     * @param id 工单 id
     */
    void acceptById(Long userId, Long id);
}
