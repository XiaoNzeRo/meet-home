package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.FacilityInfo;
import com.jxufe.nzy.lease.web.admin.service.FacilityInfoService;
import com.jxufe.nzy.lease.web.admin.mapper.FacilityInfoMapper;
import org.springframework.stereotype.Service;

// 针对表【facility_info(配套信息表)】的数据库操作Service实现
@Service
public class FacilityInfoServiceImpl extends ServiceImpl<FacilityInfoMapper, FacilityInfo>
    implements FacilityInfoService{

}




