package com.jxufe.nzy.lease.web.app.vo.user;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
@Schema(description = "APP端登录实体")
public class LoginVo {

    @Schema(description = "手机号码")
    private String phone;

    @Email
    @Schema(description = "邮箱地址")
    private String email;

    @Schema(description = "短信验证码")
    private String code;
}
