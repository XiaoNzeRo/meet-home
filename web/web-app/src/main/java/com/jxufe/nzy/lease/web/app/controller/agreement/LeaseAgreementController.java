package com.jxufe.nzy.lease.web.app.controller.agreement;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jxufe.nzy.lease.common.login.LoginUser;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.entity.LeaseRenewalRequest;
import com.jxufe.nzy.lease.model.entity.UserInfo;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.web.app.service.LeaseAgreementService;
import com.jxufe.nzy.lease.web.app.service.LeaseRenewalRequestService;
import com.jxufe.nzy.lease.web.app.service.UserInfoService;
import com.jxufe.nzy.lease.web.app.vo.agreement.AgreementDetailVo;
import com.jxufe.nzy.lease.web.app.vo.agreement.AgreementItemVo;
import com.jxufe.nzy.lease.web.app.vo.agreement.LeaseRenewalApplyDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/app/agreement")
@Tag(name = "租约信息")
public class LeaseAgreementController {

    private LeaseAgreementService leaseAgreementService;

    private UserInfoService userInfoService;

    private LeaseRenewalRequestService leaseRenewalRequestService;

    @Autowired
    public LeaseAgreementController(LeaseAgreementService leaseAgreementService,
                                    UserInfoService userInfoService,
                                    LeaseRenewalRequestService leaseRenewalRequestService) {
        this.leaseAgreementService = leaseAgreementService;
        this.userInfoService = userInfoService;
        this.leaseRenewalRequestService = leaseRenewalRequestService;
    }

    @Operation(summary = "获取个人租约基本信息列表")
    @GetMapping("listItem")
    public Result<List<AgreementItemVo>> listItem() {
        LoginUser loginUser = LoginUserHolder.get();
        UserInfo user = userInfoService.getById(loginUser.getUserId());

        List<AgreementItemVo> res = leaseAgreementService
                .listItemByIdentificationNumber(user.getIdentificationNumber());

        return Result.ok(res);
    }

    @Operation(summary = "根据 id 获取租约详细信息")
    @GetMapping("getDetailById")
    public Result<AgreementDetailVo> getDetailById(@RequestParam Long id) {
        AgreementDetailVo res = leaseAgreementService.getDetailById(id);

        return Result.ok(res);
    }

    @Operation(summary = "根据 id 更新租约状态", description = "用于确认租约和提前退租")
    @PostMapping("updateStatusById")
    public Result<Void> updateStatusById(@RequestParam Long id, @RequestParam LeaseStatus leaseStatus) {
        LambdaUpdateWrapper<LeaseAgreement> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(LeaseAgreement::getId, id)
                .set(LeaseAgreement::getStatus, leaseStatus)
                .set(LeaseAgreement::getUserId, LoginUserHolder.get().getUserId().toString());

        leaseAgreementService.update(wrapper);

        return Result.ok();
    }

    @Operation(summary = "保存或更新租约", description = "用于续约，含续约校验（只能续最新一期+同周期幂等）")
    @PostMapping("saveOrUpdate")
    public Result<LeaseAgreement> saveOrUpdate(@RequestBody LeaseAgreement leaseAgreement) {
        LoginUser loginUser = LoginUserHolder.get();

        leaseAgreement.setUserId(loginUser.getUserId().toString());

        LeaseAgreement result = leaseAgreementService.saveOrUpdateWithRenewalCheck(leaseAgreement);

        return Result.ok(result);
    }

    @Operation(summary = "申请或修改续约", description = "在原租约上申请续约，生成/更新续约申请")
    @PostMapping("renewal/apply")
    public Result<LeaseRenewalRequest> applyRenewal(@RequestBody LeaseRenewalApplyDto applyDto) {
        LoginUser loginUser = LoginUserHolder.get();
        LeaseRenewalRequest result = leaseRenewalRequestService.applyRenewal(applyDto,
                String.valueOf(loginUser.getUserId()));

        return Result.ok(result);
    }

    @Operation(summary = "获取租约的待确认续约申请")
    @GetMapping("renewal/getByAgreementId")
    public Result<LeaseRenewalRequest> getRenewalByAgreementId(@RequestParam Long id) {
        LoginUser loginUser = LoginUserHolder.get();
        LeaseRenewalRequest result = leaseRenewalRequestService.getPendingByAgreementId(id,
                String.valueOf(loginUser.getUserId()));

        return Result.ok(result);
    }

    @Operation(summary = "取消续约申请")
    @PostMapping("renewal/cancel")
    public Result<Void> cancelRenewal(@RequestParam Long agreementId) {
        LoginUser loginUser = LoginUserHolder.get();
        leaseRenewalRequestService.cancelRenewal(agreementId,
                String.valueOf(loginUser.getUserId()));

        return Result.ok();
    }

}
