package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxufe.nzy.lease.common.constant.RedisConstant;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.model.entity.*;
import com.jxufe.nzy.lease.model.enums.ItemType;
import com.jxufe.nzy.lease.web.app.mapper.*;
import com.jxufe.nzy.lease.web.app.service.ApartmentInfoService;
import com.jxufe.nzy.lease.web.app.service.BrowsingHistoryService;
import com.jxufe.nzy.lease.web.app.service.RoomInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.app.vo.apartment.ApartmentItemVo;
import com.jxufe.nzy.lease.web.app.vo.attr.AttrValueVo;
import com.jxufe.nzy.lease.web.app.vo.fee.FeeValueVo;
import com.jxufe.nzy.lease.web.app.vo.graph.GraphVo;
import com.jxufe.nzy.lease.web.app.vo.room.RoomDetailVo;
import com.jxufe.nzy.lease.web.app.vo.room.RoomItemVo;
import com.jxufe.nzy.lease.web.app.vo.room.RoomQueryVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Slf4j
public class RoomInfoServiceImpl extends ServiceImpl<RoomInfoMapper, RoomInfo>
        implements RoomInfoService {

    private RoomInfoMapper roomInfoMapper;

    private GraphInfoMapper graphInfoMapper;

    private LeaseTermMapper leaseTermMapper;

    private FacilityInfoMapper facilityInfoMapper;

    private LabelInfoMapper labelInfoMapper;

    private PaymentTypeMapper paymentTypeMapper;

    private AttrValueMapper attrValueMapper;

    private FeeValueMapper feeValueMapper;

    private ApartmentInfoService apartmentInfoService;

    private BrowsingHistoryService browsingHistoryService;

    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    public RoomInfoServiceImpl(RoomInfoMapper roomInfoMapper,
                               GraphInfoMapper graphInfoMapper,
                               LeaseTermMapper leaseTermMapper,
                               FacilityInfoMapper facilityInfoMapper,
                               LabelInfoMapper labelInfoMapper,
                               PaymentTypeMapper paymentTypeMapper,
                               AttrValueMapper attrValueMapper,
                               FeeValueMapper feeValueMapper,
                               ApartmentInfoService apartmentInfoService,
                               BrowsingHistoryService browsingHistoryService,
                               RedisTemplate<String, Object> redisTemplate) {
        this.roomInfoMapper = roomInfoMapper;
        this.graphInfoMapper = graphInfoMapper;
        this.leaseTermMapper = leaseTermMapper;
        this.facilityInfoMapper = facilityInfoMapper;
        this.labelInfoMapper = labelInfoMapper;
        this.paymentTypeMapper = paymentTypeMapper;
        this.attrValueMapper = attrValueMapper;
        this.feeValueMapper = feeValueMapper;
        this.apartmentInfoService = apartmentInfoService;
        this.browsingHistoryService = browsingHistoryService;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public IPage<RoomItemVo> pageRoomItemVo(Page<RoomItemVo> page, RoomQueryVo queryVo) {
        return roomInfoMapper.pageRoomItemVo(page, queryVo);
    }

    @Override
    public RoomDetailVo getDetailById(Long id) {
        // 从缓存中获取房间信息
        String key = RedisConstant.APP_ROOM_PREFIX + id;
        RoomDetailVo roomDetailVo = (RoomDetailVo)redisTemplate.opsForValue().get(key);
        if (roomDetailVo == null) {     // 缓存未命中
            //1.查询房间信息
            RoomInfo roomInfo = roomInfoMapper.selectById(id);
            if (roomInfo == null) {
                return null;
            }

            //2.查询图片
            List<GraphVo> graphVoList = graphInfoMapper.selectListByItemTypeAndId(ItemType.ROOM, id);

            //3.查询租期
            List<LeaseTerm> leaseTermList = leaseTermMapper.selectListByRoomId(id);

            //4.查询配套
            List<FacilityInfo> facilityInfoList = facilityInfoMapper.selectListByRoomId(id);

            //5.查询标签
            List<LabelInfo> labelInfoList = labelInfoMapper.selectListByRoomId(id);

            //6.查询支付方式
            List<PaymentType> paymentTypeList = paymentTypeMapper.getListByRoomId(id);

            //7.查询基本属性
            List<AttrValueVo> attrValueVoList = attrValueMapper.selectListByRoomId(id);

            //8.查询杂费信息
            List<FeeValueVo> feeValueVoList = feeValueMapper.selectListByApartmentId(roomInfo.getApartmentId());

            //9.查询公寓信息
            ApartmentItemVo apartmentItemVo = apartmentInfoService.selectApartmentItemVoById(roomInfo.getApartmentId());

            roomDetailVo = new RoomDetailVo();
            BeanUtils.copyProperties(roomInfo, roomDetailVo);

            roomDetailVo.setApartmentItemVo(apartmentItemVo);
            roomDetailVo.setGraphVoList(graphVoList);
            roomDetailVo.setAttrValueVoList(attrValueVoList);
            roomDetailVo.setFacilityInfoList(facilityInfoList);
            roomDetailVo.setLabelInfoList(labelInfoList);
            roomDetailVo.setPaymentTypeList(paymentTypeList);
            roomDetailVo.setFeeValueVoList(feeValueVoList);
            roomDetailVo.setLeaseTermList(leaseTermList);

            // 存入缓存
            redisTemplate.opsForValue().set(key, roomDetailVo);
        }

        // 保存浏览历史
        browsingHistoryService.saveHistory(LoginUserHolder.get().getUserId(), id);

        return roomDetailVo;
    }

    @Override
    public IPage<RoomItemVo> pageItemByApartmentId(Page<RoomItemVo> page, Long id) {
        return roomInfoMapper.pageItemByApartmentId(page, id);
    }

    @Override
    public List<RoomItemVo> listRoomItemVoByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return roomInfoMapper.selectRoomItemVoByIds(ids);
    }

}
