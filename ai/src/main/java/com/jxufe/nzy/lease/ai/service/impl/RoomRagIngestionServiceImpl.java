package com.jxufe.nzy.lease.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jxufe.nzy.lease.ai.mapper.AIRoomInfoMapper;
import com.jxufe.nzy.lease.ai.service.AIRoomInfoService;
import com.jxufe.nzy.lease.ai.service.RoomRagIngestionService;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.ai.*;
import com.jxufe.nzy.lease.model.entity.RoomInfo;
import com.jxufe.nzy.lease.model.enums.ReleaseStatus;
import com.jxufe.nzy.lease.model.enums.VectorDataType;
import com.jxufe.nzy.lease.common.constant.VectorMetadataConstant;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.MetadataFilterBuilder;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


@Service
public class RoomRagIngestionServiceImpl implements RoomRagIngestionService {

    private AIRoomInfoService roomInfoService;

    private AIRoomInfoMapper roomInfoMapper;

    private EmbeddingModel embeddingModel;

    private EmbeddingStore<TextSegment> embeddingStore;

    private RoomRagIngestionService self;

    public RoomRagIngestionServiceImpl(AIRoomInfoService roomInfoService,
                                       AIRoomInfoMapper roomInfoMapper,
                                       EmbeddingModel embeddingModel,
                                       EmbeddingStore<TextSegment> embeddingStore,
                                       @Lazy RoomRagIngestionService self) {
        this.roomInfoService = roomInfoService;
        this.roomInfoMapper = roomInfoMapper;
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.self = self;
    }

    //（首次启动时用）
//    @PostConstruct
    public void init() {
        CompletableFuture.runAsync(() -> {
            try {
                embeddingStore.removeAll();
                int count = self.rebuildAllRoomIndex();
                System.out.println("向量数据库重建完成，共处理 " + count + " 个房间");
            } catch (Exception e) {
                System.err.println("向量数据库重建失败: " + e.getMessage());
            }
        });
    }

    @Override
    public void removeAllRoomIndexes() {
        try {
            embeddingStore.removeAll(MetadataFilterBuilder
                    .metadataKey(VectorMetadataConstant.VECTOR_TYPE)
                    .isEqualTo(VectorDataType.ROOM.getCode().toString()));
        } catch (Exception e) {
            throw new LeaseException(ResultCodeEnum.ADMIN_REMOVE_ROOM_INDEX_FAIL);
        }
    }

    @Override
    public int removeRoomIndexByRoomId(Long roomId) {
        try {
            embeddingStore.removeAll(MetadataFilterBuilder
                    .metadataKey(VectorMetadataConstant.ROOM_ID)
                    .isEqualTo(roomId.toString()));
        } catch (Exception e) {
            throw new LeaseException(ResultCodeEnum.ADMIN_REMOVE_ROOM_INDEX_FAIL);
        }

        return 1;
    }

    @Override
    public int rebuildRoomIndex(RagRoomDetailVo ragRoomDetailVo) {
        String text = buildRoomText(ragRoomDetailVo);

        Metadata meta = Metadata.from(Map.of(
                VectorMetadataConstant.VECTOR_TYPE, String.valueOf(VectorDataType.ROOM.getCode()),
                VectorMetadataConstant.ROOM_ID, String.valueOf(ragRoomDetailVo.getRoomId()),
                "apartmentId", String.valueOf(ragRoomDetailVo.getRagApartmentDetailVo().getApartmentId()),
                "rent", String.valueOf(ragRoomDetailVo.getRent()),
                "city", ragRoomDetailVo.getRagApartmentDetailVo().getCityName(),
                "district", ragRoomDetailVo.getRagApartmentDetailVo().getDistrictName()
        ));

        TextSegment segment = TextSegment.from(text, meta);
        Embedding emb = embeddingModel.embed(text).content();
        embeddingStore.add(emb, segment);

        return 1;
    }

    @Override
    @Transactional(readOnly = true)
    public int rebuildRoomIndexByRoomId(Long roomId) {
        // 判断待更新房间是否未删除且已经发布
        RoomInfo roomInfo = roomInfoMapper.selectOne(
                new LambdaQueryWrapper<RoomInfo>()
                        .eq(RoomInfo::getId, roomId)
                        .select(RoomInfo::getIsRelease, RoomInfo::getIsDeleted)
        );
        if (roomInfo != null && (roomInfo.getIsRelease().equals(ReleaseStatus.NOT_RELEASED) ||
                roomInfo.getIsDeleted().intValue() == 1)) {
            return 0;
        }

        // 先删除向量数据库中对应 roomId 的数据
        removeRoomIndexByRoomId(roomId);

        // 查询并向向量数据库中加入对应 roomId 的数据
        RagRoomDetailVo ragRoomDetailVo = roomInfoService.selectRagDetailByRoomId(roomId);
        rebuildRoomIndex(ragRoomDetailVo);

        return 1;
    }

    @Override
    @Transactional(readOnly = true)
    public int rebuildAllRoomIndex() {
        // 获取 RAG 检索所需的所有房间相关信息列表
        List<RagRoomDetailVo> ragRoomDetailVos = roomInfoService.selectAllRagDetail();

        // 组装文本 -> embedding -> store
        for (RagRoomDetailVo room : ragRoomDetailVos) {
            // 先删除对应 metadata 的向量数据
            removeRoomIndexByRoomId(room.getRoomId());

            // 重建向量数据
            rebuildRoomIndex(room);
        }

        return ragRoomDetailVos.size();
    }

    /**
     * 构建面向用户问题友好的房源描述文本
     * 采用自然语言描述，便于向量检索匹配用户的自然语言查询
     */
    private String buildRoomText(RagRoomDetailVo vo) {
        // 房间所属公寓详情
        RagApartmentDetailVo apt = vo.getRagApartmentDetailVo();

        // 属性（朝向、面积等）
        String attrText = buildAttrText(vo.getRagRoomAttrVoList());

        // 配套设施（匹配"有空调吗"、"有独立卫生间吗"、"有WiFi吗"等）
        String facilityText = buildFacilityText(vo.getRagRoomFacilitiesVoList());

        // 亮点标签（匹配"近地铁"、"拎包入住"、"精装修"等）
        String labelText = buildLabelText(vo.getRagRoomLabelVoList());

        // 租期信息（匹配"可以短租吗"、"能租几个月"等）
        String leaseTermText = buildLeaseTermText(vo.getRagRoomLeaseTermVoList());

        // 支付方式（匹配"押一付一"、"月付"、"季付"等）
        String paymentText = buildPaymentText(vo.getRagRoomPaymentTypeVoList());

        // 杂费信息（匹配"水电费怎么算"、"有物业费吗"等）
        String feeText = buildFeeText(vo.getRagRoomFeeVoList());

        return """
                这是一套位于%s%s的房源，月租金%s元。
                房源所属公寓是「%s」，房间号%s，房源编号%s。
                公寓地址：%s%s%s，%s。
                房间特点：%s。
                房间配套设施包括：%s。
                房源亮点：%s。
                可选租期：%s。
                支持的付款方式：%s。
                其他费用：%s。
                公寓简介：%s。
                咨询电话：%s。
                """.formatted(nullToEmpty(apt.getCityName()),
                nullToEmpty(apt.getDistrictName()),
                vo.getRent().toString(),
                nullToEmpty(apt.getApartmentName()),
                nullToEmpty(vo.getRoomNumber()),
                vo.getRoomId().toString(),
                nullToEmpty(apt.getProvinceName()),
                nullToEmpty(apt.getCityName()),
                nullToEmpty(apt.getDistrictName()),
                nullToEmpty(apt.getAddressDetail()),
                attrText,
                facilityText,
                labelText,
                leaseTermText,
                paymentText,
                feeText,
                nullToEmpty(apt.getApartmentIntro()),
                nullToEmpty(apt.getPhone()));
    }

    /**
     * 构建房间属性描述（如朝向、面积、户型等）
     */
    private String buildAttrText(List<RagRoomAttrVo> attrs) {
        if (attrs == null || attrs.isEmpty()) {
            return "";
        }

        return attrs.stream()
                .filter(a -> a.getAttrKey() != null && a.getAttrValue() != null)
                .map(a -> a.getAttrKey() + a.getAttrValue())
                .collect(Collectors.joining("，"));
    }

    /**
     * 构建配套设施描述
     */
    private String buildFacilityText(List<RagRoomFacilitiesVo> facilities) {
        if (facilities == null || facilities.isEmpty()) {
            return "";
        }
        return facilities.stream()
                .map(com.jxufe.nzy.lease.model.ai.RagRoomFacilitiesVo::getFacilityName)
                .filter(name -> name != null && !name.isEmpty())
                .collect(Collectors.joining("、"));
    }

    /**
     * 构建亮点标签描述
     */
    private String buildLabelText(List<RagRoomLabelVo> labels) {
        if (labels == null || labels.isEmpty()) {
            return "";
        }
        return labels.stream()
                .map(com.jxufe.nzy.lease.model.ai.RagRoomLabelVo::getLabelName)
                .filter(name -> name != null && !name.isEmpty())
                .collect(Collectors.joining("、"));
    }

    /**
     * 构建租期描述（如"支持短租3个月"、"可长租1年"等）
     */
    private String buildLeaseTermText(List<RagRoomLeaseTermVo> terms) {
        if (terms == null || terms.isEmpty()) {
            return "";
        }
        return terms.stream()
                .filter(t -> t.getCount() != null)
                .map(t -> t.getCount() + nullToEmpty(t.getUnit()))
                .collect(Collectors.joining("、"));
    }

    /**
     * 构建支付方式描述（如"押一付一"、"押一付三"等）
     */
    private String buildPaymentText(List<RagRoomPaymentTypeVo> payments) {
        if (payments == null || payments.isEmpty()) {
            return "";
        }
        return payments.stream()
                .filter(p -> p.getPaymentTypeName() != null)
                .map(p -> {
                    StringBuilder s = new StringBuilder(p.getPaymentTypeName());
                    if (p.getAdditionalInfo() != null && !p.getAdditionalInfo().isEmpty()) {
                        s.append("（").append(p.getAdditionalInfo()).append("）");
                    }
                    return s.toString();
                })
                .collect(Collectors.joining("、"));
    }

    /**
     * 构建杂费描述（如"水费5元/吨"、"电费1.5元/度"等）
     */
    private String buildFeeText(List<RagRoomFeeVo> fees) {
        if (fees == null || fees.isEmpty()) {
            return "";
        }

        return fees.stream()
                .filter(f -> f.getFeeKeyName() != null)
                .map(f -> {
                    StringBuilder s = new StringBuilder(f.getFeeKeyName());
                    if (f.getFeeValue() != null && !f.getFeeValue().isEmpty()) {
                        s.append(f.getFeeValue());
                    }
                    if (f.getFeeUnit() != null && !f.getFeeUnit().isEmpty()) {
                        s.append(f.getFeeUnit());
                    }
                    return s.toString();
                })
                .collect(Collectors.joining("、"));
    }

    /**
     * null 值转空字符串
     */
    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

}
