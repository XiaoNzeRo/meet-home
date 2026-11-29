package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.RoomInfo;
import com.jxufe.nzy.lease.model.enums.ReleaseStatus;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomItemVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomSubmitVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

// 针对表【room_info(房间信息表)】的数据库操作Service
public interface RoomInfoService extends IService<RoomInfo> {

    /**
     * 保存或更新房间信息
     * @param roomSubmitVo 前端传来的待保存的房间相关信息
     */
    void saveOrUpdateRoomSubmitVo(RoomSubmitVo roomSubmitVo);

    /**
     * 分页查询 RoomItemVo 的信息
     * @param page 分页插件
     * @param queryVo 查询条件
     * @return 查询结果
     */
    IPage<RoomItemVo> pageItem(IPage page, RoomQueryVo queryVo);

    /**
     * 根据 id 获取房间详细信息
     * @param id 房间 id
     * @return 房间详细信息
     */
    RoomDetailVo getDetailById(Long id);

    /**
     * 根据房间 id 删除房间
     * @param id 房间 id
     */
    void removeRoomById(Long id);

    /**
     * 检查房间是否可以发布
     * @param id 房间 id
     */
    void checkCanRelease(Long id);
}
