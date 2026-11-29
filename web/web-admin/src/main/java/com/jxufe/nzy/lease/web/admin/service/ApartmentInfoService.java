package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.model.entity.ApartmentInfo;
import com.jxufe.nzy.lease.web.admin.vo.apartment.ApartmentDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.apartment.ApartmentItemVo;
import com.jxufe.nzy.lease.web.admin.vo.apartment.ApartmentQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.apartment.ApartmentSubmitVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

// 针对表【apartment_info(公寓信息表)】的数据库操作Service
public interface ApartmentInfoService extends IService<ApartmentInfo> {

    /**
     * 保存或更新 ApartmentSubmitVo
     * @param apartmentSubmitVo
     */
    void saveOrUpdateApartmentSubmitVo(ApartmentSubmitVo apartmentSubmitVo);

    /**
     * 分页查询公寓信息
     * @param page 分页条件
     * @param queryVo 查询条件
     * @return 查询结果
     */
    IPage<ApartmentItemVo> pageItem(IPage<ApartmentItemVo> page, ApartmentQueryVo queryVo);

    /**
     * 根据ID获取公寓详细信息
     * @param id 公寓 id
     * @return 寓详细信息
     */
    ApartmentDetailVo getDetailById(Long id);

    /**
     * 根据公寓 id 删除公寓信息（包括配套、图片等）
     * @param id 公寓 id
     */
    void removeApartmentById(Long id);
}
