package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.SystemPost;
import com.jxufe.nzy.lease.model.entity.SystemUser;
import com.jxufe.nzy.lease.web.admin.mapper.SystemPostMapper;
import com.jxufe.nzy.lease.web.admin.mapper.SystemUserMapper;
import com.jxufe.nzy.lease.web.admin.service.SystemUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.admin.vo.system.user.SystemUserItemVo;
import com.jxufe.nzy.lease.web.admin.vo.system.user.SystemUserQueryVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// 针对表【system_user(员工信息表)】的数据库操作Service实现
@Service
public class SystemUserServiceImpl extends ServiceImpl<SystemUserMapper, SystemUser>
        implements SystemUserService {

    private SystemUserMapper systemUserMapper;

    private SystemPostMapper systemPostMapper;

    @Autowired
    public void setSystemUserMapper(SystemUserMapper systemUserMapper) {
        this.systemUserMapper = systemUserMapper;
    }

    @Autowired
    public void setSystemPostMapper(SystemPostMapper systemPostMapper) {
        this.systemPostMapper = systemPostMapper;
    }

    @Override
    public IPage<SystemUserItemVo> pageSystemUserItemVo(Page<SystemUserItemVo> page,
                                                        SystemUserQueryVo queryVo) {
        return systemUserMapper.pageSystemUserItemVo(page, queryVo);
    }

    @Override
    public SystemUserItemVo getSystemUserItemVoById(Long id) {
        SystemUser systemUser = systemUserMapper.selectById(id);

        SystemPost systemPost = systemPostMapper.selectById(systemUser.getPostId());

        SystemUserItemVo res = new SystemUserItemVo();
        BeanUtils.copyProperties(systemUser, res);
        res.setPostName(systemPost.getName());

        return res;
    }
}




