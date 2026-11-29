package com.jxufe.nzy.lease.web.app.service;

import com.jxufe.nzy.lease.web.app.vo.user.LoginVo;
import com.jxufe.nzy.lease.web.app.vo.user.UserInfoVo;

public interface LoginService {

    /**
     * 发送短信验证码
     * @param phone 手机号
     */
    void getCodeByPhone(String phone);

    /**
     * 登录
     * @param loginVo 登录信息
     * @return token
     */
    String loginByPhone(LoginVo loginVo);

    /**
     * 获取登录用户信息
     * @return 登录用户信息
     */
    UserInfoVo info();

    /**
     * 根据 id 获取登录用户信息
     * @return 登录用户信息
     */
    UserInfoVo getById(Long id);

    /**
     * 获取邮件验证码
     * @param email 邮箱地址
     */
    void getCodeByEmail(String email);

    /**
     * 用户登录
     * @param loginVo 登录信息
     * @return token
     */
    String loginByEmail(LoginVo loginVo);
}
