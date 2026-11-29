package com.jxufe.nzy.lease.web.app.mapper;

import com.jxufe.nzy.lease.model.entity.GraphInfo;
import com.jxufe.nzy.lease.model.enums.ItemType;
import com.jxufe.nzy.lease.web.app.vo.graph.GraphVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

// 针对表【graph_info(图片信息表)】的数据库操作Mapper
public interface GraphInfoMapper extends BaseMapper<GraphInfo> {

    /**
     * 根据类型和房间 id 查询 GraphVo
     * @param type 类型
     * @param id 房间 id
     * @return GraphVo
     */
    List<GraphVo> selectListByItemTypeAndId(ItemType type, Long id);
}




