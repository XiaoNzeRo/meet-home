package com.jxufe.nzy.lease.web.app.controller.user;

import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.login.LoginUser;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.entity.UserInfo;
import com.jxufe.nzy.lease.web.app.service.UserInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "用户信息管理")
@RestController
@RequestMapping("/app/userInfo")
public class UserInfoController {

    private UserInfoService userInfoService;

    public UserInfoController(UserInfoService userInfoService) {
        this.userInfoService = userInfoService;
    }

    @Operation(summary = "保存或更新用户信息")
    @PostMapping("saveOrUpdate")
    public Result saveOrUpdate(@RequestBody UserInfo userInfo) {
        log.info(userInfo.toString());
        userInfoService.saveOrUpdate(userInfo);

        return Result.ok();
    }

    @Operation(summary = "获取用户详细信息")
    @GetMapping("userInfo")
    public Result<UserInfo> getUserInfo() {
        LoginUser loginUser = LoginUserHolder.get();
        if (loginUser == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "用户信息获取失败！");
        }

        return Result.ok(userInfoService.getById(loginUser.getUserId()));
    }

}
