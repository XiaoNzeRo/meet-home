package com.jxufe.nzy.lease.web.app.mapper;

import com.jxufe.nzy.lease.model.entity.RoomInfo;
import com.jxufe.nzy.lease.web.app.vo.room.RoomItemVo;
import com.jxufe.nzy.lease.web.app.vo.room.RoomQueryVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

// 针对表【room_info(房间信息表)】的数据库操作Mapper
public interface RoomInfoMapper extends BaseMapper<RoomInfo> {

    /**
     * 分页查询房间列表
     * @param page 分页条件
     * @param queryVo 查询条件
     * @return 房间列表
     */
    IPage<RoomItemVo> pageRoomItemVo(Page<RoomItemVo> page, RoomQueryVo queryVo);

    /**
     * 根据公寓 id 分页查询 RoomItemVo 信息
     * @param page 分页条件
     * @param id 公寓 id
     * @return 对应 RoomItemVo
     */
    IPage<RoomItemVo> pageItemByApartmentId(Page<RoomItemVo> page, Long id);

    /**
     * 根据公寓 id 查询最小租金
     * @param apartmentId 公寓id
     * @return 最小租金
     */
    BigDecimal selectMinRentByApartmentId(Long apartmentId);

    /**
     * 根据公寓 id 查询房间号
     * @param roomId 房间 id
     * @return 房间号
     */
    String selectRoomNumberById(Long roomId);

    /**
     * 查询所有已发布的房间 id
     * @return 所有房间 id 列表
     */
    List<Long> selectRoomIds();

    /**
     * 根据房间 id 列表查询房间卡片信息
     * @param ids 房间 id 列表
     * @return 房间列表
     */
    List<RoomItemVo> selectRoomItemVoByIds(@Param("ids") List<Long> ids);
}