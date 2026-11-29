package com.jxufe.nzy.lease.web.app.service.impl;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jxufe.nzy.lease.common.constant.EmailConstant;
import com.jxufe.nzy.lease.common.constant.RedisConstant;
import com.jxufe.nzy.lease.common.email.EmailHandler;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.login.LoginUser;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.common.utils.JwtUtil;
import com.jxufe.nzy.lease.common.utils.VerifyCodeUtil;
import com.jxufe.nzy.lease.model.entity.UserInfo;
import com.jxufe.nzy.lease.model.enums.BaseStatus;
import com.jxufe.nzy.lease.web.app.mapper.UserInfoMapper;
import com.jxufe.nzy.lease.web.app.service.LoginService;
import com.jxufe.nzy.lease.web.app.service.SmsService;
import com.jxufe.nzy.lease.web.app.vo.user.LoginVo;
import com.jxufe.nzy.lease.web.app.vo.user.UserInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    private JwtUtil jwtUtil;


    private StringRedisTemplate redisTemplate;

    private SmsService service;

    private UserInfoMapper userInfoMapper;

    private EmailHandler emailHandler;

    @Autowired
    public LoginServiceImpl(StringRedisTemplate redisTemplate,
                            SmsService service,
                            UserInfoMapper userInfoMapper,
                            EmailHandler emailHandler) {
        this.redisTemplate = redisTemplate;
        this.service = service;
        this.userInfoMapper = userInfoMapper;
        this.emailHandler = emailHandler;
    }

    @Override
    public void getCodeByPhone(String phone) {
        String key = RedisConstant.APP_LOGIN_PREFIX + phone;
        String code = VerifyCodeUtil.getVerifyCode(6);

        // 若同一用户发送验证码的时间间隔小于 APP_LOGIN_CODE_RESEND_TIME_SEC 则阻止其继续发送
        boolean hasKey = redisTemplate.hasKey(key);
        if (hasKey) {
            Long gap = RedisConstant.APP_LOGIN_CODE_TTL_SEC
                    - redisTemplate.getExpire(key, TimeUnit.SECONDS);
            if (gap < RedisConstant.APP_LOGIN_CODE_RESEND_TIME_SEC) {
                throw new LeaseException(ResultCodeEnum.APP_SEND_SMS_TOO_OFTEN);
            }
        }

        // 将验证码存入 redis，并设置TTL
        redisTemplate.opsForValue().set(key, code,
                RedisConstant.APP_LOGIN_CODE_TTL_SEC, TimeUnit.SECONDS);

        // 发送验证码
        service.sendCode(phone, code);
    }

    @Override
    public String loginByPhone(LoginVo loginVo) {
        // 未输入手机号
        if (loginVo == null || loginVo.getPhone() == null) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_PHONE_EMPTY);
        }

        // 未输入验证码
        if (loginVo.getCode() == null) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EMPTY);
        }

        String key = RedisConstant.APP_LOGIN_PREFIX + loginVo.getPhone();
        String code = redisTemplate.opsForValue().get(key);
        if (code == null) { // 验证码已过期
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EXPIRED);
        }

        // 验证码错误
        if (!code.equals(loginVo.getCode())) {
            throw new LeaseException(ResultCodeEnum.ADMIN_CAPTCHA_CODE_ERROR);
        }

        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserInfo::getPhone, loginVo.getPhone());

        UserInfo userInfo = userInfoMapper.selectOne(wrapper);
        if (userInfo == null) {
            userInfo = new UserInfo();

            userInfo.setPhone(loginVo.getPhone());
            userInfo.setNickname("user" + loginVo.getPhone());
            userInfo.setStatus(BaseStatus.ENABLE);

            userInfoMapper.insert(userInfo);
        }

        // 用户已被禁用
        if (userInfo.getStatus() == BaseStatus.DISABLE) {
            throw new LeaseException(ResultCodeEnum.APP_ACCOUNT_DISABLED_ERROR);
        }

        return jwtUtil.createToken(userInfo.getId(), userInfo.getPhone());
    }

    @Override
    public UserInfoVo info() {
        LoginUser loginUser = LoginUserHolder.get();
        System.out.println(loginUser.getUserId());

        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserInfo::getId, loginUser.getUserId());

        UserInfo userInfo = userInfoMapper.selectOne(wrapper);

        return new UserInfoVo(userInfo.getNickname(), userInfo.getAvatarUrl());
    }

    @Override
    public UserInfoVo getById(Long id) {
        UserInfo userInfo = userInfoMapper.selectById(id);

        return new UserInfoVo(userInfo.getNickname(), userInfo.getAvatarUrl());
    }

    @Override
    public void getCodeByEmail(String email) {
        String key = RedisConstant.APP_LOGIN_PREFIX + email;
        String code = VerifyCodeUtil.getVerifyCode(6);

        // 若同一用户发送验证码的时间间隔小于 APP_LOGIN_CODE_RESEND_TIME_SEC 则阻止其继续发送
        boolean hasKey = redisTemplate.hasKey(key);
        if (hasKey) {
            Long gap = RedisConstant.APP_LOGIN_CODE_TTL_SEC
                    - redisTemplate.getExpire(key, TimeUnit.SECONDS);
            if (gap < RedisConstant.APP_LOGIN_CODE_RESEND_TIME_SEC) {
                throw new LeaseException(ResultCodeEnum.APP_SEND_SMS_TOO_OFTEN);
            }
        }

        // 将验证码存入 redis
        redisTemplate.opsForValue().set(key, code,
                RedisConstant.APP_LOGIN_CODE_TTL_SEC, TimeUnit.SECONDS);

        // 发送邮件
        String subject = EmailConstant.VERIFY_CODE_SUBJECT;
        String content = String.format(EmailConstant.VERIFY_CODE_CONTENT, code);
        emailHandler.sendGeneralEmail(subject, content, email);
    }

    @Override
    public String loginByEmail(LoginVo loginVo) {
        // 未输入邮箱
        if (loginVo == null || loginVo.getEmail() == null) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_EMAIL_EMPTY);
        }

        // 未输入验证码
        if (loginVo.getCode() == null) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EMPTY);
        }

        String key = RedisConstant.APP_LOGIN_PREFIX + loginVo.getEmail();
        String code = redisTemplate.opsForValue().get(key);
        if (code == null) { // 验证码已过期
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EXPIRED);
        }

        // 验证码错误
        if (!code.equals(loginVo.getCode())) {
            throw new LeaseException(ResultCodeEnum.ADMIN_CAPTCHA_CODE_ERROR);
        }

        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserInfo::getEmail, loginVo.getEmail());

        UserInfo userInfo = userInfoMapper.selectOne(wrapper);
        if (userInfo == null) {
            userInfo = new UserInfo();

            userInfo.setEmail(loginVo.getEmail());
            userInfo.setNickname("user" + loginVo.getEmail());
            userInfo.setStatus(BaseStatus.ENABLE);

            userInfoMapper.insert(userInfo);
        }

        // 用户已被禁用
        if (userInfo.getStatus() == BaseStatus.DISABLE) {
            throw new LeaseException(ResultCodeEnum.APP_ACCOUNT_DISABLED_ERROR);
        }

        return jwtUtil.createToken(userInfo.getId(), userInfo.getEmail());
    }
}
