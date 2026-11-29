package com.jxufe.nzy.lease.web.app.service.impl;

import com.jxufe.nzy.lease.model.entity.ApartmentInfo;
import com.jxufe.nzy.lease.model.entity.FacilityInfo;
import com.jxufe.nzy.lease.model.entity.LabelInfo;
import com.jxufe.nzy.lease.model.enums.ItemType;
import com.jxufe.nzy.lease.web.app.mapper.*;
import com.jxufe.nzy.lease.web.app.service.ApartmentInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.app.vo.apartment.ApartmentDetailVo;
import com.jxufe.nzy.lease.web.app.vo.apartment.ApartmentItemVo;
import com.jxufe.nzy.lease.web.app.vo.graph.GraphVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;


@Service
public class ApartmentInfoServiceImpl extends ServiceImpl<ApartmentInfoMapper, ApartmentInfo>
        implements ApartmentInfoService {

    private LabelInfoMapper labelInfoMapper;

    private GraphInfoMapper graphInfoMapper;

    private RoomInfoMapper roomInfoMapper;

    private ApartmentInfoMapper apartmentInfoMapper;

    private FacilityInfoMapper facilityInfoMapper;

    @Autowired
    public ApartmentInfoServiceImpl(LabelInfoMapper labelInfoMapper,
                                    GraphInfoMapper graphInfoMapper,
                                    RoomInfoMapper roomInfoMapper,
                                    ApartmentInfoMapper apartmentInfoMapper,
                                    FacilityInfoMapper facilityInfoMapper) {
        this.labelInfoMapper = labelInfoMapper;
        this.graphInfoMapper = graphInfoMapper;
        this.roomInfoMapper = roomInfoMapper;
        this.apartmentInfoMapper = apartmentInfoMapper;
        this.facilityInfoMapper = facilityInfoMapper;
    }

    @Override
    public ApartmentItemVo selectApartmentItemVoById(Long apartmentId) {
        // 获取公寓标签信息
        List<LabelInfo> labelInfos = labelInfoMapper.selectListByApartmentId(apartmentId);

        // 获取公寓图片信息
        List<GraphVo> graphVos = graphInfoMapper.selectListByItemTypeAndId(ItemType.APARTMENT, apartmentId);

        // 获取公寓最小租金
        BigDecimal minRent = roomInfoMapper.selectMinRentByApartmentId(apartmentId);

        // 获取公寓信息
        ApartmentInfo apartmentInfo = apartmentInfoMapper.selectById(apartmentId);

        // 给属性赋值
        ApartmentItemVo apartmentItemVo = new ApartmentItemVo();
        BeanUtils.copyProperties(apartmentInfo, apartmentItemVo);
        apartmentItemVo.setLabelInfoList(labelInfos);
        apartmentItemVo.setGraphVoList(graphVos);
        apartmentItemVo.setMinRent(minRent);

        return apartmentItemVo;
    }

    @Override
    public ApartmentDetailVo getDetailById(Long id) {
        // 获取公寓标签信息
        List<LabelInfo> labelInfos = labelInfoMapper.selectListByApartmentId(id);

        // 获取公寓图片信息
        List<GraphVo> graphVos = graphInfoMapper.selectListByItemTypeAndId(ItemType.APARTMENT, id);

        // 获取公寓配套信息
        List<FacilityInfo> facilityInfos = facilityInfoMapper.selectListByApartmentId(id);

        // 获取公寓最小租金
        BigDecimal minRent =  roomInfoMapper.selectMinRentByApartmentId(id);

        // 获取公寓信息
        ApartmentInfo apartmentInfo = apartmentInfoMapper.selectById(id);

        ApartmentDetailVo apartmentDetailVo = new ApartmentDetailVo();
        BeanUtils.copyProperties(apartmentInfo, apartmentDetailVo);
        apartmentDetailVo.setLabelInfoList(labelInfos);
        apartmentDetailVo.setGraphVoList(graphVos);
        apartmentDetailVo.setFacilityInfoList(facilityInfos);
        apartmentDetailVo.setMinRent(minRent);

        return apartmentDetailVo;
    }
}




