package com.jxufe.nzy.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jxufe.nzy.lease.common.constant.RedisConstant;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.*;
import com.jxufe.nzy.lease.model.enums.AppointmentStatus;
import com.jxufe.nzy.lease.model.enums.ItemType;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.model.enums.ReleaseStatus;
import com.jxufe.nzy.lease.web.admin.mapper.*;
import com.jxufe.nzy.lease.web.admin.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.web.admin.vo.attr.AttrValueVo;
import com.jxufe.nzy.lease.web.admin.vo.graph.GraphVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomDetailVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomItemVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomQueryVo;
import com.jxufe.nzy.lease.web.admin.vo.room.RoomSubmitVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

// 针对表【room_info(房间信息表)】的数据库操作Service实现
@Service
public class RoomInfoServiceImpl extends ServiceImpl<RoomInfoMapper, RoomInfo>
        implements RoomInfoService {

    private GraphInfoService graphInfoService;

    private RoomAttrValueService roomAttrValueService;

    private RoomFacilityService roomFacilityService;

    private RoomLabelService roomLabelService;

    private RoomPaymentTypeService roomPaymentTypeService;

    private RoomLeaseTermService roomLeaseTermService;

    private RoomInfoMapper roomInfoMapper;

    private ApartmentInfoMapper apartmentInfoMapper;

    private GraphInfoMapper graphInfoMapper;

    private RoomAttrValueMapper roomAttrValueMapper;

    private FacilityInfoMapper facilityInfoMapper;

    private LabelInfoMapper labelInfoMapper;

    private PaymentTypeMapper paymentTypeMapper;

    private LeaseTermMapper leaseTermMapper;

    private LeaseAgreementMapper leaseAgreementMapper;

    private ViewAppointmentMapper viewAppointmentMapper;

    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    public RoomInfoServiceImpl(GraphInfoService graphInfoService,
                               RoomAttrValueService roomAttrValueService,
                               RoomFacilityService roomFacilityService,
                               RoomLabelService roomLabelService,
                               RoomPaymentTypeService roomPaymentTypeService,
                               RoomLeaseTermService roomLeaseTermService,
                               RoomInfoMapper roomInfoMapper,
                               ApartmentInfoMapper apartmentInfoMapper,
                               GraphInfoMapper graphInfoMapper,
                               RoomAttrValueMapper roomAttrValueMapper,
                               FacilityInfoMapper facilityInfoMapper,
                               LabelInfoMapper labelInfoMapper,
                               PaymentTypeMapper paymentTypeMapper,
                               LeaseTermMapper leaseTermMapper,
                               LeaseAgreementMapper leaseAgreementMapper,
                               ViewAppointmentMapper viewAppointmentMapper,
                               RedisTemplate<String, Object> redisTemplate) {
        this.graphInfoService = graphInfoService;
        this.roomAttrValueService = roomAttrValueService;
        this.roomFacilityService = roomFacilityService;
        this.roomLabelService = roomLabelService;
        this.roomPaymentTypeService = roomPaymentTypeService;
        this.roomLeaseTermService = roomLeaseTermService;
        this.roomInfoMapper = roomInfoMapper;
        this.apartmentInfoMapper = apartmentInfoMapper;
        this.graphInfoMapper = graphInfoMapper;
        this.roomAttrValueMapper = roomAttrValueMapper;
        this.facilityInfoMapper = facilityInfoMapper;
        this.labelInfoMapper = labelInfoMapper;
        this.paymentTypeMapper = paymentTypeMapper;
        this.leaseTermMapper = leaseTermMapper;
        this.leaseAgreementMapper = leaseAgreementMapper;
        this.viewAppointmentMapper = viewAppointmentMapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void saveOrUpdateRoomSubmitVo(RoomSubmitVo roomSubmitVo) {
        boolean isUpdate = roomSubmitVo.getId() != null;
        if (isUpdate) {
            // 删除图片列表
            graphInfoService.removeByItemIdAndItemType(roomSubmitVo.getId(), ItemType.ROOM);

            // 删除属性信息列表
            roomAttrValueService.removeByRoomId(roomSubmitVo.getId());

            // 删除配套信息列表
            roomFacilityService.removeByRoomId(roomSubmitVo.getId());

            // 删除标签信息列表
            roomLabelService.removeByRoomId(roomSubmitVo.getId());

            // 删除支付方式列表
            roomPaymentTypeService.removeByRoomId(roomSubmitVo.getId());

            // 删除可选租期列表
            roomLeaseTermService.removeByRoomId(roomSubmitVo.getId());

            // 删除缓存
            String key = RedisConstant.APP_ROOM_PREFIX + roomSubmitVo.getId();
            redisTemplate.delete(key);
        }

        // 保存 RoomInfo
        super.saveOrUpdate(roomSubmitVo);

        // 保存房间图片列表
        graphInfoService.saveBatchByGraphVoListAndItemType(roomSubmitVo.getGraphVoList(),
                roomSubmitVo.getId(), ItemType.ROOM);

        // 保存属性信息列表
        roomAttrValueService.saveBatchByRoomIdAndAttrValueList(roomSubmitVo.getId(),
                roomSubmitVo.getAttrValueIds());

        // 保存配套信息列表
        roomFacilityService.saveBatchByRoomIdAndFacilityInfoList(roomSubmitVo.getId(),
                roomSubmitVo.getFacilityInfoIds());

        // 保存标签信息列表
        roomLabelService.saveBatchByRoomIdAndLabelInfoList(roomSubmitVo.getId(),
                roomSubmitVo.getLabelInfoIds());

        // 保存支付方式列表
        roomPaymentTypeService.saveBatchByRoomIdAndPaymentTypeList(roomSubmitVo.getId(),
                roomSubmitVo.getPaymentTypeIds());

        // 保存可选租期列表
        roomLeaseTermService.saveBatchByRoomIdAndLeaseTermList(roomSubmitVo.getId(),
                roomSubmitVo.getLeaseTermIds());
    }

    @Override
    public IPage<RoomItemVo> pageItem(IPage page, RoomQueryVo queryVo) {
        return roomInfoMapper.pageItem(page, queryVo);
    }

    @Override
    public RoomDetailVo getDetailById(Long id) {
        // 查询 RoomInfo
        RoomInfo roomInfo = roomInfoMapper.selectById(id);
        if (roomInfo == null) {
            return null;
        }

        // 查询所属公寓信息
        ApartmentInfo apartmentInfo = apartmentInfoMapper.selectById(roomInfo.getApartmentId());

        // 查询图片列表
        List<GraphVo> graphVoList = graphInfoMapper.getListByItemTypeAndId(ItemType.ROOM, id);

        // 查询属性信息列表
        List<AttrValueVo> attrValueVoList = roomAttrValueMapper.getListById(id);

        // 查询配套信息列表
        List<FacilityInfo> facilityInfoList = facilityInfoMapper.getListByRoomId(id);

        // 查询标签信息列表
        List<LabelInfo> labelInfoList = labelInfoMapper.getListByRoomId(id);

        // 查询支付方式列表
        List<PaymentType> paymentTypeList = paymentTypeMapper.getListByRoomId(id);

        // 查询可选租期列表
        List<LeaseTerm> leaseTermList = leaseTermMapper.getListByRoomId(id);

        // 整合信息
        RoomDetailVo roomDetailVo = new RoomDetailVo();
        BeanUtils.copyProperties(roomInfo, roomDetailVo);
        roomDetailVo.setApartmentInfo(apartmentInfo);
        roomDetailVo.setGraphVoList(graphVoList);
        roomDetailVo.setAttrValueVoList(attrValueVoList);
        roomDetailVo.setFacilityInfoList(facilityInfoList);
        roomDetailVo.setLabelInfoList(labelInfoList);
        roomDetailVo.setPaymentTypeList(paymentTypeList);
        roomDetailVo.setLeaseTermList(leaseTermList);

        return roomDetailVo;
    }

    @Override
    public void removeRoomById(Long id) {
        // 删除 RoomInfo
        super.removeById(id);

        // 删除图片列表
        graphInfoService.removeByItemIdAndItemType(id, ItemType.ROOM);

        // 删除属性信息列表
        roomAttrValueService.removeByRoomId(id);

        // 删除配套信息列表
        roomFacilityService.removeByRoomId(id);

        // 删除标签信息列表
        roomLabelService.removeByRoomId(id);

        // 删除支付方式列表
        roomPaymentTypeService.removeByRoomId(id);

        // 删除可选租期列表
        roomLeaseTermService.removeByRoomId(id);

        // 删除缓存
        String key = RedisConstant.APP_ROOM_PREFIX + id;
        redisTemplate.delete(key);
    }

    @Override
    public void checkCanRelease(Long id) {
        // 1. 检查房间是否存在
        RoomInfo roomInfo = this.getById(id);
        if (roomInfo == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                    "房间不存在");
        }

        // 2. 检查房间基本信息是否完整、合法（房间号、租金等）
        if (roomInfo.getRoomNumber() == null || roomInfo.getRoomNumber().trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(),
                    "房间号不存在");
        }
        if (roomInfo.getRent() == null
                || roomInfo.getRent().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(),
                    "租金不能为负数");
        }

        // 3. 检查房间所属的公寓是否已发布
        ApartmentInfo apartmentInfo = apartmentInfoMapper.selectById(roomInfo.getApartmentId());
        if (apartmentInfo == null || apartmentInfo.getIsRelease().equals(ReleaseStatus.NOT_RELEASED)) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(),
                    "房间所属公寓未发布");
        }
    }
}

