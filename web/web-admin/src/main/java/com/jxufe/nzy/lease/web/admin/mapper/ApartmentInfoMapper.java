package com.jxufe.nzy.lease.web.admin.mapper;

import com.jxufe.nzy.lease.model.entity.ApartmentInfo;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.web.admin.vo.apartment.ApartmentItemVo;
import com.jxufe.nzy.lease.web.admin.vo.apartment.ApartmentQueryVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

// 针对表【apartment_info(公寓信息表)】的数据库操作Mapper
public interface ApartmentInfoMapper extends BaseMapper<ApartmentInfo> {

    /**
     * 分页查询公寓信息
     * @param page 分页条件
     * @param queryVo 查询条件
     * @return 查询结果
     */
    IPage<ApartmentItemVo> pageItem(IPage<ApartmentItemVo> page, ApartmentQueryVo queryVo);
}




