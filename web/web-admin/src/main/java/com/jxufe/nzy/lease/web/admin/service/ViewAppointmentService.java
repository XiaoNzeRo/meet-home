package com.jxufe.nzy.lease.web.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.ViewAppointment;
import com.jxufe.nzy.lease.web.admin.vo.appointment.AppointmentQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.appointment.AppointmentVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

// 针对表【view_appointment(预约看房信息表)】的数据库操作Service
public interface ViewAppointmentService extends IService<ViewAppointment> {

    /**
     * 分页查询预约信息
     * @param page  分页插件
     * @param queryVo   查询条件
     * @return  查询结果
     */
    IPage<AppointmentVo> pageAppointmentVo(Page<AppointmentVo> page, AppointmentQueryVo queryVo);

    /**
     * 更新预约状态并在带看完成时发送通知。
     * @param appointmentId 预约ID
     * @param status 预约状态
     */
    void updateStatusWithNotice(Long appointmentId, com.jxufe.nzy.lease.model.enums.AppointmentStatus status);
}
