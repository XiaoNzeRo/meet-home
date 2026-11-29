package com.jxufe.nzy.lease.web.admin.mapper;

import com.jxufe.nzy.lease.model.entity.FeeKey;
import com.jxufe.nzy.lease.web.admin.vo.fee.FeeKeyVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

// 针对表【fee_key(杂项费用名称表)】的数据库操作Mapper
public interface FeeKeyMapper extends BaseMapper<FeeKey> {

    /**
     * 查询全部杂费名称和杂费值列表
     * @return 全部杂费名称和杂费值列表
     */
    List<FeeKeyVo> feeInfoList();
}




