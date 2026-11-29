package com.jxufe.nzy.lease.web.admin.mapper;

import com.jxufe.nzy.lease.model.entity.LeaseTerm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

// 针对表【lease_term(租期)】的数据库操作Mapper
public interface LeaseTermMapper extends BaseMapper<LeaseTerm> {

    /**
     * 根据房间 id 查询可选租期
     * @param id 房间 id
     * @return 可选租期列表
     */
    List<LeaseTerm> getListByRoomId(Long id);
}




