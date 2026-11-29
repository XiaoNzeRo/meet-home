package com.jxufe.nzy.lease.web.app.controller.settings;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.login.LoginUser;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.UserInfo;
import com.jxufe.nzy.lease.web.app.service.UserInfoService;
import com.jxufe.nzy.lease.web.app.vo.settings.SettingsVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "设置管理")
@RestController
@RequestMapping("/app/")
public class SettingsController {

    private UserInfoService userInfoService;

    @Autowired
    public void setUserInfoService(UserInfoService userInfoService) {
        this.userInfoService = userInfoService;
    }

    @PostMapping("settings/setUserInfo")
    @Operation(summary = "设置用户信息")
    public Result setUserInfo(@RequestBody SettingsVo settingsVo) {
        // 若前端未传任何信息，则不进行更新
        boolean hasUpdateField = settingsVo.getEmail() != null || settingsVo.getPhone() != null;
        if (hasUpdateField) {
            Long userId = LoginUserHolder.get().getUserId();

            // 判断手机号是否已经存在
            if (settingsVo.getPhone() != null) {
                LambdaQueryWrapper<UserInfo> wrapper1 = new LambdaQueryWrapper<>();
                wrapper1.eq(UserInfo::getPhone, settingsVo.getPhone());
                if (userInfoService.count(wrapper1) > 0) {
                    throw new LeaseException(ResultCodeEnum.APP_LOGIN_PHONE_ALREADY_EXIST);
                }
            }

            // 更新用户信息
            LambdaUpdateWrapper<UserInfo> wrapper2 = new LambdaUpdateWrapper<>();
            wrapper2.eq(UserInfo::getId, userId)
                    .set(settingsVo.getEmail() != null && !settingsVo.getEmail().isEmpty(),
                            UserInfo::getEmail, settingsVo.getEmail())
                    .set(settingsVo.getPhone() != null && !settingsVo.getPhone().isEmpty(),
                            UserInfo::getPhone, settingsVo.getPhone());

            userInfoService.update(wrapper2);
        }

        return Result.ok();
    }
}
