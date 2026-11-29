package com.jxufe.nzy.lease.web.admin.controller.vector;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.entity.VectorDocument;
import com.jxufe.nzy.lease.web.admin.service.VectorDocumentService;
import com.jxufe.nzy.lease.web.admin.vo.vector.VectorDocumentDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.vector.VectorDocumentItemVo;
import com.jxufe.nzy.lease.web.admin.vo.vector.VectorDocumentQueryVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文档向量管理接口。
 */
@Tag(name = "文档向量管理")
@RestController
@RequestMapping("/admin/vector/document")
public class VectorDocumentController {

    private VectorDocumentService vectorDocumentService;

    @Autowired
    public void setVectorDocumentService(VectorDocumentService vectorDocumentService) {
        this.vectorDocumentService = vectorDocumentService;
    }

    @Operation(summary = "上传文档并创建向量索引")
    @PostMapping("upload")
    public Result<VectorDocumentDetailVo> upload(@RequestParam MultipartFile file,
                                                 @RequestParam(required = false) String documentName) {
        return Result.ok(vectorDocumentService.uploadAndIngest(file, documentName));
    }

    @Operation(summary = "分页查询文档向量列表")
    @GetMapping("page")
    public Result<IPage<VectorDocumentItemVo>> pageDocument(@RequestParam long current,
                                                            @RequestParam long size,
                                                            VectorDocumentQueryVo queryVo) {
        IPage<VectorDocument> page = new Page<>(current, size);
        IPage<VectorDocumentItemVo> ret = vectorDocumentService.pageDocument(page, queryVo);
        return Result.ok(ret);
    }

    @Operation(summary = "获取文档向量详情")
    @GetMapping("detail")
    public Result<VectorDocumentDetailVo> detail(@RequestParam Long id) {
        return Result.ok(vectorDocumentService.getDetailById(id));
    }

    @Operation(summary = "重建文档向量索引")
    @PostMapping("rebuildById")
    public Result<?> rebuildById(@RequestParam Long id) {
        vectorDocumentService.rebuildById(id);
        return Result.ok();
    }

    @Operation(summary = "替换文档文件并重建向量")
    @PostMapping("replaceFile")
    public Result<?> replaceFile(@RequestParam Long id,
                                 @RequestParam MultipartFile file) {
        vectorDocumentService.replaceFile(id, file);
        return Result.ok();
    }

    @Operation(summary = "删除文档向量")
    @DeleteMapping("removeById")
    public Result<?> removeById(@RequestParam Long id) {
        vectorDocumentService.removeByIdWithVector(id);
        return Result.ok();
    }
}
