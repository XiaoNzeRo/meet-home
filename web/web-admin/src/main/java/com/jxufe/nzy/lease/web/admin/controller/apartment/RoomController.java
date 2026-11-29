package com.jxufe.nzy.lease.web.admin.controller.apartment;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.constant.RedisConstant;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.entity.RoomInfo;
import com.jxufe.nzy.lease.model.enums.ReleaseStatus;
import com.jxufe.nzy.lease.web.admin.service.VectorRoomIndexService;
import com.jxufe.nzy.lease.web.admin.mapper.LeaseTermMapper;
import com.jxufe.nzy.lease.web.admin.mapper.PaymentTypeMapper;
import com.jxufe.nzy.lease.web.admin.service.RoomInfoService;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomAgreementOptionsVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomItemVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomSubmitVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Tag(name = "房间信息管理")
@RestController
@RequestMapping("/admin/room")
public class RoomController {

    private RoomInfoService roomInfoService;

    private VectorRoomIndexService vectorRoomIndexService;

    private RedisTemplate<String, Object> redisTemplate;

    private PaymentTypeMapper paymentTypeMapper;

    private LeaseTermMapper leaseTermMapper;

    @Autowired
    public void setRoomInfoService(RoomInfoService roomInfoService) {
        this.roomInfoService = roomInfoService;
    }

    @Autowired
    public void setVectorRoomIndexService(VectorRoomIndexService vectorRoomIndexService) {
        this.vectorRoomIndexService = vectorRoomIndexService;
    }

    @Autowired
    public void setRedisTemplate(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Autowired
    public void setPaymentTypeMapper(PaymentTypeMapper paymentTypeMapper) {
        this.paymentTypeMapper = paymentTypeMapper;
    }

    @Autowired
    public void setLeaseTermMapper(LeaseTermMapper leaseTermMapper) {
        this.leaseTermMapper = leaseTermMapper;
    }

    @Operation(summary = "保存或更新房间信息")
    @PostMapping("saveOrUpdate")
    public Result<?> saveOrUpdate(@RequestBody RoomSubmitVo roomSubmitVo) {
        // 保存或更新房间信息
        roomInfoService.saveOrUpdateRoomSubmitVo(roomSubmitVo);

        // 更新向量索引状态与向量库（统一由向量管理模块接管）
        vectorRoomIndexService.rebuildByRoomId(roomSubmitVo.getId());

        return Result.ok();
    }

    @Operation(summary = "根据条件分页查询房间列表")
    @GetMapping("pageItem")
    public Result<IPage<RoomItemVo>> pageItem(@RequestParam long current,
                                              @RequestParam long size,
                                              RoomQueryVo queryVo) {
        IPage<RoomItemVo> page = new Page<>(current, size);
        IPage<RoomItemVo> ret = roomInfoService.pageItem(page, queryVo);

        return Result.ok(ret);
    }

    @Operation(summary = "根据id获取房间详细信息")
    @GetMapping("getDetailById")
    public Result<RoomDetailVo> getDetailById(@RequestParam Long id) {
        RoomDetailVo ret = roomInfoService.getDetailById(id);

        return Result.ok(ret);
    }

    @Operation(summary = "根据id删除房间信息")
    @DeleteMapping("removeById")
    public Result<?> removeById(@RequestParam Long id) {
        // 从数据库中删除
        roomInfoService.removeRoomById(id);

        // 从向量数据库中删除并同步索引状态
        vectorRoomIndexService.removeByRoomId(id);

        return Result.ok();
    }

    @Operation(summary = "根据 id 修改房间发布状态")
    @PostMapping("updateReleaseStatusById")
    public Result<?> updateReleaseStatusById(Long id, ReleaseStatus status) {
        if (status.equals(ReleaseStatus.RELEASED)) {
            roomInfoService.checkCanRelease(id);
        }

        LambdaUpdateWrapper<RoomInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RoomInfo::getId, id)
                .set(RoomInfo::getIsRelease, status);

        roomInfoService.update(wrapper);

        // 按照发布状态更新向量索引状态与向量库
        if (status.equals(ReleaseStatus.RELEASED)) {
            vectorRoomIndexService.rebuildByRoomId(id);
        } else {
            vectorRoomIndexService.removeByRoomId(id);
        }

        // 删除缓存
        String key = RedisConstant.APP_ROOM_PREFIX + id;
        redisTemplate.delete(key);

        return Result.ok();
    }

    @GetMapping("listBasicByApartmentId")
    @Operation(summary = "根据公寓 id 查询房间列表")
    public Result<List<RoomInfo>> listBasicByApartmentId(Long id) {
        LambdaQueryWrapper<RoomInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomInfo::getApartmentId, id)
                .eq(RoomInfo::getIsRelease, ReleaseStatus.RELEASED);

        List<RoomInfo> list = roomInfoService.list(wrapper);

        return Result.ok(list);
    }

    @GetMapping("agreementOptionsByRoomId")
    @Operation(summary = "根据房间id查询租约可选项（支付方式、可选租期）")
    public Result<RoomAgreementOptionsVo> agreementOptionsByRoomId(@RequestParam Long id) {
        RoomAgreementOptionsVo vo = new RoomAgreementOptionsVo();
        vo.setPaymentTypeList(paymentTypeMapper.getListByRoomId(id));
        vo.setLeaseTermList(leaseTermMapper.getListByRoomId(id));
        return Result.ok(vo);
    }

}

