package com.jxufe.nzy.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.entity.RepairOrder;
import com.jxufe.nzy.lease.model.entity.RepairOrderImage;
import com.jxufe.nzy.lease.model.entity.UserInfo;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.model.enums.RepairOrderStatus;
import com.jxufe.nzy.lease.web.app.dto.repair.RepairApplyDto;
import com.jxufe.nzy.lease.web.app.mapper.RepairOrderImageMapper;
import com.jxufe.nzy.lease.web.app.mapper.RepairOrderMapper;
import com.jxufe.nzy.lease.web.app.service.LeaseAgreementService;
import com.jxufe.nzy.lease.web.app.service.RepairOrderService;
import com.jxufe.nzy.lease.web.app.service.UserInfoService;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairLeaseOptionVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairOrderDetailVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairOrderItemVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 报修工单服务实现。
 */
@Service
public class RepairOrderServiceImpl extends ServiceImpl<RepairOrderMapper, RepairOrder>
        implements RepairOrderService {

    private final RepairOrderMapper repairOrderMapper;
    private final RepairOrderImageMapper repairOrderImageMapper;
    private final LeaseAgreementService leaseAgreementService;
    private final UserInfoService userInfoService;

    public RepairOrderServiceImpl(RepairOrderMapper repairOrderMapper,
                                  RepairOrderImageMapper repairOrderImageMapper,
                                  LeaseAgreementService leaseAgreementService,
                                  UserInfoService userInfoService) {
        this.repairOrderMapper = repairOrderMapper;
        this.repairOrderImageMapper = repairOrderImageMapper;
        this.leaseAgreementService = leaseAgreementService;
        this.userInfoService = userInfoService;
    }

    @Override
    public List<RepairLeaseOptionVo> listLeaseOptionsByUser(Long userId) {
        // 1) 获取用户证件号（以证件号维度关联租约）
        UserInfo userInfo = userInfoService.getById(userId);
        if (userInfo == null || userInfo.getIdentificationNumber() == null
                || userInfo.getIdentificationNumber().trim().isEmpty()) {
            return new ArrayList<>();
        }

        // 2) 仅查询“有效租约”状态
        List<Integer> statusCodes = LeaseStatus.getOccupiedStatuses().stream()
                .map(LeaseStatus::getCode)
                .collect(Collectors.toList());

        List<RepairLeaseOptionVo> options = repairOrderMapper
                .listLeaseOptions(userInfo.getIdentificationNumber(), statusCodes);

        // 3) 为前端补充状态名称（避免前端硬编码）
        if (!CollectionUtils.isEmpty(options)) {
            for (RepairLeaseOptionVo option : options) {
                if (option.getLeaseStatus() != null) {
                    option.setLeaseStatusName(option.getLeaseStatus().getName());
                }
            }
        }

        return options;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyRepair(Long userId, RepairApplyDto applyDto) {
        // 1) 参数校验
        if (applyDto == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "报修参数不能为空");
        }
        if (applyDto.getLeaseAgreementId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "租约不能为空");
        }
        if (applyDto.getCategoryId() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "故障类别不能为空");
        }
        if (applyDto.getDescription() == null || applyDto.getDescription().trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "问题描述不能为空");
        }
        if (applyDto.getPreferredVisitTime() == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "期望上门时间不能为空");
        }
        if (applyDto.getPreferredVisitTime().before(new Date())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "上门时间不能早于当前时间");
        }
        if (CollectionUtils.isEmpty(applyDto.getImageUrls())) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "请至少上传一张图片");
        }

        // 2) 校验租约是否有效且属于当前用户
        LeaseAgreement leaseAgreement = getValidLeaseAgreement(userId, applyDto.getLeaseAgreementId());

        // 3) 组装工单基础信息
        RepairOrder repairOrder = new RepairOrder();
        repairOrder.setUserId(userId);
        repairOrder.setLeaseAgreementId(leaseAgreement.getId());
        repairOrder.setApartmentId(leaseAgreement.getApartmentId());
        repairOrder.setRoomId(leaseAgreement.getRoomId());
        repairOrder.setCategoryId(applyDto.getCategoryId());
        repairOrder.setDescription(applyDto.getDescription().trim());
        repairOrder.setPreferredVisitTime(applyDto.getPreferredVisitTime());
        repairOrder.setStatus(RepairOrderStatus.WAIT_AUDIT);

        // 4) 联系人信息：允许用户微调，空则回填租约
        String contactName = (applyDto.getContactName() == null || applyDto.getContactName().trim().isEmpty())
                ? leaseAgreement.getName()
                : applyDto.getContactName().trim();
        String contactPhone = (applyDto.getContactPhone() == null || applyDto.getContactPhone().trim().isEmpty())
                ? leaseAgreement.getPhone()
                : applyDto.getContactPhone().trim();

        if (contactName == null || contactName.isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "联系人姓名不能为空");
        }
        if (contactPhone == null || contactPhone.isEmpty()) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "联系人电话不能为空");
        }
        repairOrder.setContactName(contactName);
        repairOrder.setContactPhone(contactPhone);

        // 5) 保存工单
        this.save(repairOrder);

        // 6) 保存图片列表（按传入顺序排序）
        List<String> imageUrls = applyDto.getImageUrls();
        int sortIndex = 1;
        for (String url : imageUrls) {
            if (url == null || url.trim().isEmpty()) {
                continue;
            }
            RepairOrderImage image = new RepairOrderImage();
            image.setRepairOrderId(repairOrder.getId());
            image.setUrl(url.trim());
            image.setSort(sortIndex++);
            repairOrderImageMapper.insert(image);
        }
    }

    @Override
    public List<RepairOrderItemVo> listItemByUserId(Long userId) {
        List<RepairOrderItemVo> items = repairOrderMapper.listItemByUserId(userId);
        if (CollectionUtils.isEmpty(items)) {
            return new ArrayList<>();
        }

        // 补充状态名称
        for (RepairOrderItemVo item : items) {
            if (item.getStatus() != null) {
                item.setStatusName(item.getStatus().getName());
            }
        }
        return items;
    }

    @Override
    public RepairOrderDetailVo getDetailById(Long userId, Long id) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "工单 id 不能为空");
        }

        // 1) 校验归属关系（防止越权访问）
        RepairOrder order = this.getById(id);
        if (order == null || !Objects.equals(order.getUserId(), userId)) {
            throw new LeaseException(ResultCodeEnum.ILLEGAL_REQUEST.getCode(), "无权查看该工单");
        }

        // 2) 查询详情（基础字段 + 关联名称）
        RepairOrderDetailVo detail = repairOrderMapper.getDetailById(id);
        if (detail == null) {
            return null;
        }

        // 3) 补充状态名称
        if (detail.getStatus() != null) {
            detail.setStatusName(detail.getStatus().getName());
        }

        // 4) 补充图片列表
        List<RepairOrderImage> images = repairOrderImageMapper.listByRepairOrderId(id);
        if (!CollectionUtils.isEmpty(images)) {
            List<String> imageUrls = images.stream()
                    .map(RepairOrderImage::getUrl)
                    .collect(Collectors.toList());
            detail.setImageUrls(imageUrls);
        }

        return detail;
    }

    @Override
    public void cancelById(Long userId, Long id) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "工单 id 不能为空");
        }

        // 仅待审核状态允许取消
        LambdaUpdateWrapper<RepairOrder> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RepairOrder::getId, id)
                .eq(RepairOrder::getUserId, userId)
                .eq(RepairOrder::getStatus, RepairOrderStatus.WAIT_AUDIT)
                .set(RepairOrder::getStatus, RepairOrderStatus.CANCELED);

        boolean updated = this.update(wrapper);
        if (!updated) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "当前工单状态不可取消");
        }
    }

    @Override
    public void acceptById(Long userId, Long id) {
        if (id == null) {
            throw new LeaseException(ResultCodeEnum.PARAM_ERROR.getCode(), "工单 id 不能为空");
        }

        // 仅待验收状态允许确认验收
        LambdaUpdateWrapper<RepairOrder> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RepairOrder::getId, id)
                .eq(RepairOrder::getUserId, userId)
                .eq(RepairOrder::getStatus, RepairOrderStatus.WAIT_ACCEPTANCE)
                .set(RepairOrder::getStatus, RepairOrderStatus.COMPLETED)
                .set(RepairOrder::getAcceptTime, new Date());

        boolean updated = this.update(wrapper);
        if (!updated) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "当前工单状态不可验收");
        }
    }

    /**
     * 校验租约是否有效且归属当前用户。
     * 规则：证件号一致 + 租约状态在“有效入住态” + 未过期。
     */
    private LeaseAgreement getValidLeaseAgreement(Long userId, Long leaseAgreementId) {
        LeaseAgreement leaseAgreement = leaseAgreementService.getById(leaseAgreementId);
        if (leaseAgreement == null) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约不存在");
        }

        UserInfo userInfo = userInfoService.getById(userId);
        if (userInfo == null || userInfo.getIdentificationNumber() == null
                || userInfo.getIdentificationNumber().trim().isEmpty()) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "用户证件信息缺失");
        }

        if (!userInfo.getIdentificationNumber().equals(leaseAgreement.getIdentificationNumber())) {
            throw new LeaseException(ResultCodeEnum.ILLEGAL_REQUEST.getCode(), "租约不属于当前用户");
        }

        // 租约状态必须是有效入住态
        if (leaseAgreement.getStatus() == null
                || !LeaseStatus.getOccupiedStatuses().contains(leaseAgreement.getStatus())) {
            throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约状态无效");
        }

        // 若租期已到期，不允许报修（按日期判断；结束日当天允许报修）
        if (leaseAgreement.getLeaseEndDate() != null) {
            LocalDate today = LocalDate.now(ZoneId.systemDefault());
            LocalDate leaseEndDate = leaseAgreement.getLeaseEndDate()
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            if (leaseEndDate.isBefore(today)) {
                throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "租约已到期，无法发起报修");
            }
        }

        return leaseAgreement;
    }
}
