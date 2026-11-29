package com.jxufe.nzy.lease.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.ai.RagRoomDetailVo;
import com.jxufe.nzy.lease.model.entity.RoomInfo;

import java.util.List;

public interface AIRoomInfoService extends IService<RoomInfo> {


    /**
     * 根据id获取房间的详细信息（RAG）
     * @param id 房间 id
     * @return 房间详细信息（RAG）
     */
    RagRoomDetailVo selectRagDetailByRoomId(Long id);

    /**
     * 查询所有已发布的房间 id
     * @return 所有房间 id 列表
     */
    List<Long> selectRoomIds();

    /**
     * 获取所有房间的详细信息（RAG）
     * @return 所有房间详细信息列表（RAG）
     */
    List<RagRoomDetailVo> selectAllRagDetail();

}
