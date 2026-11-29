package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.ApartmentFeeValue;
import com.jxufe.nzy.lease.web.admin.service.ApartmentFeeValueService;
import com.jxufe.nzy.lease.web.admin.mapper.ApartmentFeeValueMapper;
import org.springframework.stereotype.Service;

// 针对表【apartment_fee_value(公寓&杂费关联表)】的数据库操作Service实现
@Service
public class ApartmentFeeValueServiceImpl extends ServiceImpl<ApartmentFeeValueMapper, ApartmentFeeValue>
    implements ApartmentFeeValueService{

    @Override
    public void removeByApartmentId(Long id) {
        LambdaQueryWrapper<ApartmentFeeValue> apartmentFeeValueWrapper = new LambdaQueryWrapper<>();
        apartmentFeeValueWrapper.eq(ApartmentFeeValue::getApartmentId, id);
        this.remove(apartmentFeeValueWrapper);
    }
}




