package com.jxufe.nzy.lease.web.admin.mapper;

import com.jxufe.nzy.lease.model.entity.GraphInfo;
import com.jxufe.nzy.lease.model.enums.ItemType;
import com.jxufe.nzy.lease.web.admin.vo.graph.GraphVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

// 针对表【graph_info(图片信息表)】的数据库操作Mapper
public interface GraphInfoMapper extends BaseMapper<GraphInfo> {

    /**
     * 根据类型和对应 id 查 GraphVo
     * @param itemType 图片类型
     * @param id 对应 id
     * @return GraphVo 的列表
     */
    List<GraphVo> getListByItemTypeAndId(ItemType itemType, Long id);
}




