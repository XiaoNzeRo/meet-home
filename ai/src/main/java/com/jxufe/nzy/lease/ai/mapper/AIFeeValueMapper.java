package com.jxufe.nzy.lease.ai.mapper;

import com.jxufe.nzy.lease.model.entity.FeeValue;
import com.jxufe.nzy.lease.model.ai.RagRoomFeeVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

// 针对表【fee_value(杂项费用值表)】的数据库操作Mapper
public interface AIFeeValueMapper extends BaseMapper<FeeValue> {

    /**
     * 根据房间 id 查询房间杂项费用信息（RAG）
     * @param id 房间 id
     * @return 杂项费用值表（RAG）
     */
    List<RagRoomFeeVo> selectRagListByRoomId(Long id);
}
