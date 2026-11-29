package com.jxufe.nzy.lease.web.admin.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.SystemUser;
import com.jxufe.nzy.lease.web.admin.vo.system.user.SystemUserItemVo;
import com.jxufe.nzy.lease.web.admin.vo.system.user.SystemUserQueryVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

// 针对表【system_user(员工信息表)】的数据库操作Mapper
public interface SystemUserMapper extends BaseMapper<SystemUser> {

    /**
     * 根据条件分页查询后台用户列表
     * @param page 分页查询条件
     * @param queryVo 查询条件
     * @return 查询结果
     */
    IPage<SystemUserItemVo> pageSystemUserItemVo(Page<SystemUserItemVo> page, SystemUserQueryVo queryVo);

    /**
     * 根据用户名查询 SystemUser 信息
     * @param username 用户名
     * @return 查询结果
     */
    SystemUser selectSystemUserByUsername(String username);
}




