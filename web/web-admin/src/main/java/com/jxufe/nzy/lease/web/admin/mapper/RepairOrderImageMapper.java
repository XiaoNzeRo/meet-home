package com.jxufe.nzy.lease.web.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.entity.RepairOrderImage;

import java.util.List;

/**
 * 报修图片 Mapper（管理端）。
 */
public interface RepairOrderImageMapper extends BaseMapper<RepairOrderImage> {

    /**
     * 根据工单 id 查询图片列表。
     * @param repairOrderId 工单 id
     * @return 图片列表
     */
    List<RepairOrderImage> listByRepairOrderId(Long repairOrderId);
}
