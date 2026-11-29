package com.jxufe.nzy.lease.web.admin.mapper;

import com.jxufe.nzy.lease.model.entity.FeeValue;
import com.jxufe.nzy.lease.web.admin.vo.fee.FeeValueVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

// 针对表【fee_value(杂项费用值表)】的数据库操作Mapper
public interface FeeValueMapper extends BaseMapper<FeeValue> {

    /**
     * 根据公寓 id 查询杂费值信息列表
     * @param id 公寓 id
     * @return 杂费值信息列表
     */
    List<FeeValueVo> getListByApartmentId(Long id);
}




