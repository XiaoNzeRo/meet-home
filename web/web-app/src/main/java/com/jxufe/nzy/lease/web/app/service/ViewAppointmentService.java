package com.jxufe.nzy.lease.web.app.service;

import com.jxufe.nzy.lease.model.entity.ViewAppointment;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.web.app.vo.appointment.AppointmentDetailVo;
import com.jxufe.nzy.lease.web.app.vo.appointment.AppointmentItemVo;

import java.util.List;

// 针对表【view_appointment(预约看房信息表)】的数据库操作Service
public interface ViewAppointmentService extends IService<ViewAppointment> {

    /**
     * 根据用户 id 查询个人预约看房列表
     * @param userId 用户 id
     * @return 个人预约看房列表
     */
    List<AppointmentItemVo> listItemByUserId(Long userId);

    /**
     * 根据ID查询预约详情信息
     * @param id 预约 id
     * @return 预约详情信息
     */
    AppointmentDetailVo getDetailById(Long id);

    /**
     * 检查是否可以预约
     * @param viewAppointment 预约信息
     */
    void canReserve(ViewAppointment viewAppointment);

}
