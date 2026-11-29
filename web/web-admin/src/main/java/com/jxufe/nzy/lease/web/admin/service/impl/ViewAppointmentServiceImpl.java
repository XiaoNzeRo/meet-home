package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jxufe.nzy.lease.model.entity.ViewAppointment;
import com.jxufe.nzy.lease.model.enums.AppointmentStatus;
import com.jxufe.nzy.lease.web.admin.mapper.ViewAppointmentMapper;
import com.jxufe.nzy.lease.web.admin.service.AdminNoticeService;
import com.jxufe.nzy.lease.web.admin.service.ViewAppointmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.admin.vo.appointment.AppointmentQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.appointment.AppointmentVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 针对表【view_appointment(预约看房信息表)】的数据库操作Service实现v
@Service
public class ViewAppointmentServiceImpl extends ServiceImpl<ViewAppointmentMapper, ViewAppointment>
        implements ViewAppointmentService {

    private ViewAppointmentMapper viewAppointmentMapper;

    private AdminNoticeService adminNoticeService;

    @Autowired
    public void setViewAppointmentMapper(ViewAppointmentMapper viewAppointmentMapper) {
        this.viewAppointmentMapper = viewAppointmentMapper;
    }

    @Autowired
    public void setAdminNoticeService(AdminNoticeService adminNoticeService) {
        this.adminNoticeService = adminNoticeService;
    }

    @Override
    public IPage<AppointmentVo> pageAppointmentVo(Page<AppointmentVo> page, AppointmentQueryVo queryVo) {
        return viewAppointmentMapper.pageAppointmentVo(page, queryVo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatusWithNotice(Long appointmentId, AppointmentStatus status) {
        if (appointmentId == null || status == null) {
            return;
        }

        // 仅当从非 VIEWED 更新为 VIEWED 时触发通知
        LambdaUpdateWrapper<ViewAppointment> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ViewAppointment::getId, appointmentId)
                .ne(ViewAppointment::getAppointmentStatus, AppointmentStatus.VIEWED)
                .set(ViewAppointment::getAppointmentStatus, status);
        int updated = this.update(wrapper) ? 1 : 0;

        if (updated == 0 || status != AppointmentStatus.VIEWED) {
            return;
        }

        ViewAppointment appointment = this.getById(appointmentId);
        if (appointment == null) {
            return;
        }

        String content = "您的预约看房已完成，感谢您的配合。如需继续了解房源，请随时联系管理员。";
        adminNoticeService.sendSystemNotice(
                appointment.getUserId(),
                "看房完成通知",
                content,
                appointment.getId()
        );
    }
}




