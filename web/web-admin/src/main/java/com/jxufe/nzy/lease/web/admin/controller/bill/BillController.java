package com.jxufe.nzy.lease.web.admin.controller.bill;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.web.admin.dto.bill.BillCreateDto;
import com.jxufe.nzy.lease.web.admin.dto.bill.BillUpdateDto;
import com.jxufe.nzy.lease.web.admin.service.BillManageService;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillItemVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.bill.BillTenantOptionVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 账单管理（管理端）。
 */
@Tag(name = "账单管理")
@RestController
@RequestMapping("/admin/bill")
public class BillController {

    private final BillManageService billManageService;

    public BillController(BillManageService billManageService) {
        this.billManageService = billManageService;
    }

    @Operation(summary = "分页查询账单列表")
    @GetMapping("page")
    public Result<IPage<BillItemVo>> page(@RequestParam long current,
                                          @RequestParam long size,
                                          BillQueryVo queryVo) {
        Page<BillItemVo> page = new Page<>(current, size);
        return Result.ok(billManageService.pageBill(page, queryVo));
    }

    @Operation(summary = "查询账单详情")
    @GetMapping("detail")
    public Result<BillDetailVo> detail(@RequestParam Long id) {
        return Result.ok(billManageService.getDetailById(id));
    }

    @Operation(summary = "更新待支付账单")
    @PostMapping("updatePending")
    public Result<?> updatePending(@RequestBody BillUpdateDto dto) {
        billManageService.updatePendingBill(dto);
        return Result.ok();
    }

    @Operation(summary = "新增待支付账单")
    @PostMapping("createPending")
    public Result<?> createPending(@Valid @RequestBody BillCreateDto dto) {
        billManageService.createPendingBill(dto);
        return Result.ok();
    }

    @Operation(summary = "查询房间下可选租客（租约）")
    @GetMapping("tenantOptionsByRoomId")
    public Result<List<BillTenantOptionVo>> tenantOptionsByRoomId(@RequestParam Long roomId) {
        return Result.ok(billManageService.listTenantOptionsByRoomId(roomId));
    }
}
