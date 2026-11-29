package com.jxufe.nzy.lease.web.admin.controller.lease;


import cn.hutool.core.util.IdcardUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.web.admin.service.LeaseAgreementService;
import com.jxufe.nzy.lease.web.admin.vo.agreement.AgreementQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.agreement.AgreementVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Tag(name = "租约管理")
@RestController
@RequestMapping("/admin/agreement")
public class LeaseAgreementController {

    private LeaseAgreementService leaseAgreementService;

    @Autowired
    public void setLeaseAgreementService(LeaseAgreementService leaseAgreementService) {
        this.leaseAgreementService = leaseAgreementService;
    }

    @Operation(summary = "保存或修改租约信息")
    @PostMapping("saveOrUpdate")
    public Result<?> saveOrUpdate(@RequestBody LeaseAgreement leaseAgreement) {
        if (leaseAgreement.getIdentificationNumber() == null
                || !IdcardUtil.isValidCard(leaseAgreement.getIdentificationNumber().trim())) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "身份证号码有误！");
        }

        // 若是新建租约操作则需经过判定
        boolean isSave = leaseAgreement.getId() == null;
        if (isSave) {
            leaseAgreementService.checkCanSave(leaseAgreement);
        }

        leaseAgreementService.saveOrUpdate(leaseAgreement);

        return Result.ok();
    }

    @Operation(summary = "根据条件分页查询租约列表")
    @GetMapping("page")
    public Result<IPage<AgreementVo>> page(@RequestParam long current,
                                           @RequestParam long size, AgreementQueryVo queryVo) {
        Page<AgreementVo> page = new Page<>(current, size);
        IPage<AgreementVo> res = leaseAgreementService.pageAgreementVo(page, queryVo);

        return Result.ok(res);
    }

    @Operation(summary = "根据id查询租约信息")
    @GetMapping(name = "getById")
    public Result<AgreementVo> getById(@RequestParam Long id) {
        AgreementVo res = leaseAgreementService.getAgreementVoById(id);

        return Result.ok(res);
    }

    @Operation(summary = "根据id删除租约信息")
    @DeleteMapping("removeById")
    public Result<?> removeById(@RequestParam Long id) {
        leaseAgreementService.removeById(id);

        return Result.ok();
    }

    @Operation(summary = "根据id更新租约状态")
    @PostMapping("updateStatusById")
    public Result<?> updateStatusById(@RequestParam Long id, @RequestParam LeaseStatus status) {
        leaseAgreementService.updateStatusWithNotice(id, status);
        return Result.ok();
    }

    @Operation(summary = "确认续约（生成续约账单并置为待付款）")
    @PostMapping("confirmRenewal")
    public Result<?> confirmRenewal(@RequestParam Long id) {
        leaseAgreementService.confirmRenewal(id);

        return Result.ok();
    }

}

