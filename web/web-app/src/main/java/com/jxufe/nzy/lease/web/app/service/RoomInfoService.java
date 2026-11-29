package com.jxufe.nzy.lease.web.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.RoomInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.web.app.vo.room.RoomDetailVo;
import com.jxufe.nzy.lease.web.app.vo.room.RoomItemVo;
import com.jxufe.nzy.lease.web.app.vo.room.RoomQueryVo;

import java.util.List;

// 针对表【room_info(房间信息表)】的数据库操作Service
public interface RoomInfoService extends IService<RoomInfo> {

    /**
     * 分页查询房间列表
     * @param page 分页条件
     * @param queryVo 查询条件
     * @return 房间列表
     */
    IPage<RoomItemVo> pageRoomItemVo(Page<RoomItemVo> page, RoomQueryVo queryVo);

    /**
     * 根据 id 获取房间的详细信息
     * @param id 房间 id
     * @return 房间详细信息
     */
    RoomDetailVo getDetailById(Long id);

    /**
     * 根据公寓 id 分页查询房间列表
     * @param page 分页条件
     * @param id 公寓 id
     * @return 房间列表
     */
    IPage<RoomItemVo> pageItemByApartmentId(Page<RoomItemVo> page, Long id);

    /**
     * 根据房间 id 列表查询房间卡片信息
     * @param ids 房间 id 列表
     * @return 房间列表
     */
    List<RoomItemVo> listRoomItemVoByIds(List<Long> ids);

}
