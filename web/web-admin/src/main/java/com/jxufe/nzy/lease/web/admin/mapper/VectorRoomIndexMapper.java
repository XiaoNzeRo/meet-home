package com.jxufe.nzy.lease.web.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxufe.nzy.lease.model.entity.VectorRoomIndex;
import com.jxufe.nzy.lease.web.admin.vo.vector.RoomVectorItemVo;
import com.jxufe.nzy.lease.web.admin.vo.vector.RoomVectorQueryVo;

/**
 * 房间向量索引状态 Mapper。
 */
public interface VectorRoomIndexMapper extends BaseMapper<VectorRoomIndex> {

    /**
     * 分页查询房间向量管理列表（房间信息 + 向量状态）。
     * @param page 分页参数
     * @param queryVo 查询条件
     * @return 分页结果
     */
    IPage<RoomVectorItemVo> pageRoomVector(IPage<?> page, RoomVectorQueryVo queryVo);
}
