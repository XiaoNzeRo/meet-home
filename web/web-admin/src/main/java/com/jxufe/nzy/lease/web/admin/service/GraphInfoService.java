package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.GraphInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.enums.ItemType;
import com.jxufe.nzy.lease.web.admin.vo.graph.GraphVo;

import java.util.List;

// 针对表【graph_info(图片信息表)】的数据库操作Service
public interface GraphInfoService extends IService<GraphInfo> {

    /**
     * 根据图片所有者 id 和图片所有者类型删除图片信息
     * @param id 图片所有者 id
     * @param itemType 图片所有者类型（公寓 OR 房间...）
     */
    void removeByItemIdAndItemType(Long id, ItemType itemType);

    /**
     * 根据 GraphVo 列表、（公寓 OR 房间）id 和图片所属对象类型，保存图片信息
     * @param graphVoList GraphVo 列表
     * @param id （公寓 OR 房间）id
     * @param itemType 图片所属对象类型
     */
    void saveBatchByGraphVoListAndItemType(List<GraphVo> graphVoList, Long id, ItemType itemType);
}
