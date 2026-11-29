package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.ApartmentLabel;
import com.baomidou.mybatisplus.extension.service.IService;

// 针对表【apartment_label(公寓标签关联表)】的数据库操作Service
public interface ApartmentLabelService extends IService<ApartmentLabel> {

    /**
     * 根据公寓 id 删除公寓标签关系
     * @param id 公寓 id
     */
    void removeByApartmentId(Long id);
}
