package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.*;
import com.jxufe.nzy.lease.model.enums.ItemType;
import com.jxufe.nzy.lease.web.admin.mapper.*;
import com.jxufe.nzy.lease.web.admin.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.admin.vo.apartment.ApartmentDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.apartment.ApartmentItemVo;
import com.jxufe.nzy.lease.web.admin.vo.apartment.ApartmentQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.apartment.ApartmentSubmitVo;
import com.jxufe.nzy.lease.web.admin.vo.fee.FeeValueVo;
import com.jxufe.nzy.lease.web.admin.vo.graph.GraphVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

// 针对表【apartment_info(公寓信息表)】的数据库操作Service实现
@Service
public class ApartmentInfoServiceImpl extends ServiceImpl<ApartmentInfoMapper, ApartmentInfo>
        implements ApartmentInfoService {

    private ApartmentFacilityService apartmentFacilityService;

    private ApartmentLabelService apartmentLabelService;

    private ApartmentFeeValueService apartmentFeeValueService;

    private GraphInfoService graphInfoService;

    private ApartmentInfoMapper apartmentInfoMapper;

    private GraphInfoMapper graphInfoMapper;

    private LabelInfoMapper labelInfoMapper;

    private FacilityInfoMapper facilityInfoMapper;

    private FeeValueMapper feeValueMapper;

    private RoomInfoMapper roomInfoMapper;

    private DistrictInfoMapper districtInfoMapper;

    private CityInfoMapper cityInfoMapper;

    private ProvinceInfoMapper provinceInfoMapper;

    @Autowired
    public ApartmentInfoServiceImpl(ApartmentFacilityService apartmentFacilityService,
                                    ApartmentLabelService apartmentLabelService,
                                    ApartmentFeeValueService apartmentFeeValueService,
                                    GraphInfoService graphInfoService,
                                    ApartmentInfoMapper apartmentInfoMapper,
                                    GraphInfoMapper graphInfoMapper,
                                    LabelInfoMapper labelInfoMapper,
                                    FacilityInfoMapper facilityInfoMapper,
                                    FeeValueMapper feeValueMapper,
                                    RoomInfoMapper roomInfoMapper,
                                    DistrictInfoMapper districtInfoMapper,
                                    CityInfoMapper cityInfoMapper,
                                    ProvinceInfoMapper provinceInfoMapper) {
        this.apartmentFacilityService = apartmentFacilityService;
        this.apartmentLabelService = apartmentLabelService;
        this.apartmentFeeValueService = apartmentFeeValueService;
        this.graphInfoService = graphInfoService;
        this.apartmentInfoMapper = apartmentInfoMapper;
        this.graphInfoMapper = graphInfoMapper;
        this.labelInfoMapper = labelInfoMapper;
        this.facilityInfoMapper = facilityInfoMapper;
        this.feeValueMapper = feeValueMapper;
        this.roomInfoMapper = roomInfoMapper;
        this.districtInfoMapper = districtInfoMapper;
        this.cityInfoMapper = cityInfoMapper;
        this.provinceInfoMapper = provinceInfoMapper;
    }

    @Override
    public void saveOrUpdateApartmentSubmitVo(ApartmentSubmitVo apartmentSubmitVo) {
        // 设置区名
        Long districtId = apartmentSubmitVo.getDistrictId();
        String districtName = districtInfoMapper.selectById(districtId).getName();
        apartmentSubmitVo.setDistrictName(districtName);

        // 设置市名
        Long cityId = apartmentSubmitVo.getCityId();
        String cityName = cityInfoMapper.selectById(cityId).getName();
        apartmentSubmitVo.setCityName(cityName);

        // 设置省名
        Long provinceId = apartmentSubmitVo.getProvinceId();
        String provinceName = provinceInfoMapper.selectById(provinceId).getName();
        apartmentSubmitVo.setProvinceName(provinceName);

        super.saveOrUpdate(apartmentSubmitVo);

        boolean isUpdate = apartmentSubmitVo.getId() != null;
        // 如果是更新操作，则先删除相应列表中的信息
        if (isUpdate) {
            // 删除公寓配套列表
            apartmentFacilityService.removeByApartmentId(apartmentSubmitVo.getId());

            // 删除公寓标签列表
            apartmentLabelService.removeByApartmentId(apartmentSubmitVo.getId());

            // 删除公寓杂费列表
            apartmentFeeValueService.removeByApartmentId(apartmentSubmitVo.getId());

            // 删除公寓图片列表
            graphInfoService.removeByItemIdAndItemType(apartmentSubmitVo.getId(), ItemType.APARTMENT);
        }

        // 无论是否是更新操作，都插入前端传来的列表信息
        // 插入公寓配套列表
        List<Long> facilityInfoIds = apartmentSubmitVo.getFacilityInfoIds();
        if (!CollectionUtils.isEmpty(facilityInfoIds)) {
            ArrayList<ApartmentFacility> facilities = new ArrayList<>();
            for (Long id : facilityInfoIds) {
                ApartmentFacility apartmentFacility = ApartmentFacility.builder().build();
                apartmentFacility.setApartmentId(apartmentSubmitVo.getId());
                apartmentFacility.setFacilityId(id);

                facilities.add(apartmentFacility);
            }

            apartmentFacilityService.saveBatch(facilities);
        }

        // 插入公寓标签列表
        List<Long> labelIds = apartmentSubmitVo.getLabelIds();
        if (!CollectionUtils.isEmpty(labelIds)) {
            ArrayList<ApartmentLabel> labels = new ArrayList<>();
            for (Long id : labelIds) {
                ApartmentLabel apartmentLabel = ApartmentLabel.builder().build();
                apartmentLabel.setApartmentId(apartmentSubmitVo.getId());
                apartmentLabel.setLabelId(id);

                labels.add(apartmentLabel);
            }

            apartmentLabelService.saveBatch(labels);
        }

        // 插入公寓杂费值列表
        List<Long> feeValueIds = apartmentSubmitVo.getFeeValueIds();
        if (!CollectionUtils.isEmpty(feeValueIds)) {
            ArrayList<ApartmentFeeValue> apartmentFeeValues = new ArrayList<>();
            for (Long id : feeValueIds) {
                ApartmentFeeValue apartmentFeeValue = ApartmentFeeValue.builder().build();
                apartmentFeeValue.setApartmentId(apartmentSubmitVo.getId());
                apartmentFeeValue.setFeeValueId(id);

                apartmentFeeValues.add(apartmentFeeValue);
            }

            apartmentFeeValueService.saveBatch(apartmentFeeValues);
        }

        // 插入公寓图片列表
        graphInfoService.saveBatchByGraphVoListAndItemType(apartmentSubmitVo.getGraphVoList(),
                apartmentSubmitVo.getId(), ItemType.APARTMENT);
    }

    @Override
    public IPage<ApartmentItemVo> pageItem(IPage<ApartmentItemVo> page, ApartmentQueryVo queryVo) {
        return apartmentInfoMapper.pageItem(page, queryVo);
    }

    @Override
    public ApartmentDetailVo getDetailById(Long id) {
        // 查询 ApartmentInfo
        ApartmentInfo apartmentInfo = this.getById(id);
        if (apartmentInfo == null) return null;

        // 查询图片列表
        List<GraphVo> graphVoList = graphInfoMapper.getListByItemTypeAndId(ItemType.APARTMENT, id);

        // 查询标签列表
        List<LabelInfo> labelInfoList = labelInfoMapper.getListByApartmentId(id);

        // 查询配套列表
        List<FacilityInfo> facilityInfoList = facilityInfoMapper.getListByApartmentId(id);

        // 查询杂费列表
        List<FeeValueVo> feeValueVoList = feeValueMapper.getListByApartmentId(id);

        // 整合结果
        ApartmentDetailVo ret = new ApartmentDetailVo();
        BeanUtils.copyProperties(apartmentInfo, ret);
        ret.setGraphVoList(graphVoList);
        ret.setLabelInfoList(labelInfoList);
        ret.setFacilityInfoList(facilityInfoList);
        ret.setFeeValueVoList(feeValueVoList);

        return ret;
    }

    @Override
    public void removeApartmentById(Long id) {
        LambdaQueryWrapper<RoomInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomInfo::getApartmentId, id);
        Long count = roomInfoMapper.selectCount(wrapper);   // 对应公寓下的房间总数
        if (count > 0) {    // 公寓中存在房间，则需要先删除房间
            throw new LeaseException(ResultCodeEnum.ADMIN_DELETE_APARTMENT_ERROR);
        }

        // 删除公寓配套列表
        apartmentFacilityService.removeByApartmentId(id);

        // 删除公寓标签列表
        apartmentLabelService.removeByApartmentId(id);

        // 删除公寓杂费列表
        apartmentFeeValueService.removeByApartmentId(id);

        // 删除公寓图片列表
        graphInfoService.removeByItemIdAndItemType(id, ItemType.APARTMENT);

        // 删除 ApartmentInfo
        this.removeById(id);
    }
}




