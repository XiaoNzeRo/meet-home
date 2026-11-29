package com.jxufe.nzy.lease.web.admin.vo.vector;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文档向量管理查询条件。
 */
@Data
@Schema(description = "文档向量管理查询条件")
public class VectorDocumentQueryVo {

    @Schema(description = "文档名称（支持模糊匹配）")
    private String documentName;

    @Schema(description = "向量索引状态")
    private Integer status;
}
