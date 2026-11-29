package com.jxufe.nzy.lease.web.admin.controller.repair;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.enums.RepairOrderStatus;
import com.jxufe.nzy.lease.web.admin.dto.repair.RepairAuditDto;
import com.jxufe.nzy.lease.web.admin.dto.repair.RepairCategorySaveOrUpdateDto;
import com.jxufe.nzy.lease.web.admin.dto.repair.RepairScheduleDto;
import com.jxufe.nzy.lease.web.admin.service.RepairCategoryService;
import com.jxufe.nzy.lease.web.admin.service.RepairOrderService;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairCategoryManageTreeVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairCategoryTreeVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairStatusOptionVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 报修管理（管理端）。
 */
@Tag(name = "报修管理")
@RestController
@RequestMapping("/admin/repair")
public class RepairController {

    private final RepairOrderService repairOrderService;
    private final RepairCategoryService repairCategoryService;

    public RepairController(RepairOrderService repairOrderService,
                            RepairCategoryService repairCategoryService) {
        this.repairOrderService = repairOrderService;
        this.repairCategoryService = repairCategoryService;
    }

    @Operation(summary = "分页查询报修工单")
    @GetMapping("page")
    public Result<IPage<RepairOrderVo>> page(@RequestParam long current,
                                             @RequestParam long size,
                                             RepairOrderQueryVo queryVo) {
        Page<RepairOrderVo> page = new Page<>(current, size);
        return Result.ok(repairOrderService.pageRepairOrderVo(page, queryVo));
    }

    @Operation(summary = "获取报修工单详情")
    @GetMapping("detail")
    public Result<RepairOrderDetailVo> detail(@RequestParam Long id) {
        return Result.ok(repairOrderService.getDetailById(id));
    }

    @Operation(summary = "审核报修工单")
    @PostMapping("audit")
    public Result<?> audit(@RequestBody RepairAuditDto auditDto) {
        repairOrderService.audit(auditDto);
        return Result.ok();
    }

    @Operation(summary = "预约上门时间")
    @PostMapping("schedule")
    public Result<?> schedule(@RequestBody RepairScheduleDto scheduleDto) {
        repairOrderService.schedule(scheduleDto);
        return Result.ok();
    }

    @Operation(summary = "标记维修完成")
    @PostMapping("finish")
    public Result<?> finish(@RequestParam Long id) {
        repairOrderService.finish(id);
        return Result.ok();
    }

    @Operation(summary = "获取报修类别树")
    @GetMapping("category/tree")
    public Result<List<RepairCategoryTreeVo>> listCategoryTree() {
        return Result.ok(repairCategoryService.listCategoryTree());
    }

    @Operation(summary = "获取报修类别管理树（含禁用）")
    @GetMapping("category/treeAll")
    public Result<List<RepairCategoryManageTreeVo>> listCategoryTreeAll() {
        return Result.ok(repairCategoryService.listManageTree());
    }

    @Operation(summary = "新增/编辑报修类别")
    @PostMapping("category/saveOrUpdate")
    public Result<?> saveOrUpdateCategory(@RequestBody RepairCategorySaveOrUpdateDto dto) {
        repairCategoryService.saveOrUpdateCategory(dto);
        return Result.ok();
    }

    @Operation(summary = "删除报修类别")
    @DeleteMapping("category/removeById")
    public Result<?> removeCategoryById(@RequestParam Long id) {
        repairCategoryService.removeCategoryById(id);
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
