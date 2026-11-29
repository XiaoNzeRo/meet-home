package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.model.entity.FeeValue;
import com.jxufe.nzy.lease.web.admin.service.FeeValueService;
import com.jxufe.nzy.lease.web.admin.mapper.FeeValueMapper;
import org.springframework.stereotype.Service;

// 针对表【fee_value(杂项费用值表)】的数据库操作Service实现
@Service
public class FeeValueServiceImpl extends ServiceImpl<FeeValueMapper, FeeValue>
    implements FeeValueService{

}




