package com.jxufe.nzy.lease.web.admin.service.impl;

import com.jxufe.nzy.lease.model.entity.FeeKey;
import com.jxufe.nzy.lease.web.admin.mapper.FeeKeyMapper;
import com.jxufe.nzy.lease.web.admin.service.FeeKeyService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.admin.vo.fee.FeeKeyVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

// 针对表【fee_key(杂项费用名称表)】的数据库操作Service实现
@Service
public class FeeKeyServiceImpl extends ServiceImpl<FeeKeyMapper, FeeKey>
    implements FeeKeyService{

    private FeeKeyMapper feeKeyMapper;

    @Autowired
    public void setFeeKeyMapper(FeeKeyMapper feeKeyMapper) {    // 已经用 MapperScan 处理了，不必理会警告
        this.feeKeyMapper = feeKeyMapper;
    }

    @Override
    public List<FeeKeyVo> feeInfoList() {
        return feeKeyMapper.feeInfoList();
    }
}




