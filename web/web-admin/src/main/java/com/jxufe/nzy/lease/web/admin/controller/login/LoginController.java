package com.jxufe.nzy.lease.web.admin.controller.login;


import com.jxufe.nzy.lease.common.login.LoginUser;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.web.admin.service.LoginService;
import com.jxufe.nzy.lease.web.admin.vo.login.CaptchaVo;
import com.jxufe.nzy.lease.web.admin.vo.login.LoginVo;
import com.jxufe.nzy.lease.web.admin.vo.system.user.SystemUserInfoVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "后台管理系统登录管理")
@RestController
@RequestMapping("/admin")
public class LoginController {

    private LoginService loginService;

    @Autowired
    public void setLoginService(LoginService loginService) {
        this.loginService = loginService;
    }

    @Operation(summary = "获取图形验证码")
    @GetMapping("login/captcha")
    public Result<CaptchaVo> getCaptcha() {
        CaptchaVo res = loginService.getCaptcha();

        return Result.ok(res);
    }

    @Operation(summary = "登录")
    @PostMapping("login")
    public Result<String> login(@RequestBody LoginVo loginVo) {
        String token = loginService.login(loginVo);

        return Result.ok(token);
    }

    @Operation(summary = "获取登陆用户个人信息")
    @GetMapping("info")
    public Result<SystemUserInfoVo> info() {
        LoginUser loginUser = LoginUserHolder.get();
        SystemUserInfoVo res = loginService.getSystemUserInfoVoById(loginUser.getUserId());

        return Result.ok(res);
    }
}