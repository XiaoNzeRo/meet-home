package com.jxufe.nzy.lease.web.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.VectorRoomIndex;
import com.jxufe.nzy.lease.web.admin.vo.vector.RoomVectorItemVo;
import com.jxufe.nzy.lease.web.admin.vo.vector.RoomVectorQueryVo;

/**
 * 房间向量索引状态 Service。
 */
public interface VectorRoomIndexService extends IService<VectorRoomIndex> {

    /**
     * 分页查询房间向量管理列表。
     * @param page 分页参数
     * @param queryVo 查询条件
     * @return 分页结果
     */
    IPage<RoomVectorItemVo> pageRoomVector(IPage<?> page, RoomVectorQueryVo queryVo);

    /**
     * 按房间ID重建向量索引。
     * @param roomId 房间ID
     */
    void rebuildByRoomId(Long roomId);

    /**
     * 按房间ID删除向量索引。
     * @param roomId 房间ID
     */
    void removeByRoomId(Long roomId);

    /**
     * 重建全部房间向量索引。
     */
    void rebuildAllRoomIndex();

    /**
     * 删除全部房间向量索引。
     */
    void removeAll();
}
