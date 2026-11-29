package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.UserInfo;
import com.jxufe.nzy.lease.web.admin.service.UserInfoService;
import com.jxufe.nzy.lease.web.admin.mapper.UserInfoMapper;
import org.springframework.stereotype.Service;

// 针对表【user_info(用户信息表)】的数据库操作Service实现
@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo>
    implements UserInfoService{

    private UserInfoMapper userInfoMapper;

    public UserInfoServiceImpl(UserInfoMapper userInfoMapper) {
        this.userInfoMapper = userInfoMapper;
    }

    @Override
    public UserInfo getByIdCard(String identificationNumber) {
        return userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getIdentificationNumber, identificationNumber)
                .select(UserInfo::getId));
    }
}
