package com.jxufe.nzy.lease.web.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.entity.RepairOrder;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairLeaseOptionVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairOrderDetailVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairOrderItemVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 报修工单 Mapper。
 */
public interface RepairOrderMapper extends BaseMapper<RepairOrder> {

    /**
     * 查询当前用户的报修工单列表。
     * @param userId 用户 id
     * @return 工单列表
     */
    List<RepairOrderItemVo> listItemByUserId(Long userId);

    /**
     * 查询报修工单详情（不含图片列表）。
     * @param id 工单 id
     * @return 工单详情
     */
    RepairOrderDetailVo getDetailById(Long id);

    /**
     * 根据证件号查询有效租约选项（用于报修预填）。
     * @param identificationNumber 用户证件号
     * @param statusCodes 有效租约状态码列表
     * @return 租约选项列表
     */
    List<RepairLeaseOptionVo> listLeaseOptions(@Param("identificationNumber") String identificationNumber,
                                               @Param("statusCodes") List<Integer> statusCodes);
}
