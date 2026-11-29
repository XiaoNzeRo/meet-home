package com.jxufe.nzy.lease.web.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.RepairCategory;
import com.jxufe.nzy.lease.web.admin.dto.repair.RepairCategorySaveOrUpdateDto;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairCategoryManageTreeVo;
import com.jxufe.nzy.lease.web.admin.vo.repair.RepairCategoryTreeVo;

import java.util.List;

/**
 * 报修类别服务（管理端）。
 */
public interface RepairCategoryService extends IService<RepairCategory> {

    /**
     * 获取启用的报修类别树。
     * @return 类别树
     */
    List<RepairCategoryTreeVo> listCategoryTree();

    /**
     * 获取报修类别管理树（包含禁用项）。
     * @return 管理端类别树
     */
    List<RepairCategoryManageTreeVo> listManageTree();

    /**
     * 新增或编辑报修类别。
     * @param dto 入参
     */
    void saveOrUpdateCategory(RepairCategorySaveOrUpdateDto dto);

    /**
     * 删除报修类别。
     * @param id 类别 id
     */
    void removeCategoryById(Long id);
}
