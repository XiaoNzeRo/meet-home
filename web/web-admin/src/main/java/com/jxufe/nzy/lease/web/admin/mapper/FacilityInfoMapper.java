package com.jxufe.nzy.lease.web.admin.mapper;

import com.jxufe.nzy.lease.model.entity.FacilityInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

// 针对表【facility_info(配套信息表)】的数据库操作Mapper
public interface FacilityInfoMapper extends BaseMapper<FacilityInfo> {

    /**
     * 根据公寓 id 查询配套信息
     * @param id 公寓 id
     * @return 配套信息
     */
    List<FacilityInfo> getListByApartmentId(Long id);

    /**
     * 根据房间 id 查询配套信息
     * @param id 房间 id
     * @return 配套信息
     */
    List<FacilityInfo> getListByRoomId(Long id);
}




