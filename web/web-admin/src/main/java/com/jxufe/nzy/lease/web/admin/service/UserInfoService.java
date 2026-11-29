package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.UserInfo;
import com.baomidou.mybatisplus.extension.service.IService;

// 针对表【user_info(用户信息表)】的数据库操作Service
public interface UserInfoService extends IService<UserInfo> {

    /**
     * 根据身份证号获取用户信息
     * @param identificationNumber 身份证号码
     * @return 用户信息（只包含用户 id）
     */
    UserInfo getByIdCard(String identificationNumber);
}
