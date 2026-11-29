package com.jxufe.nzy.lease.web.app.mapper;

import com.jxufe.nzy.lease.model.entity.AttrValue;
import com.jxufe.nzy.lease.model.ai.RagRoomAttrVo;
import com.jxufe.nzy.lease.web.app.vo.attr.AttrValueVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

// 针对表【attr_value(房间基本属性值表)】的数据库操作Mapper
public interface AttrValueMapper extends BaseMapper<AttrValue> {

    /**
     * 根据房间 id 查询基本属性值
     * @param id 房间 id
     * @return 基本属性值列表
     */
    List<AttrValueVo> selectListByRoomId(Long id);

    /**
     * 根据房间 id 查询基本属性值（RAG）
     * @param id 房间 id
     * @return 基本属性值列表（RAG）
     */
    List<RagRoomAttrVo> selectRagListByRoomId(Long id);
}




