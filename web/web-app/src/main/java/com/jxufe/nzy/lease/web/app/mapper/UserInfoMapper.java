package com.jxufe.nzy.lease.web.app.mapper;

import com.jxufe.nzy.lease.model.entity.UserInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

// 针对表【user_info(用户信息表)】的数据库操作Mapper
public interface UserInfoMapper extends BaseMapper<UserInfo> {
    // 判断用户id是否存在
    @Select("select count(*) " +
            "from user_info " +
            "where id=#{id} and is_deleted = 0")
    public boolean exist(Long id);
}




