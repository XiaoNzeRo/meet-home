package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.ApartmentFacility;
import com.baomidou.mybatisplus.extension.service.IService;

// 针对表【apartment_facility(公寓&配套关联表)】的数据库操作Service
public interface ApartmentFacilityService extends IService<ApartmentFacility> {

    /**
     * 根据公寓 id 删除公寓配套关系
     * @param id 公寓 id
     */
    void removeByApartmentId(Long id);
}
