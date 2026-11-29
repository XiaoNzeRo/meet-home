package com.jxufe.nzy.lease.web.app.mapper;

import com.jxufe.nzy.lease.model.entity.LeaseTerm;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.ai.RagRoomLeaseTermVo;

import java.util.List;

// 针对表【lease_term(租期)】的数据库操作Mapper
public interface LeaseTermMapper extends BaseMapper<LeaseTerm> {

    /**
     * 根据 房间 id 查询租期信息
     * @param id 房间 id
     * @return 租期信息
     */
    List<LeaseTerm> selectListByRoomId(Long id);

    /**
     * 根据 房间 id 查询租期信息（RAG）
     * @param id 房间 id
     * @return 租期信息（RAG）
     */
    List<RagRoomLeaseTermVo> selectRagListByRoomId(Long id);
}




