package com.jxufe.nzy.lease.web.app.vo.settings;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
@Schema(description = "用户设置VO")
public class SettingsVo {

    @Email
    @Schema(description = "电子邮箱")
    private String email;

    @Schema(description = "手机号码")
    private String phone;
}
