package com.jxufe.nzy.lease.web.app.service;

import com.jxufe.nzy.lease.model.entity.ApartmentInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.web.app.vo.apartment.ApartmentDetailVo;
import com.jxufe.nzy.lease.web.app.vo.apartment.ApartmentItemVo;

// 针对表【apartment_info(公寓信息表)】的数据库操作Service
public interface ApartmentInfoService extends IService<ApartmentInfo> {
    /**
     * 根据公寓 id 查询 ApartmentItemVo 信息
     * @param apartmentId 公寓 id
     * @return 对应 ApartmentItemVo
     */
    ApartmentItemVo selectApartmentItemVoById(Long apartmentId);

    /**
     * 根据公寓 id 查询 ApartmentDetailVo 信息
     * @param id 公寓 id
     * @return 对应 ApartmentDetailVo
     */
    ApartmentDetailVo getDetailById(Long id);
}
