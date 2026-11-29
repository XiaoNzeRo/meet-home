package com.jxufe.nzy.lease.web.app.service.ai.tool;

import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.model.entity.RoomInfo;
import com.jxufe.nzy.lease.model.entity.ViewAppointment;
import com.jxufe.nzy.lease.model.enums.AppointmentStatus;
import com.jxufe.nzy.lease.web.app.mapper.RoomInfoMapper;
import com.jxufe.nzy.lease.web.app.service.ViewAppointmentService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * AI 中介预约工具类
 */
@Component
public class AppointmentTools {

    private ViewAppointmentService viewAppointmentService;

    private RoomInfoMapper roomInfoMapper;

    @Autowired
    public AppointmentTools(ViewAppointmentService viewAppointmentService,
                            RoomInfoMapper roomInfoMapper) {
        this.viewAppointmentService = viewAppointmentService;
        this.roomInfoMapper = roomInfoMapper;
    }

    /**
     * 创建看房预约
     *
     * @param userId          用户 ID
     * @param roomId          房间 ID
     * @param appointmentTime 预约时间，格式：yyyy-MM-dd HH:mm
     * @param name            用户姓名
     * @param phone           用户手机号
     * @param additionalInfo  备注信息（可选）
     * @return 预约结果信息
     */
    @Tool("""
            创建看房预约（createViewAppointment）。
            参数说明：userId-用户ID（必填），roomId-房间ID（必填），
            appointmentTime-预约时间格式为yyyy-MM-dd HH:mm（必填），name-用户姓名（必填），
            phone-用户手机号（必填），additionalInfo-备注信息（可选）
            """)
    public String createViewAppointment(Long userId,
                                        Long roomId,
                                        String appointmentTime,
                                        String name,
                                        String phone,
                                        String additionalInfo) {
        try {
            // 1. 参数校验
            if (userId == null || roomId == null || appointmentTime == null ||
                    name == null || name.trim().isEmpty() ||
                    phone == null || phone.trim().isEmpty()) {
                return "预约失败：缺少必填信息，请提供完整的用户ID、房间ID、预约时间、姓名和手机号";
            }

            // 2. 验证房间是否存在
            RoomInfo roomInfo = roomInfoMapper.selectById(roomId);
            if (roomInfo == null) {
                return "预约失败：房间ID " + roomId + " 不存在，请核实房间编号";
            }

            // 3. 解析预约时间
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            Date parsedAppointmentTime;
            try {
                parsedAppointmentTime = sdf.parse(appointmentTime);
            } catch (Exception e) {
                return "预约失败：预约时间格式不正确，请使用 yyyy-MM-dd HH:mm 格式，例如：2026-01-15 14:30";
            }

            // 4. 创建预约记录
            ViewAppointment viewAppointment = new ViewAppointment();
            viewAppointment.setUserId(userId);
            viewAppointment.setRoomId(roomId);
            viewAppointment.setApartmentId(roomInfo.getApartmentId());
            viewAppointment.setAppointmentTime(parsedAppointmentTime);
            viewAppointment.setName(name);
            viewAppointment.setPhone(phone);
            viewAppointment.setAdditionalInfo(additionalInfo != null ? additionalInfo : "");
            viewAppointment.setAppointmentStatus(AppointmentStatus.WAITING);

            // 5. 执行预约校验
            viewAppointmentService.canReserve(viewAppointment);

            // 6. 保存预约
            viewAppointmentService.save(viewAppointment);

            // 7. 返回成功信息
            return "预约成功！预约单号：" + viewAppointment.getId() +
                    "，预约时间：" + appointmentTime +
                    "，请按时前往看房。如有疑问，请联系客服。";

        } catch (LeaseException e) {
            return "预约失败：" + e.getMessage();
        } catch (Exception e) {
            return "预约失败：请联系客服！" + e.getMessage();
        }
    }
}
