package com.jxufe.nzy.lease.common.constant;

/**
 * 向量元数据字段常量。
 * 统一 Qdrant / LangChain4j 的 metadata key，避免前后端/多模块不一致。
 */
public final class VectorMetadataConstant {

    /**
     * 向量类型 key（对应 VectorDataType.code）。
     */
    public static final String VECTOR_TYPE = "vectorType";

    /**
     * 房间 ID key。
     */
    public static final String ROOM_ID = "roomId";

    /**
     * 文档 ID key。
     */
    public static final String DOCUMENT_ID = "documentId";

    /**
     * 文档分片序号 key。
     */
    public static final String CHUNK_INDEX = "chunkIndex";

    private VectorMetadataConstant() {
    }
}
