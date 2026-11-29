package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.SystemPost;
import com.jxufe.nzy.lease.web.admin.service.SystemPostService;
import com.jxufe.nzy.lease.web.admin.mapper.SystemPostMapper;
import org.springframework.stereotype.Service;

// 针对表【system_post(岗位信息表)】的数据库操作Service实现
@Service
public class SystemPostServiceImpl extends ServiceImpl<SystemPostMapper, SystemPost>
    implements SystemPostService{

}




