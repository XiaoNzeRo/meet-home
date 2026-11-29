package com.jxufe.nzy.lease.web.app.controller.repair;

import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.enums.RepairOrderStatus;
import com.jxufe.nzy.lease.web.app.dto.repair.RepairApplyDto;
import com.jxufe.nzy.lease.web.app.service.RepairCategoryService;
import com.jxufe.nzy.lease.web.app.service.RepairOrderService;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairCategoryTreeVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairLeaseOptionVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairOrderDetailVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairOrderItemVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairStatusOptionVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 报修工单（用户端）。
 */
@Tag(name = "报修工单（用户端）")
@RestController
@RequestMapping("/app/repair")
public class RepairController {

    private final RepairCategoryService repairCategoryService;
    private final RepairOrderService repairOrderService;

    public RepairController(RepairCategoryService repairCategoryService,
                            RepairOrderService repairOrderService) {
        this.repairCategoryService = repairCategoryService;
        this.repairOrderService = repairOrderService;
    }

    @Operation(summary = "获取报修类别树")
    @GetMapping("category/tree")
    public Result<List<RepairCategoryTreeVo>> listCategoryTree() {
        return Result.ok(repairCategoryService.listCategoryTree());
    }

    @Operation(summary = "获取报修可选租约")
    @GetMapping("leaseOptions")
    public Result<List<RepairLeaseOptionVo>> listLeaseOptions() {
        Long userId = LoginUserHolder.get().getUserId();
        return Result.ok(repairOrderService.listLeaseOptionsByUser(userId));
    }

    @Operation(summary = "提交报修申请")
    @PostMapping("apply")
    public Result<?> apply(@RequestBody RepairApplyDto applyDto) {
        Long userId = LoginUserHolder.get().getUserId();
        repairOrderService.applyRepair(userId, applyDto);
        return Result.ok();
    }

    @Operation(summary = "查询我的报修列表")
    @GetMapping("listItem")
    public Result<List<RepairOrderItemVo>> listItem() {
        Long userId = LoginUserHolder.get().getUserId();
        return Result.ok(repairOrderService.listItemByUserId(userId));
    }

    @Operation(summary = "获取报修详情")
    @GetMapping("detail")
    public Result<RepairOrderDetailVo> detail(@RequestParam Long id) {
        Long userId = LoginUserHolder.get().getUserId();
        return Result.ok(repairOrderService.getDetailById(userId, id));
    }

    @Operation(summary = "取消报修")
    @PostMapping("cancel")
    public Result<?> cancel(@RequestParam Long id) {
        Long userId = LoginUserHolder.get().getUserId();
        repairOrderService.cancelById(userId, id);
        return Result.ok();
    }

    @Operation(summary = "确认验收")
    @PostMapping("accept")
    public Result<?> accept(@RequestParam Long id) {
        Long userId = LoginUserHolder.get().getUserId();
        repairOrderService.acceptById(userId, id);
        return Result.ok();
    }

    @Operation(summary = "获取报修状态选项")
    @GetMapping("status/options")
    public Result<List<RepairStatusOptionVo>> statusOptions() {
        List<RepairStatusOptionVo> options = new ArrayList<>();
        for (RepairOrderStatus status : RepairOrderStatus.values()) {
            RepairStatusOptionVo option = new RepairStatusOptionVo();
            option.setValue(status.getCode());
            option.setLabel(status.getName());
            options.add(option);
        }
        return Result.ok(options);
    }
}
