package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.ApartmentFacility;
import com.jxufe.nzy.lease.web.admin.service.ApartmentFacilityService;
import com.jxufe.nzy.lease.web.admin.mapper.ApartmentFacilityMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// 针对表【apartment_facility(公寓&配套关联表)】的数据库操作Service实现
@Service
public class ApartmentFacilityServiceImpl extends ServiceImpl<ApartmentFacilityMapper, ApartmentFacility>
    implements ApartmentFacilityService{

    @Override
    public void removeByApartmentId(Long id) {
        LambdaQueryWrapper<ApartmentFacility> apartmentFacilityWrapper = new LambdaQueryWrapper<>();
        apartmentFacilityWrapper.eq(ApartmentFacility::getApartmentId, id);
        this.remove(apartmentFacilityWrapper);
    }
}




