package com.jxufe.nzy.lease.web.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxufe.nzy.lease.model.entity.RepairCategory;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairCategoryCandidateVo;

import java.util.List;

/**
 * 报修类别 Mapper（管理端）。
 */
public interface RepairCategoryMapper extends BaseMapper<RepairCategory> {

    /**
     * 查询所有启用的报修类别（按父级与排序）。
     * @return 类别列表
     */
    List<RepairCategory> listEnabledCategories();

    /**
     * 查询所有报修类别（包含禁用项）。
     * @return 类别列表
     */
    List<RepairCategory> listAllCategories();

    /**
     * 查询启用的二级报修类别（包含父级名称），用于 APP 端 AI 候选集缓存刷新。
     * 仅返回 parent_id != null 且 parent_id != 0 的类别。
     * @return 二级类别候选列表
     */
    List<RepairCategoryCandidateVo> listEnabledSecondLevelWithParent();
}
