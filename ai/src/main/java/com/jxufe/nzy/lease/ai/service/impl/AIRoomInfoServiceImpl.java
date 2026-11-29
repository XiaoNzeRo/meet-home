package com.jxufe.nzy.lease.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.ai.mapper.*;
import com.jxufe.nzy.lease.ai.service.AIRoomInfoService;
import com.jxufe.nzy.lease.model.ai.*;
import com.jxufe.nzy.lease.model.entity.RoomInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Service
public class AIRoomInfoServiceImpl extends ServiceImpl<AIRoomInfoMapper, RoomInfo>
        implements AIRoomInfoService {

    @Autowired
    private AIRoomInfoMapper roomInfoMapper;

    @Autowired
    private AIAttrValueMapper attrValueMapper;

    @Autowired
    private AIFacilityInfoMapper facilityInfoMapper;

    @Autowired
    private AILabelInfoMapper labelInfoMapper;

    @Autowired
    private AILeaseTermMapper leaseTermMapper;

    @Autowired
    private AIPaymentTypeMapper paymentTypeMapper;

    @Autowired
    private AIFeeValueMapper feeValueMapper;

    @Autowired
    private AIApartmentInfoMapper apartmentInfoMapper;

    @Override
    public RagRoomDetailVo selectRagDetailByRoomId(Long id) {
        // 实例化返回对象
        RagRoomDetailVo ragRoomDetailVo = new RagRoomDetailVo();

        // 创建异步查询任务
        CompletableFuture<RoomInfo> roomInfoFuture =
                CompletableFuture.supplyAsync(() -> roomInfoMapper.selectById(id));

        CompletableFuture<List<RagRoomAttrVo>> attrFuture =
                CompletableFuture.supplyAsync(() -> attrValueMapper.selectRagListByRoomId(id));

        CompletableFuture<List<RagRoomFacilitiesVo>> facilitiesFuture =
                CompletableFuture.supplyAsync(() -> facilityInfoMapper.selectRagListByRoomId(id));

        CompletableFuture<List<RagRoomLabelVo>> labelFuture =
                CompletableFuture.supplyAsync(() -> labelInfoMapper.selectRagListByRoomId(id));

        CompletableFuture<List<RagRoomLeaseTermVo>> termFuture =
                CompletableFuture.supplyAsync(() -> leaseTermMapper.selectRagListByRoomId(id));

        CompletableFuture<List<RagRoomPaymentTypeVo>> paymentFuture =
                CompletableFuture.supplyAsync(() -> paymentTypeMapper.selectRagListByRoomId(id));

        CompletableFuture<List<RagRoomFeeVo>> feeFuture =
                CompletableFuture.supplyAsync(() -> feeValueMapper.selectRagListByRoomId(id));

        CompletableFuture<RagApartmentDetailVo> apartmentFuture =
                CompletableFuture.supplyAsync(() -> apartmentInfoMapper.selectRagByRoomId(id));

        // 等待异步查询全部完成
        try {
            RoomInfo roomInfo = roomInfoFuture.get();
            List<RagRoomAttrVo> ragRoomAttrVoList = attrFuture.get();
            List<RagRoomFacilitiesVo> ragRoomFacilitiesVoList = facilitiesFuture.get();
            List<RagRoomLabelVo> ragRoomLabelVoList = labelFuture.get();
            List<RagRoomLeaseTermVo> ragRoomLeaseTermVoList = termFuture.get();
            List<RagRoomPaymentTypeVo> ragRoomPaymentTypeVoList = paymentFuture.get();
            List<RagRoomFeeVo> ragRoomFeeVoList = feeFuture.get();
            RagApartmentDetailVo ragApartmentDetailVo = apartmentFuture.get();

            // 查询完毕后，进行赋值
            ragRoomDetailVo.setRoomId(roomInfo.getId());
            ragRoomDetailVo.setRoomNumber(roomInfo.getRoomNumber());
            ragRoomDetailVo.setRent(roomInfo.getRent());
            ragRoomDetailVo.setRagRoomAttrVoList(ragRoomAttrVoList);
            ragRoomDetailVo.setRagRoomFacilitiesVoList(ragRoomFacilitiesVoList);
            ragRoomDetailVo.setRagRoomLabelVoList(ragRoomLabelVoList);
            ragRoomDetailVo.setRagRoomLeaseTermVoList(ragRoomLeaseTermVoList);
            ragRoomDetailVo.setRagRoomPaymentTypeVoList(ragRoomPaymentTypeVoList);
            ragRoomDetailVo.setRagRoomFeeVoList(ragRoomFeeVoList);
            ragRoomDetailVo.setRagApartmentDetailVo(ragApartmentDetailVo);
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }

        return ragRoomDetailVo;
    }

    @Override
    public List<Long> selectRoomIds() {
        return roomInfoMapper.selectRoomIds();
    }

    @Override
    public List<RagRoomDetailVo> selectAllRagDetail() {
        List<Long> roomIds = this.selectRoomIds();

        List<RagRoomDetailVo> ret = new ArrayList<>();
        for (Long id : roomIds) {
            ret.add(this.selectRagDetailByRoomId(id));
        }

        return ret;
    }

}
