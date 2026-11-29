package com.jxufe.nzy.lease.web.admin.mapper;

import com.jxufe.nzy.lease.model.entity.RoomInfo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomItemVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomQueryVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

// 针对表【room_info(房间信息表)】的数据库操作Mapper
public interface RoomInfoMapper extends BaseMapper<RoomInfo> {
    /**
     * 分页查询 RoomItemVo 的信息
     * @param page 分页插件
     * @param queryVo 查询条件
     * @return 查询结果
     */
    IPage<RoomItemVo> pageItem(IPage page, RoomQueryVo queryVo);
}




