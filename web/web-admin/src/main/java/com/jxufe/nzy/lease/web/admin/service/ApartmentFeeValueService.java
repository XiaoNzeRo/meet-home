package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.ApartmentFeeValue;
import com.baomidou.mybatisplus.extension.service.IService;

// 针对表【apartment_fee_value(公寓&杂费关联表)】的数据库操作Service
public interface ApartmentFeeValueService extends IService<ApartmentFeeValue> {

    /**
     * 根据公寓 id 删除公寓杂费关系
     * @param id 公寓 id
     */
    void removeByApartmentId(Long id);
}
