package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.UserInfo;
import com.jxufe.nzy.lease.web.app.service.UserInfoService;
import com.jxufe.nzy.lease.web.app.mapper.UserInfoMapper;
import com.jxufe.nzy.lease.web.app.vo.settings.SettingsVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo>
    implements UserInfoService{

}




