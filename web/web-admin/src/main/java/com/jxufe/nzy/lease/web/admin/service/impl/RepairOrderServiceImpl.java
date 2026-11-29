package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.RepairOrder;
import com.jxufe.nzy.lease.model.entity.RepairOrderImage;
import com.jxufe.nzy.lease.model.enums.RepairOrderStatus;
import com.jxufe.nzy.lease.web.admin.dto.repair.RepairAuditDto;
import com.jxufe.nzy.lease.web.admin.dto.repair.RepairScheduleDto;
import com.jxufe.nzy.lease.web.admin.mapper.RepairOrderImageMapper;
import com.jxufe.nzy.lease.web.admin.mapper.RepairOrderMapper;
import com.jxufe.nzy.lease.web.admin.service.AdminNoticeService;
import com.jxufe.nzy.lease.web.admin.service.RepairOrderService;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报修工单服务实现（管理端）。
 */
@Service
public class RepairOrderServiceImpl extends ServiceImpl<RepairOrderMapper, RepairOrder>
        implements RepairOrderService {

    private final RepairOrderMapper repairOrderMapper;
    private final RepairOrderImageMapper repairOrderImageMapper;
    private final AdminNoticeService adminNoticeService;

    public RepairOrderServiceImpl(RepairOrderMapper repairOrderMapper,
                                  RepairOrderImageMapper repairOrderImageMapper,
                                  AdminNoticeService adminNoticeService) {
        this.repairOrderMapper = repairOrderMapper;
        this.repairOrderImageMapper = repairOrderImageMapper;
        this.adminNoticeService = adminNoticeService;
    }

    @Override
    public IPage<RepairOrderVo> pageRepairOrderVo(Page<RepairOrderVo> page, RepairOrderQueryVo queryVo) {
        IPage<RepairOrderVo> result = repairOrderMapper.pageRepairOrderVo(page, queryVo);

        // 补充状态名称，避免前端硬编码
        if (result != null && !CollectionUtils.isEmpty(result.getRecords())) {
            for (RepairOrderVo record : result.getRecords()) {
                if (record.getStatus() != null) {
                    record.setStatusName(record.getStatus().getName());
                }
            }
        }

        return result;
    }

    @Override
    public RepairOrderDetailVo getDetailById(Long id) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "工单 id 不能为空");
        }

        RepairOrderDetailVo detail = repairOrderMapper.getDetailById(id);
        if (detail == null) {
            return null;
        }

        // 补充状态名称
        if (detail.getStatus() != null) {
            detail.setStatusName(detail.getStatus().getName());
        }

        // 补充图片列表
        List<RepairOrderImage> images = repairOrderImageMapper.listByRepairOrderId(id);
        if (!CollectionUtils.isEmpty(images)) {
            detail.setImageUrls(images.stream()
                    .map(RepairOrderImage::getUrl)
                    .collect(Collectors.toList()));
        }

        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(RepairAuditDto auditDto) {
        if (auditDto == null || auditDto.getId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "工单 id 不能为空");
        }
        if (auditDto.getApproved() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "审核结果不能为空");
        }

        // 仅允许审核“待审核”工单
        RepairOrderStatus targetStatus = auditDto.getApproved()
                ? RepairOrderStatus.WAIT_SCHEDULE
                : RepairOrderStatus.REJECTED;

        if (!auditDto.getApproved()
                && (auditDto.getAuditRemark() == null || auditDto.getAuditRemark().trim().isEmpty())) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "驳回原因不能为空");
        }

        LambdaUpdateWrapper<RepairOrder> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RepairOrder::getId, auditDto.getId())
                .eq(RepairOrder::getStatus, RepairOrderStatus.WAIT_AUDIT)
                .set(RepairOrder::getStatus, targetStatus)
                .set(RepairOrder::getAuditRemark, auditDto.getAuditRemark());

        boolean updated = this.update(wrapper);
        if (!updated) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "工单状态不允许审核");
        }

        // 发送系统通知
        RepairOrder order = this.getById(auditDto.getId());
        if (order == null) {
            return;
        }
        String title = auditDto.getApproved() ? "报修审核通过" : "报修审核未通过";
        String content = auditDto.getApproved()
                ? "您的报修申请已通过审核，我们将尽快安排上门。"
                : "您的报修申请未通过审核，原因：" + auditDto.getAuditRemark();
        adminNoticeService.sendSystemNotice(order.getUserId(), title, content, order.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void schedule(RepairScheduleDto scheduleDto) {
        if (scheduleDto == null || scheduleDto.getId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "工单 id 不能为空");
        }
        if (scheduleDto.getScheduledTime() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "预约上门时间不能为空");
        }
        if (scheduleDto.getScheduledTime().before(new Date())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "预约时间不能早于当前时间");
        }
        if (scheduleDto.getMaintainerName() == null || scheduleDto.getMaintainerName().trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "维修人员姓名不能为空");
        }
        if (scheduleDto.getMaintainerPhone() == null || scheduleDto.getMaintainerPhone().trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "维修人员电话不能为空");
        }

        LambdaUpdateWrapper<RepairOrder> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RepairOrder::getId, scheduleDto.getId())
                .eq(RepairOrder::getStatus, RepairOrderStatus.WAIT_SCHEDULE)
                .set(RepairOrder::getStatus, RepairOrderStatus.SCHEDULED)
                .set(RepairOrder::getScheduledTime, scheduleDto.getScheduledTime())
                .set(RepairOrder::getMaintainerName, scheduleDto.getMaintainerName().trim())
                .set(RepairOrder::getMaintainerPhone, scheduleDto.getMaintainerPhone().trim());

        boolean updated = this.update(wrapper);
        if (!updated) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "工单状态不允许预约");
        }

        // 发送系统通知
        RepairOrder order = this.getById(scheduleDto.getId());
        if (order == null) {
            return;
        }
        String timeText = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(scheduleDto.getScheduledTime());
        String content = "您的报修已预约上门，时间：" + timeText + "。请保持电话畅通。";
        adminNoticeService.sendSystemNotice(order.getUserId(), "报修预约通知", content, order.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finish(Long id) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "工单 id 不能为空");
        }

        LambdaUpdateWrapper<RepairOrder> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RepairOrder::getId, id)
                .eq(RepairOrder::getStatus, RepairOrderStatus.SCHEDULED)
                .set(RepairOrder::getStatus, RepairOrderStatus.WAIT_ACCEPTANCE)
                .set(RepairOrder::getFinishTime, new Date());

        boolean updated = this.update(wrapper);
        if (!updated) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "工单状态不允许完工");
        }

        // 发送系统通知
        RepairOrder order = this.getById(id);
        if (order == null) {
            return;
        }
        String content = "维修已完成，请前往“我的房间-报修”进行验收确认。";
        adminNoticeService.sendSystemNotice(order.getUserId(), "维修完成通知", content, order.getId());
    }
}
