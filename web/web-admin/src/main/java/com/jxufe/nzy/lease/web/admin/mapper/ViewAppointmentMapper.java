package com.jxufe.nzy.lease.web.admin.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.ViewAppointment;
import com.jxufe.nzy.lease.web.admin.vo.appointment.AppointmentQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.appointment.AppointmentVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

// 针对表【view_appointment(预约看房信息表)】的数据库操作Mapper
public interface ViewAppointmentMapper extends BaseMapper<ViewAppointment> {

    /**
     * 分页查询预约信息
     * @param page  分页插件
     * @param queryVo   查询条件
     * @return  查询结果
     */
    IPage<AppointmentVo> pageAppointmentVo(Page<AppointmentVo> page, AppointmentQueryVo queryVo);
}




