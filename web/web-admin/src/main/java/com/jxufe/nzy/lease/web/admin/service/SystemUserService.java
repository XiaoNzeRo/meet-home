package com.jxufe.nzy.lease.web.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.SystemUser;
import com.jxufe.nzy.lease.web.admin.vo.system.user.SystemUserItemVo;
import com.jxufe.nzy.lease.web.admin.vo.system.user.SystemUserQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

// 针对表【system_user(员工信息表)】的数据库操作Service
public interface SystemUserService extends IService<SystemUser> {

    /**
     * 根据条件分页查询后台用户列表
     * @param page 分页查询条件
     * @param queryVo 查询条件
     * @return 查询结果
     */
    IPage<SystemUserItemVo> pageSystemUserItemVo(Page<SystemUserItemVo> page, SystemUserQueryVo queryVo);

    /**
     * 根据ID查询后台用户信息
     * @param id 用户 id
     * @return 目标用户信息
     */
    SystemUserItemVo getSystemUserItemVoById(Long id);
}
