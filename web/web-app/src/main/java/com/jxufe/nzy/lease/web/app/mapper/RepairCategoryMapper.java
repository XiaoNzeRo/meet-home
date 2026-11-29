package com.jxufe.nzy.lease.web.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.entity.RepairCategory;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairCategoryCandidateVo;

import java.util.List;

/**
 * 报修类别 Mapper。
 */
public interface RepairCategoryMapper extends BaseMapper<RepairCategory> {

    /**
     * 查询所有启用的报修类别（按父级与排序排序）。
     * @return 报修类别列表
     */
    List<RepairCategory> listEnabledCategories();

    /**
     * 查询启用的二级报修类别（包含父级名称），用于 AI 候选集。
     * 仅返回 parent_id != null 且 parent_id != 0 的类别。
     * @return 二级类别候选列表
     */
    List<RepairCategoryCandidateVo> listEnabledSecondLevelWithParent();
}
