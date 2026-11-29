package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.constant.VectorMetadataConstant;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.VectorDocument;
import com.jxufe.nzy.lease.model.enums.VectorDataType;
import com.jxufe.nzy.lease.model.enums.VectorIndexStatus;
import com.jxufe.nzy.lease.web.admin.mapper.VectorDocumentMapper;
import com.jxufe.nzy.lease.web.admin.service.FileService;
import com.jxufe.nzy.lease.web.admin.service.VectorDocumentService;
import com.jxufe.nzy.lease.web.admin.vo.vector.VectorDocumentDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.vector.VectorDocumentItemVo;
import com.jxufe.nzy.lease.web.admin.vo.vector.VectorDocumentQueryVo;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.MetadataFilterBuilder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 文档向量索引 Service 实现。
 */
@Service
public class VectorDocumentServiceImpl extends ServiceImpl<VectorDocumentMapper, VectorDocument>
        implements VectorDocumentService {

    /**
     * 单个分片最大长度（字符数）。
     */
    private static final int MAX_CHUNK_SIZE = 600;

    /**
     * 分片之间的重叠长度，提升语义连续性。
     */
    private static final int CHUNK_OVERLAP = 60;

    private VectorDocumentMapper vectorDocumentMapper;

    private FileService fileService;

    private EmbeddingModel embeddingModel;

    private EmbeddingStore<TextSegment> embeddingStore;

    @Autowired
    public void setVectorDocumentMapper(VectorDocumentMapper vectorDocumentMapper) {
        this.vectorDocumentMapper = vectorDocumentMapper;
    }

    @Autowired
    public void setFileService(FileService fileService) {
        this.fileService = fileService;
    }

    @Autowired
    public void setEmbeddingModel(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Autowired
    public void setEmbeddingStore(EmbeddingStore<TextSegment> embeddingStore) {
        this.embeddingStore = embeddingStore;
    }

    @Override
    public IPage<VectorDocumentItemVo> pageDocument(IPage<VectorDocument> page, VectorDocumentQueryVo queryVo) {
        LambdaQueryWrapper<VectorDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(queryVo.getDocumentName() != null && !queryVo.getDocumentName().isEmpty(),
                VectorDocument::getDocumentName, queryVo.getDocumentName());
        // status 为枚举字段，这里使用列名 + Integer 过滤，避免类型不匹配
        wrapper.eq(queryVo.getStatus() != null, VectorDocument::getStatus, queryVo.getStatus());
        wrapper.orderByDesc(VectorDocument::getUpdateTime);

        IPage<VectorDocument> entityPage = this.page(page, wrapper);
        Page<VectorDocumentItemVo> voPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(),
                entityPage.getTotal());
        List<VectorDocumentItemVo> items = entityPage.getRecords().stream()
                .map(this::buildItemVo)
                .collect(Collectors.toList());
        voPage.setRecords(items);

        return voPage;
    }

    @Override
    public VectorDocumentDetailVo getDetailById(Long id) {
        VectorDocument entity = vectorDocumentMapper.selectById(id);
        if (entity == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "文档不存在");
        }
        return buildDetailVo(entity);
    }

    @Override
    public VectorDocumentDetailVo uploadAndIngest(MultipartFile file, String documentName) {
        // 1. 校验文件类型（仅允许 md/txt）
        String originalName = validateAndGetFileName(file);
        String fileType = getFileExtension(originalName);

        try {
            // 2. 读取文件内容，便于后续计算 hash 与切分
            byte[] fileBytes = file.getBytes();
            String content = new String(fileBytes, StandardCharsets.UTF_8);

            // 3. 上传文件至 MinIO，获取访问 URL
            String fileUrl = fileService.upload(file);

            // 4. 初始化文档记录（状态设为处理中）
            VectorDocument document = new VectorDocument();
            document.setVectorType(VectorDataType.DOCUMENT);
            document.setDocumentName(resolveDocumentName(documentName, originalName));
            document.setFileName(originalName);
            document.setFileUrl(fileUrl);
            document.setFileType(fileType);
            document.setFileSize(file.getSize());
            document.setFileHash(sha256Hex(fileBytes));
            document.setStatus(VectorIndexStatus.PROCESSING);
            document.setChunkCount(0);
            document.setLastIndexTime(null);
            document.setLastError(null);
            this.save(document);

            // 5. 异步触发向量入库，避免阻塞上传接口
            startIngestionAsync(document.getId(), content);

            return buildDetailVo(document);
        } catch (Exception e) {
            throw new LeaseException(ResultCodeEnum.SERVICE_ERROR.getCode(), "文档上传失败：" + e.getMessage());
        }
    }

    @Override
    public void replaceFile(Long id, MultipartFile file) {
        VectorDocument document = vectorDocumentMapper.selectById(id);
        if (document == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "文档不存在");
        }

        // 1. 校验文件类型
        String originalName = validateAndGetFileName(file);
        String fileType = getFileExtension(originalName);

        try {
            byte[] fileBytes = file.getBytes();
            String content = new String(fileBytes, StandardCharsets.UTF_8);

            // 2. 上传新文件，更新文件元信息
            String fileUrl = fileService.upload(file);
            document.setFileName(originalName);
            document.setFileUrl(fileUrl);
            document.setFileType(fileType);
            document.setFileSize(file.getSize());
            document.setFileHash(sha256Hex(fileBytes));
            document.setStatus(VectorIndexStatus.PROCESSING);
            document.setChunkCount(0);
            document.setLastIndexTime(null);
            document.setLastError(null);
            this.updateById(document);

            // 3. 异步重建向量
            startIngestionAsync(document.getId(), content);
        } catch (Exception e) {
            throw new LeaseException(ResultCodeEnum.SERVICE_ERROR.getCode(),
                    "文档替换失败：" + e.getMessage());
        }
    }

    @Override
    public void rebuildById(Long id) {
        VectorDocument document = vectorDocumentMapper.selectById(id);
        if (document == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "文档不存在");
        }

        // 1. 更新为处理中状态
        document.setStatus(VectorIndexStatus.PROCESSING);
        document.setChunkCount(0);
        document.setLastIndexTime(null);
        document.setLastError(null);
        this.updateById(document);

        // 2. 读取远程文件内容后异步重建
        String content = readContentFromUrl(document.getFileUrl());
        startIngestionAsync(document.getId(), content);
    }

    @Override
    public void removeByIdWithVector(Long id) {
        VectorDocument document = vectorDocumentMapper.selectById(id);
        if (document == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "文档不存在");
        }

        // 1. 删除向量数据库中的文档向量
        embeddingStore.removeAll(MetadataFilterBuilder
                .metadataKey(VectorMetadataConstant.DOCUMENT_ID)
                .isEqualTo(id.toString()));

        // 2. 逻辑删除文档记录
        this.removeById(id);
    }

    /**
     * 异步启动向量入库任务。
     * @param documentId 文档ID
     * @param content 文档内容
     */
    private void startIngestionAsync(Long documentId, String content) {
        CompletableFuture.runAsync(() -> {
            try {
                int chunkCount = ingestContent(documentId, content);
                updateDocumentStatus(documentId, VectorIndexStatus.SUCCESS, chunkCount, null);
            } catch (Exception e) {
                updateDocumentStatus(documentId, VectorIndexStatus.FAILED, 0, e.getMessage());
            }
        });
    }

    /**
     * 将文档内容切分并写入向量库。
     * @param documentId 文档ID
     * @param content 文档内容
     * @return 分片数量
     */
    private int ingestContent(Long documentId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "文档内容为空");
        }

        // 1. 先清理历史向量，避免重复
        embeddingStore.removeAll(MetadataFilterBuilder
                .metadataKey(VectorMetadataConstant.DOCUMENT_ID)
                .isEqualTo(documentId.toString()));

        // 2. 内容切分为多个分片
        List<String> chunks = splitContent(content);
        if (chunks.isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "文档内容为空");
        }

        // 3. 逐分片写入向量库，并记录 metadata
        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            TextSegment segment = TextSegment.from(chunk, Metadata.from(
                    java.util.Map.of(
                            VectorMetadataConstant.VECTOR_TYPE, String.valueOf(VectorDataType.DOCUMENT.getCode()),
                            VectorMetadataConstant.DOCUMENT_ID, documentId.toString(),
                            VectorMetadataConstant.CHUNK_INDEX, String.valueOf(i)
                    )
            ));
            Embedding embedding = embeddingModel.embed(chunk).content();
            embeddingStore.add(embedding, segment);
        }

        return chunks.size();
    }

    /**
     * 更新文档索引状态。
     * @param documentId 文档ID
     * @param status 状态
     * @param chunkCount 分片数量
     * @param lastError 错误信息
     */
    private void updateDocumentStatus(Long documentId,
                                      VectorIndexStatus status,
                                      int chunkCount,
                                      String lastError) {
        VectorDocument update = new VectorDocument();
        update.setId(documentId);
        update.setStatus(status);
        update.setChunkCount(chunkCount);
        update.setLastError(lastError);
        update.setLastIndexTime(status == VectorIndexStatus.SUCCESS ? LocalDateTime.now() : null);
        this.updateById(update);
    }

    /**
     * 读取远程 URL 内容，按 UTF-8 解析。
     * @param url 远程文件地址
     * @return 文本内容
     */
    private String readContentFromUrl(String url) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new URL(url).openStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            throw new LeaseException(ResultCodeEnum.SERVICE_ERROR.getCode(), "读取文档失败：" + e.getMessage());
        }
    }

    /**
     * 仅允许 md/txt 文件，避免二进制文件入库。
     * @param file 上传文件
     * @return 原始文件名
     */
    private String validateAndGetFileName(MultipartFile file) {
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "文件名不能为空");
        }
        String ext = getFileExtension(originalName);
        if (!"md".equals(ext) && !"txt".equals(ext)) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "仅支持 md/txt 文档上传");
        }
        return originalName;
    }

    /**
     * 获取文件扩展名。
     * @param fileName 文件名
     * @return 小写扩展名（不含 "."）
     */
    private String getFileExtension(String fileName) {
        int index = fileName.lastIndexOf('.');
        String ext = index >= 0 ? fileName.substring(index + 1) : "";
        return ext.toLowerCase(Locale.ROOT);
    }

    /**
     * 解析文档展示名称。
     * @param documentName 用户输入名称
     * @param originalName 文件原始名称
     * @return 最终展示名称
     */
    private String resolveDocumentName(String documentName, String originalName) {
        if (documentName != null && !documentName.trim().isEmpty()) {
            return documentName.trim();
        }
        return originalName;
    }

    /**
     * 将内容切分为多个语义片段，便于向量检索。
     * @param content 原始文本
     * @return 切分后的片段列表
     */
    private List<String> splitContent(String content) {
        String normalized = content.replace("\r\n", "\n").replace("\r", "\n").trim();
        if (normalized.isEmpty()) {
            return new ArrayList<>();
        }

        // 先按空行分段，尽量保持段落语义
        String[] paragraphs = normalized.split("\\n\\s*\\n");
        List<String> chunks = new ArrayList<>();
        for (String paragraph : paragraphs) {
            String text = paragraph.trim();
            if (text.isEmpty()) {
                continue;
            }
            chunks.addAll(splitByLength(text));
        }

        return chunks;
    }

    /**
     * 将长文本按固定长度切分，并保留重叠片段。
     * @param text 原始文本
     * @return 切分片段列表
     */
    private List<String> splitByLength(String text) {
        List<String> result = new ArrayList<>();
        if (text.length() <= MAX_CHUNK_SIZE) {
            result.add(text);
            return result;
        }

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + MAX_CHUNK_SIZE, text.length());
            result.add(text.substring(start, end));
            if (end >= text.length()) {
                break;
            }
            start = Math.max(0, end - CHUNK_OVERLAP);
        }

        return result;
    }

    /**
     * 计算 SHA-256 哈希并转为十六进制字符串。
     * @param bytes 文件字节
     * @return hex 字符串
     */
    private String sha256Hex(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(bytes);
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(b & 0xff);
                if (hex.length() == 1) {
                    sb.append('0');
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (Exception e) {
            throw new LeaseException(ResultCodeEnum.SERVICE_ERROR.getCode(),
                    "计算文件哈希失败：" + e.getMessage());
        }
    }

    /**
     * 构建列表 VO。
     * @param entity 文档实体
     * @return 列表 VO
     */
    private VectorDocumentItemVo buildItemVo(VectorDocument entity) {
        VectorDocumentItemVo vo = new VectorDocumentItemVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    /**
     * 构建详情 VO。
     * @param entity 文档实体
     * @return 详情 VO
     */
    private VectorDocumentDetailVo buildDetailVo(VectorDocument entity) {
        VectorDocumentDetailVo vo = new VectorDocumentDetailVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
