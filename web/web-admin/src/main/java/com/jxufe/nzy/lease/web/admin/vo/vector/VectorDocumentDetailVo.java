package com.jxufe.nzy.lease.web.admin.vo.vector;

import com.jxufe.nzy.lease.model.enums.VectorDataType;
import com.jxufe.nzy.lease.model.enums.VectorIndexStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档向量管理详情 VO。
 */
@Data
@Schema(description = "文档向量管理详情")
public class VectorDocumentDetailVo {

    @Schema(description = "文档记录id")
    private Long id;

    @Schema(description = "向量类型")
    private VectorDataType vectorType;

    @Schema(description = "文档名称")
    private String documentName;

    @Schema(description = "文件原始名称")
    private String fileName;

    @Schema(description = "文件访问 URL")
    private String fileUrl;

    @Schema(description = "文件类型")
    private String fileType;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "文件内容哈希（SHA-256）")
    private String fileHash;

    @Schema(description = "向量索引状态")
    private VectorIndexStatus status;

    @Schema(description = "向量分片数量")
    private Integer chunkCount;

    @Schema(description = "最后索引时间")
    private LocalDateTime lastIndexTime;

    @Schema(description = "最近一次错误信息")
    private String lastError;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
