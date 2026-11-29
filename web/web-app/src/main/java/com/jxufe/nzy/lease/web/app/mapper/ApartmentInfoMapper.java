package com.jxufe.nzy.lease.web.app.mapper;

import com.jxufe.nzy.lease.model.entity.ApartmentInfo;
import com.jxufe.nzy.lease.model.ai.RagApartmentDetailVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

// 针对表【apartment_info(公寓信息表)】的数据库操作Mapper
public interface ApartmentInfoMapper extends BaseMapper<ApartmentInfo> {

    /**
     * 根据公寓 id 获取公寓名称
     * @param apartmentId 公寓 id
     * @return 公寓名称
     */
    String getApartmentNameById(Long apartmentId);

    /**
     * 根据房间 id 获取房间所属公寓的相关信息（RAG）
     * @param id 房间 id
     * @return 房间所属公寓的相关信息（RAG）
     */
    RagApartmentDetailVo selectRagByRoomId(Long id);
}




