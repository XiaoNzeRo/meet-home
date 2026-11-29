package com.jxufe.nzy.lease.web.app.service.impl;

import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.ApartmentInfo;
import com.jxufe.nzy.lease.model.entity.LabelInfo;
import com.jxufe.nzy.lease.model.entity.RoomInfo;
import com.jxufe.nzy.lease.model.entity.ViewAppointment;
import com.jxufe.nzy.lease.model.enums.ItemType;
import com.jxufe.nzy.lease.model.enums.ReleaseStatus;
import com.jxufe.nzy.lease.web.app.mapper.*;
import com.jxufe.nzy.lease.web.app.service.ViewAppointmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.app.vo.apartment.ApartmentItemVo;
import com.jxufe.nzy.lease.web.app.vo.appointment.AppointmentDetailVo;
import com.jxufe.nzy.lease.web.app.vo.appointment.AppointmentItemVo;
import com.jxufe.nzy.lease.web.app.vo.graph.GraphVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Service
public class ViewAppointmentServiceImpl extends ServiceImpl<ViewAppointmentMapper, ViewAppointment>
        implements ViewAppointmentService {

    private ViewAppointmentMapper viewAppointmentMapper;

    private GraphInfoMapper graphInfoMapper;

    private LabelInfoMapper labelInfoMapper;

    private RoomInfoMapper roomInfoMapper;

    private ApartmentInfoMapper apartmentInfoMapper;

    @Autowired
    public ViewAppointmentServiceImpl(ViewAppointmentMapper viewAppointmentMapper,
                                      GraphInfoMapper graphInfoMapper,
                                      LabelInfoMapper labelInfoMapper,
                                      RoomInfoMapper roomInfoMapper,
                                      ApartmentInfoMapper apartmentInfoMapper) {
        this.viewAppointmentMapper = viewAppointmentMapper;
        this.graphInfoMapper = graphInfoMapper;
        this.labelInfoMapper = labelInfoMapper;
        this.roomInfoMapper = roomInfoMapper;
        this.apartmentInfoMapper = apartmentInfoMapper;
    }

    @Override
    public List<AppointmentItemVo> listItemByUserId(Long userId) {
        return viewAppointmentMapper.listItemByUserId(userId);
    }

    @Override
    public AppointmentDetailVo getDetailById(Long id) {
        // 获取预约详情
        ViewAppointment viewAppointment = viewAppointmentMapper.selectById(id);

        if (viewAppointment == null) {
            return null;
        }

        // 获取公寓图片详情
        List<GraphVo> graphVos = graphInfoMapper
                .selectListByItemTypeAndId(ItemType.APARTMENT, viewAppointment.getApartmentId());

        // 获取公寓标签详情
        List<LabelInfo> labelInfos = labelInfoMapper
                .selectListByApartmentId(viewAppointment.getApartmentId());

        // 获取公寓最小租金
        BigDecimal minRent = roomInfoMapper
                .selectMinRentByApartmentId(viewAppointment.getApartmentId());

        // 获取公寓详情
        ApartmentInfo apartmentInfo = apartmentInfoMapper.selectById(viewAppointment.getApartmentId());

        // 赋值
        ApartmentItemVo apartmentItemVo = new ApartmentItemVo();
        apartmentItemVo.setGraphVoList(graphVos);
        apartmentItemVo.setLabelInfoList(labelInfos);
        apartmentItemVo.setMinRent(minRent);
        BeanUtils.copyProperties(apartmentInfo, apartmentItemVo);

        AppointmentDetailVo appointmentDetailVo = new AppointmentDetailVo();
        BeanUtils.copyProperties(viewAppointment, appointmentDetailVo);
        appointmentDetailVo.setApartmentItemVo(apartmentItemVo);

        return appointmentDetailVo;
    }

    @Override
    public void canReserve(ViewAppointment viewAppointment) {
        // 参数校验
        if (viewAppointment.getRoomId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                    "房间 ID 不能为空");
        }
        if (viewAppointment.getAppointmentTime() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                    "预约时间不能为空");
        }
        if (viewAppointment.getName() == null || viewAppointment.getName().trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                    "预约人姓名不能为空");
        }
        if (viewAppointment.getPhone() == null || viewAppointment.getPhone().trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                    "预约人手机号不能为空");
        }

        // 检查房间是否存在且已经发布
        RoomInfo roomInfo = roomInfoMapper.selectById(viewAppointment.getRoomId());
        if (roomInfo == null || roomInfo.getIsRelease().equals(ReleaseStatus.NOT_RELEASED)) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                    "预约失败：该房间暂未发布，无法预约");
        }
        
        // 检查预约时间是否为过去时间
        if (viewAppointment.getAppointmentTime().before(new Date())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(),
                    "预约时间不能是过去的时间");
        }

        // 计算预约时间段（假设预约时长为2小时）
        Date appointmentTime = viewAppointment.getAppointmentTime();

        // 检查是否有时间冲突的预约
        Long excludeId = viewAppointment.getId(); // 更新时排除当前预约 ID
        int conflictCount = viewAppointmentMapper.countConflictingAppointments(
                viewAppointment.getRoomId(),
                appointmentTime,
                excludeId
        );

        if (conflictCount > 0) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(),
                    "该房间在此时间段已被预约，请选择其他时间");
        }
    }
}
