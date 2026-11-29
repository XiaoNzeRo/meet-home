package com.jxufe.nzy.lease.web.app.controller.leaseterm;

import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.entity.LeaseTerm;
import com.jxufe.nzy.lease.web.app.service.LeaseTermService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/app/term/")
@Tag(name = "租期信息")
public class LeaseTermController {

    private LeaseTermService leaseTermService;

    @Autowired
    public void setLeaseTermService(LeaseTermService leaseTermService) {
        this.leaseTermService = leaseTermService;
    }

    @GetMapping("listByRoomId")
    @Operation(summary = "根据房间id获取可选获取租期列表")
    public Result<List<LeaseTerm>> list(@RequestParam Long id) {
        List<LeaseTerm> ret = leaseTermService.getListByRoomId(id);

        return Result.ok(ret);
    }
}
