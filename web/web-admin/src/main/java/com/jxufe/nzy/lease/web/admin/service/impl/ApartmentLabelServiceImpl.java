package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.ApartmentLabel;
import com.jxufe.nzy.lease.web.admin.service.ApartmentLabelService;
import com.jxufe.nzy.lease.web.admin.mapper.ApartmentLabelMapper;
import org.springframework.stereotype.Service;

// 针对表【apartment_label(公寓标签关联表)】的数据库操作Service实现
@Service
public class ApartmentLabelServiceImpl extends ServiceImpl<ApartmentLabelMapper, ApartmentLabel>
    implements ApartmentLabelService{

    @Override
    public void removeByApartmentId(Long id) {
        LambdaQueryWrapper<ApartmentLabel> apartmentLabelWrapper = new LambdaQueryWrapper<>();
        apartmentLabelWrapper.eq(ApartmentLabel::getApartmentId, id);
        this.remove(apartmentLabelWrapper);
    }
}




