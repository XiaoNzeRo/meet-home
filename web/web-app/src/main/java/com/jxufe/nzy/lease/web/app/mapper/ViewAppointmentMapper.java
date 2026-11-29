package com.jxufe.nzy.lease.web.app.mapper;

import com.jxufe.nzy.lease.model.entity.ViewAppointment;
import com.jxufe.nzy.lease.web.app.vo.appointment.AppointmentItemVo;
import com.jxufe.nzy.lease.web.app.vo.appointment.AppointmentReminderItemVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

// 针对表【view_appointment(预约看房信息表)】的数据库操作Mapper
public interface ViewAppointmentMapper extends BaseMapper<ViewAppointment> {

    /**
     * 根据用户 id 查询个人预约看房列表
     * @param userId 用户 id
     * @return 个人预约看房列表
     */
    List<AppointmentItemVo> listItemByUserId(Long userId);

    /**
     * 检查指定房间在指定时间段内是否存在冲突的预约
     * @param roomId 房间 ID
     * @param startTime 开始时间
     * @param excludeId 要排除的预约 ID
     * @return 冲突的预约数量
     */
    int countConflictingAppointments(Long roomId, Date startTime, Long excludeId);

    /**
     * 查询指定时间窗口内的预约提醒候选数据（未发送过对应提醒）。
     * @param startTime 窗口开始时间（含）
     * @param endTime 窗口结束时间（不含）
     * @param statusCode 预约状态码（仅待看房）
     * @param remindTypeCode 提醒类型码
     * @return 待提醒的预约列表
     */
    List<AppointmentReminderItemVo> listReminderCandidates(@Param("startTime") Date startTime,
                                                           @Param("endTime") Date endTime,
                                                           @Param("statusCode") Integer statusCode,
                                                           @Param("remindTypeCode") Integer remindTypeCode);
}

