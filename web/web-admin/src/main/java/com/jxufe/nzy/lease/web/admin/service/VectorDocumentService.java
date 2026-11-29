package com.jxufe.nzy.lease.web.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.VectorDocument;
import com.jxufe.nzy.lease.web.admin.vo.vector.VectorDocumentDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.vector.VectorDocumentItemVo;
import com.jxufe.nzy.lease.web.admin.vo.vector.VectorDocumentQueryVo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文档向量索引 Service。
 */
public interface VectorDocumentService extends IService<VectorDocument> {

    /**
     * 分页查询文档向量列表。
     * @param page 分页参数
     * @param queryVo 查询条件
     * @return 分页结果
     */
    IPage<VectorDocumentItemVo> pageDocument(IPage<VectorDocument> page, VectorDocumentQueryVo queryVo);

    /**
     * 获取文档向量详情。
     * @param id 文档记录ID
     * @return 详情
     */
    VectorDocumentDetailVo getDetailById(Long id);

    /**
     * 上传文档并触发向量入库。
     * @param file 文档文件
     * @param documentName 文档名称（可为空，默认使用文件名）
     * @return 文档详情
     */
    VectorDocumentDetailVo uploadAndIngest(MultipartFile file, String documentName);

    /**
     * 替换文档文件并重建向量。
     * @param id 文档记录ID
     * @param file 新文件
     */
    void replaceFile(Long id, MultipartFile file);

    /**
     * 重新生成文档向量（使用当前文件URL）。
     * @param id 文档记录ID
     */
    void rebuildById(Long id);

    /**
     * 删除文档向量及其记录。
     * @param id 文档记录ID
     */
    void removeByIdWithVector(Long id);
}
