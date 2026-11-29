package com.jxufe.nzy.lease.web.app.controller.appointment;


import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.entity.ViewAppointment;
import com.jxufe.nzy.lease.web.app.service.ViewAppointmentService;
import com.jxufe.nzy.lease.web.app.vo.appointment.AppointmentDetailVo;
import com.jxufe.nzy.lease.web.app.vo.appointment.AppointmentItemVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "看房预约信息")
@RestController
@RequestMapping("/app/appointment")
public class ViewAppointmentController {

    private ViewAppointmentService viewAppointmentService;

    @Autowired
    public void setViewAppointmentService(ViewAppointmentService viewAppointmentService) {
        this.viewAppointmentService = viewAppointmentService;
    }

    @Operation(summary = "保存或更新看房预约")
    @PostMapping("/saveOrUpdate")
    public Result saveOrUpdate(@RequestBody ViewAppointment viewAppointment) {
        viewAppointmentService.canReserve(viewAppointment);

        viewAppointment.setUserId(LoginUserHolder.get().getUserId());
        viewAppointmentService.saveOrUpdate(viewAppointment);

        return Result.ok();
    }

    @Operation(summary = "查询个人预约看房列表")
    @GetMapping("listItem")
    public Result<List<AppointmentItemVo>> listItem() {
        List<AppointmentItemVo> res = viewAppointmentService.listItemByUserId(LoginUserHolder.get().getUserId());

        return Result.ok(res);
    }

    @GetMapping("getDetailById")
    @Operation(summary = "根据ID查询预约详情信息")
    public Result<AppointmentDetailVo> getDetailById(Long id) {
        AppointmentDetailVo res = viewAppointmentService.getDetailById(id);

        return Result.ok(res);
    }

}

