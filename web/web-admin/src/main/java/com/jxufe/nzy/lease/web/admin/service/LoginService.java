package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.web.admin.vo.login.CaptchaVo;
import com.jxufe.nzy.lease.web.admin.vo.login.LoginVo;
import com.jxufe.nzy.lease.web.admin.vo.system.user.SystemUserInfoVo;

public interface LoginService {

    /**
     * 获取图形验证码
     * @return CaptchaVo
     */
    CaptchaVo getCaptcha();

    /**
     * 登录
     * @param loginVo 登录信息
     * @return jwt
     */
    String login(LoginVo loginVo);

    /**
     * 根据用户 id 获取登陆用户个人信息
     * @param userId 用户 id
     * @return 用户信息
     */
    SystemUserInfoVo getSystemUserInfoVoById(Long userId);
}
