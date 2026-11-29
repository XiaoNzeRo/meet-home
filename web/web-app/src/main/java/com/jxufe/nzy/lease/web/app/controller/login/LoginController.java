package com.jxufe.nzy.lease.web.app.controller.login;


import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.web.app.service.LoginService;
import com.jxufe.nzy.lease.web.app.vo.user.LoginVo;
import com.jxufe.nzy.lease.web.app.vo.user.UserInfoVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "登录管理")
@RestController
@RequestMapping("/app/")
public class LoginController {

    private LoginService loginService;

    @Autowired
    public void setLoginService(LoginService loginService) {
        this.loginService = loginService;
    }

    @GetMapping("login/getCodeByPhone")
    @Operation(summary = "获取短信验证码")
    public Result getCodeByPhone(@RequestParam String phone) {
        loginService.getCodeByPhone(phone);

        return Result.ok();
    }

    @PostMapping("loginByPhone")
    @Operation(summary = "通过手机号登录")
    public Result<String> loginByPhone(@RequestBody LoginVo loginVo) {
        String token = loginService.loginByPhone(loginVo);

        return Result.ok(token);
    }

    @GetMapping("login/getCodeByEmail")
    @Operation(summary = "获取邮件验证码")
    public Result getCodeByEmail(@RequestParam String email) {
        loginService.getCodeByEmail(email);

        return Result.ok();
    }

    @PostMapping("loginByEmail")
    @Operation(summary = "通过邮箱登录")
    public Result<String> loginByEmail(@RequestBody LoginVo loginVo) {
        String token = loginService.loginByEmail(loginVo);

        return Result.ok(token);
    }

    @GetMapping("info")
    @Operation(summary = "获取登录用户信息")
    public Result<UserInfoVo> info() {
        Long id = LoginUserHolder.get().getUserId();
        UserInfoVo res = loginService.getById(id);

        return Result.ok(res);
    }
}

