package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jxufe.nzy.lease.model.enums.VectorDataType;
import com.jxufe.nzy.lease.model.enums.VectorIndexStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 房间向量索引状态表。
 * 仅记录“房间来源”的向量索引状态与元信息，不保存向量本体。
 */
@Schema(description = "房间向量索引状态表")
@TableName(value = "vector_room_index")
@Data
public class VectorRoomIndex extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "房间id（逻辑外键）")
    @TableField(value = "room_id")
    private Long roomId;

    @Schema(description = "向量类型（固定为 ROOM）")
    @TableField(value = "vector_type")
    private VectorDataType vectorType;

    @Schema(description = "向量索引状态")
    @TableField(value = "status")
    private VectorIndexStatus status;

    @Schema(description = "向量分片数量")
    @TableField(value = "chunk_count")
    private Integer chunkCount;

    @Schema(description = "最后索引时间")
    @TableField(value = "last_index_time")
    private LocalDateTime lastIndexTime;

    @Schema(description = "最近一次错误信息")
    @TableField(value = "last_error")
    private String lastError;
}
