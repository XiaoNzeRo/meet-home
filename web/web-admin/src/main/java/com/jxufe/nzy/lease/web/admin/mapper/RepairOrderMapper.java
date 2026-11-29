package com.jxufe.nzy.lease.web.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.model.entity.RepairOrder;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairOrderVo;
import org.apache.ibatis.annotations.Param;

/**
 * 报修工单 Mapper（管理端）。
 */
public interface RepairOrderMapper extends BaseMapper<RepairOrder> {

    /**
     * 分页查询报修工单。
     * @param page 分页参数
     * @param queryVo 查询条件
     * @return 分页结果
     */
    IPage<RepairOrderVo> pageRepairOrderVo(Page<RepairOrderVo> page,
                                          @Param("queryVo") RepairOrderQueryVo queryVo);

    /**
     * 查询报修工单详情（不含图片列表）。
     * @param id 工单 id
     * @return 工单详情
     */
    RepairOrderDetailVo getDetailById(Long id);

    /**
     * 统计指定类别的报修工单数量（用于删除校验）。
     * @param categoryId 类别 id
     * @return 工单数量
     */
    Long countByCategoryId(@Param("categoryId") Long categoryId);
}
