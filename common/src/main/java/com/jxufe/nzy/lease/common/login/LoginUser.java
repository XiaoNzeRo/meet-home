package com.jxufe.nzy.lease.common.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 登录用户信息
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginUser {
    // id
    private Long userId;

    // 用户名
    private String username;
}
