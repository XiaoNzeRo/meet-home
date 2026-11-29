package com.jxufe.nzy.lease.ai.mapper;

import com.jxufe.nzy.lease.model.entity.FacilityInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.ai.RagRoomFacilitiesVo;

import java.util.List;

// 针对表【facility_info(配套信息表)】的数据库操作Mapper
public interface AIFacilityInfoMapper extends BaseMapper<FacilityInfo> {

    /**
     * 根据房间 id 查询配套信息（RAG）
     * @param id 房间 id
     * @return 配套信息（RAG）
     */
    List<RagRoomFacilitiesVo> selectRagListByRoomId(Long id);
}
