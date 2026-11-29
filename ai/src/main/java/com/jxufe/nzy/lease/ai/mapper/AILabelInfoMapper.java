package com.jxufe.nzy.lease.ai.mapper;

import com.jxufe.nzy.lease.model.entity.LabelInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.ai.RagRoomLabelVo;

import java.util.List;

// 针对表【label_info(标签信息表)】的数据库操作Mapper
public interface AILabelInfoMapper extends BaseMapper<LabelInfo> {

    /**
     * 根据房间 id 查询标签信息（RAG）
     * @param id 房间 id
     * @return 标签信息（RAG）
     */
    List<RagRoomLabelVo> selectRagListByRoomId(Long id);
}
