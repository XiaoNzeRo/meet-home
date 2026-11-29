package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jxufe.nzy.lease.model.enums.VectorDataType;
import com.jxufe.nzy.lease.model.enums.VectorIndexStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档向量索引表。
 * 记录上传文档的元信息与索引状态，不保存向量本体。
 */
@Schema(description = "文档向量索引表")
@TableName(value = "vector_document")
@Data
public class VectorDocument extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "向量类型（固定为 DOCUMENT）")
    @TableField(value = "vector_type")
    private VectorDataType vectorType;

    @Schema(description = "文档名称")
    @TableField(value = "document_name")
    private String documentName;

    @Schema(description = "文件原始名称")
    @TableField(value = "file_name")
    private String fileName;

    @Schema(description = "文件访问 URL")
    @TableField(value = "file_url")
    private String fileUrl;

    @Schema(description = "文件类型（扩展名或 MIME）")
    @TableField(value = "file_type")
    private String fileType;

    @Schema(description = "文件大小（字节）")
    @TableField(value = "file_size")
    private Long fileSize;

    @Schema(description = "文件内容哈希（SHA-256）")
    @TableField(value = "file_hash")
    private String fileHash;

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
