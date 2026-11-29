package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.ai.service.AIRoomInfoService;
import com.jxufe.nzy.lease.ai.service.RoomRagIngestionService;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.RoomInfo;
import com.jxufe.nzy.lease.model.entity.VectorRoomIndex;
import com.jxufe.nzy.lease.model.enums.ReleaseStatus;
import com.jxufe.nzy.lease.model.enums.VectorDataType;
import com.jxufe.nzy.lease.model.enums.VectorIndexStatus;
import com.jxufe.nzy.lease.web.admin.mapper.VectorRoomIndexMapper;
import com.jxufe.nzy.lease.web.admin.service.RoomInfoService;
import com.jxufe.nzy.lease.web.admin.service.VectorRoomIndexService;
import com.jxufe.nzy.lease.web.admin.vo.vector.RoomVectorItemVo;
import com.jxufe.nzy.lease.web.admin.vo.vector.RoomVectorQueryVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 房间向量索引状态 Service 实现。
 */
@Service
public class VectorRoomIndexServiceImpl extends ServiceImpl<VectorRoomIndexMapper, VectorRoomIndex>
        implements VectorRoomIndexService {

    private VectorRoomIndexMapper vectorRoomIndexMapper;

    private RoomRagIngestionService roomRagIngestionService;

    private RoomInfoService roomInfoService;

    private AIRoomInfoService aiRoomInfoService;

    @Autowired
    public void setVectorRoomIndexMapper(VectorRoomIndexMapper vectorRoomIndexMapper) {
        this.vectorRoomIndexMapper = vectorRoomIndexMapper;
    }

    @Autowired
    public void setRoomRagIngestionService(RoomRagIngestionService roomRagIngestionService) {
        this.roomRagIngestionService = roomRagIngestionService;
    }

    @Autowired
    public void setRoomInfoService(RoomInfoService roomInfoService) {
        this.roomInfoService = roomInfoService;
    }

    @Autowired
    public void setAiRoomInfoService(AIRoomInfoService aiRoomInfoService) {
        this.aiRoomInfoService = aiRoomInfoService;
    }

    @Override
    public IPage<RoomVectorItemVo> pageRoomVector(IPage<?> page, RoomVectorQueryVo queryVo) {
        return vectorRoomIndexMapper.pageRoomVector(page, queryVo);
    }

    @Override
    public void rebuildByRoomId(Long roomId) {
        // 1. 校验房间是否存在（避免向量服务内部空指针）
        RoomInfo roomInfo = roomInfoService.getById(roomId);
        if (roomInfo == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "房间不存在");
        }

        // 2. 获取或创建索引记录，先标记为处理中
        VectorRoomIndex index = getOrCreateIndex(roomId);
        updateIndexStatus(index, VectorIndexStatus.PROCESSING,
                null, 0, null);

        // 3. 未发布房间不生成向量，直接回退为“未生成”
        if (ReleaseStatus.NOT_RELEASED.equals(roomInfo.getIsRelease())) {
            updateIndexStatus(index, VectorIndexStatus.NOT_INDEXED,
                    null, 0, "房间未发布，未生成向量");
            return;
        }

        try {
            // 4. 执行向量重建（内部会先删除旧向量）
            int count = roomRagIngestionService.rebuildRoomIndexByRoomId(roomId);
            if (count > 0) {
                updateIndexStatus(index, VectorIndexStatus.SUCCESS,
                        LocalDateTime.now(), 1, null);
            } else {
                updateIndexStatus(index, VectorIndexStatus.NOT_INDEXED,
                        null, 0, "房间未发布或已删除，未生成向量");
            }
        } catch (Exception e) {
            // 5. 捕获异常并记录错误信息，便于前端展示
            updateIndexStatus(index, VectorIndexStatus.FAILED,
                    null, 0, e.getMessage());
        }
    }

    @Override
    public void removeByRoomId(Long roomId) {
        // 1. 删除向量库内的房间向量（允许房间已删除的情况）
        roomRagIngestionService.removeRoomIndexByRoomId(roomId);

        // 2. 同步索引状态为“未生成”，并清理索引相关字段
        VectorRoomIndex index = getIndexByRoomId(roomId);
        if (index != null) {
            updateIndexStatus(index, VectorIndexStatus.NOT_INDEXED, null, 0, null);
        }
    }

    @Override
    public void rebuildAllRoomIndex() {
        // 1. 只取已发布房间，避免无效向量写入
        List<Long> roomIds = aiRoomInfoService.selectRoomIds();
        for (Long roomId : roomIds) {
            rebuildByRoomId(roomId);
        }
    }

    @Override
    public void removeAll() {
        // 1. 先清空向量库中的房间向量数据，避免状态与实际不一致
        roomRagIngestionService.removeAllRoomIndexes();

        // 2. 再批量重置索引状态，确保 vector_room_index 与向量库一致
        LambdaUpdateWrapper<VectorRoomIndex> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(VectorRoomIndex::getVectorType, VectorDataType.ROOM)
                .set(VectorRoomIndex::getStatus, VectorIndexStatus.NOT_INDEXED)
                .set(VectorRoomIndex::getChunkCount, 0)
                .set(VectorRoomIndex::getLastIndexTime, null)
                .set(VectorRoomIndex::getLastError, null);
        this.update(updateWrapper);
    }

    /**
     * 根据 roomId 查询索引记录。
     * @param roomId 房间 ID
     * @return 索引记录（可能为空）
     */
    private VectorRoomIndex getIndexByRoomId(Long roomId) {
        LambdaQueryWrapper<VectorRoomIndex> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VectorRoomIndex::getRoomId, roomId);

        return this.getOne(wrapper, false);
    }

    /**
     * 获取索引记录，不存在则创建基础记录。
     * @param roomId 房间ID
     * @return 索引记录
     */
    private VectorRoomIndex getOrCreateIndex(Long roomId) {
        VectorRoomIndex index = getIndexByRoomId(roomId);
        if (index != null) {
            return index;
        }

        VectorRoomIndex newIndex = new VectorRoomIndex();
        newIndex.setRoomId(roomId);
        newIndex.setVectorType(VectorDataType.ROOM);
        newIndex.setStatus(VectorIndexStatus.NOT_INDEXED);
        newIndex.setChunkCount(0);
        return newIndex;
    }

    /**
     * 统一更新索引状态字段，保证入库一致性。
     * @param index 索引记录
     * @param status 状态
     * @param lastIndexTime 最后索引时间
     * @param chunkCount 分片数量
     * @param lastError 错误信息
     */
    private void updateIndexStatus(VectorRoomIndex index,
                                   VectorIndexStatus status,
                                   LocalDateTime lastIndexTime,
                                   Integer chunkCount,
                                   String lastError) {
        // 确保向量类型不为空，避免历史数据缺失
        if (index.getVectorType() == null) {
            index.setVectorType(VectorDataType.ROOM);
        }
        index.setStatus(status);
        index.setLastIndexTime(lastIndexTime);
        index.setChunkCount(chunkCount);
        index.setLastError(lastError);

        if (index.getId() == null) {
            this.save(index);
        } else {
            this.updateById(index);
        }
    }
}
