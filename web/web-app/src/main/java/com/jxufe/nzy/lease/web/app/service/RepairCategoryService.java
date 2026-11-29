package com.jxufe.nzy.lease.web.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jxufe.nzy.lease.model.entity.RepairCategory;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairCategoryTreeVo;

import java.util.List;

/**
 * 报修类别服务。
 */
public interface RepairCategoryService extends IService<RepairCategory> {

    /**
     * 获取启用的报修类别树。
     * @return 树形类别列表
     */
    List<RepairCategoryTreeVo> listCategoryTree();
}
