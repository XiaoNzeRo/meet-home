package com.jxufe.nzy.lease.ai.service;


import com.jxufe.nzy.lease.model.ai.RagRoomDetailVo;

public interface RoomRagIngestionService {

    /**
     * 将所有房间的相关信息从向量数据库中删除
     */
    void removeAllRoomIndexes();

    /**
     * 根据 roomId 将对应房间的相关信息从向量数据库中删除
     * @param roomId 房间 id
     * @return 返回从删除向量数据库删除的房间总数
     */
    int removeRoomIndexByRoomId(Long roomId);

    /**
     * 根据 roomId 将对应房间的相关信息加入向量数据库中
     * @param roomId 房间 id
     * @return 返回加入到向量数据库的房间总数
     */
    int rebuildRoomIndexByRoomId(Long roomId);

    /**
     * 将数据库中所有已发布且未被删除的房间加入向量数据库中
     * @return 返回加入到向量数据库的房间总数
     */
    int rebuildAllRoomIndex();

    /**
     * 将传入的房间数据加入到向量数据库中
     * @param ragRoomDetailVo 待加入的房间数据
     * @return 返回加入到向量数据库的房间总数
     */
    int rebuildRoomIndex(RagRoomDetailVo ragRoomDetailVo);

}
