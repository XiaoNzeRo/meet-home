package com.jxufe.nzy.lease.web.admin.mapper;

import com.jxufe.nzy.lease.model.entity.RoomAttrValue;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.web.admin.vo.attr.AttrValueVo;

import java.util.List;

// 针对表【room_attr_value(房间&基本属性值关联表)】的数据库操作Mapper
public interface RoomAttrValueMapper extends BaseMapper<RoomAttrValue> {

    /**
     * 根据房间 id 查询 AttrValueVo 列表
     * @param id 房间 id
     * @return AttrValueVo 列表
     */
    List<AttrValueVo> getListById(Long id);
}




