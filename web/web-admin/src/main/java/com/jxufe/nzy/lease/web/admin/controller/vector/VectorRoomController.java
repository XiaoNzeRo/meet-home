package com.jxufe.nzy.lease.web.admin.controller.vector;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.web.admin.service.VectorRoomIndexService;
import com.jxufe.nzy.lease.web.admin.vo.vector.RoomVectorItemVo;
import com.jxufe.nzy.lease.web.admin.vo.vector.RoomVectorQueryVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 房间向量管理接口。
 */
@Tag(name = "房间向量管理")
@RestController
@RequestMapping("/admin/vector/room")
public class VectorRoomController {

    private VectorRoomIndexService vectorRoomIndexService;

    @Autowired
    public void setVectorRoomIndexService(VectorRoomIndexService vectorRoomIndexService) {
        this.vectorRoomIndexService = vectorRoomIndexService;
    }

    @Operation(summary = "分页查询房间向量管理列表")
    @GetMapping("page")
    public Result<IPage<RoomVectorItemVo>> pageRoomVector(@RequestParam long current,
                                                          @RequestParam long size,
                                                          RoomVectorQueryVo queryVo) {
        IPage<RoomVectorItemVo> page = new Page<>(current, size);
        IPage<RoomVectorItemVo> ret = vectorRoomIndexService.pageRoomVector(page, queryVo);
        return Result.ok(ret);
    }

    @Operation(summary = "按房间ID重建向量索引")
    @PostMapping("rebuildByRoomId")
    public Result<?> rebuildByRoomId(@RequestParam Long id) {
        vectorRoomIndexService.rebuildByRoomId(id);
        return Result.ok();
    }

    @Operation(summary = "按房间ID删除向量索引")
    @DeleteMapping("removeByRoomId")
    public Result<?> removeByRoomId(@RequestParam Long id) {
        vectorRoomIndexService.removeByRoomId(id);
        return Result.ok();
    }

    @Operation(summary = "删除所有房间向量索引")
    @DeleteMapping("removeAll")
    public Result<?> removeAll() {
        vectorRoomIndexService.removeAll();

        return Result.ok();
    }

    @Operation(summary = "重建全部房间向量索引")
    @PostMapping("rebuildAll")
    public Result<?> rebuildAll() {
        vectorRoomIndexService.rebuildAllRoomIndex();
        return Result.ok();
    }
}
