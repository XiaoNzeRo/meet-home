package com.jxufe.nzy.lease.web.app.service.ai.tool;

import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import com.jxufe.nzy.lease.model.entity.UserInfo;
import com.jxufe.nzy.lease.web.app.dto.repair.RepairApplyDto;
import com.jxufe.nzy.lease.web.app.service.FileService;
import com.jxufe.nzy.lease.web.app.service.RepairOrderService;
import com.jxufe.nzy.lease.web.app.service.UserInfoService;
import com.jxufe.nzy.lease.web.app.service.ai.context.RepairAiContextStore;
import com.jxufe.nzy.lease.web.app.vo.ai.RepairLeaseOptionAiVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairLeaseOptionVo;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AI 报修工具：创建报修工单。
 */
@Component
public class RepairTools {

    private final RepairAiContextStore contextStore;
    private final FileService fileService;
    private final RepairOrderService repairOrderService;
    private final UserInfoService userInfoService;

    public RepairTools(RepairAiContextStore contextStore,
                       FileService fileService,
                       RepairOrderService repairOrderService,
                       UserInfoService userInfoService) {
        this.contextStore = contextStore;
        this.fileService = fileService;
        this.repairOrderService = repairOrderService;
        this.userInfoService = userInfoService;
    }

    /**
     * 查询当前用户有效租约选项（listValidRepairLeases）。
     * 用于代报修场景中用户未提供租约ID时，先展示候选租约供选择。
     */
    @Tool("""
            查询当前用户有效租约选项（listValidRepairLeases）。
            参数说明：userId-用户ID（必填）。
            返回字段：leaseAgreementId、公寓名称、房间号、租约起止日期、租约状态名称。
            可用于代报修场景中用户未提供租约ID时先查询并选择租约。
            """)
    public List<RepairLeaseOptionAiVo> listValidRepairLeases(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }

        List<RepairLeaseOptionVo> options = repairOrderService.listLeaseOptionsByUser(userId);
        if (options == null || options.isEmpty()) {
            return Collections.emptyList();
        }

        return options.stream().map(option -> {
            RepairLeaseOptionAiVo aiOption = new RepairLeaseOptionAiVo();
            aiOption.setLeaseAgreementId(option.getLeaseAgreementId());
            aiOption.setApartmentName(option.getApartmentName());
            aiOption.setRoomNumber(option.getRoomNumber());
            aiOption.setLeaseStartDate(option.getLeaseStartDate());
            aiOption.setLeaseEndDate(option.getLeaseEndDate());
            aiOption.setLeaseStatusName(option.getLeaseStatusName());
            return aiOption;
        }).collect(Collectors.toList());
    }

    /**
     * 创建报修工单（createRepairOrder）。
     * 参数说明：userId-用户ID（必填），leaseAgreementId-租约ID（必填），
     * preferredVisitTime-期望上门时间(yyyy-MM-dd HH:mm:ss)（必填），
     * description-问题描述（必填），contactName-联系人姓名（可选），contactPhone-联系人电话（可选）。
     */
    @Tool("""
            创建报修工单（createRepairOrder）。
            参数说明：userId-用户ID（必填），leaseAgreementId-租约ID（必填），
            preferredVisitTime-期望上门时间格式为yyyy-MM-dd HH:mm:ss（必填），
            description-问题描述（必填），contactName-联系人姓名（可选），contactPhone-联系人电话（可选）
            """)
    public String createRepairOrder(Long userId,
                                    Long leaseAgreementId,
                                    String preferredVisitTime,
                                    String description,
                                    String contactName,
                                    String contactPhone) {
        try {
            // 1) 参数校验
            if (userId == null) {
                return "报修失败：用户ID不能为空";
            }
            if (leaseAgreementId == null) {
                return "报修失败：租约不能为空，请先选择有效租约";
            }
            if (!StringUtils.hasText(preferredVisitTime)) {
                return "报修失败：期望上门时间不能为空，请提供 yyyy-MM-dd HH:mm:ss 格式";
            }
            if (!StringUtils.hasText(description)) {
                return "报修失败：问题描述不能为空，请确认描述内容";
            }

            Date preferredDate;
            try {
                preferredDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(preferredVisitTime.trim());
            } catch (Exception e) {
                return "报修失败：上门时间格式不正确，请使用 yyyy-MM-dd HH:mm:ss";
            }

            // 2) 读取上下文：类别 + 图片
            RepairAiContextStore.RepairContext context = contextStore.getContext(userId);
            if (context == null || context.getSuggestion() == null
                    || context.getSuggestion().getCategoryId() == null) {
                return "报修失败：未找到识别的故障类别，请先上传图片获取类别建议";
            }
            if (context.getImages() == null || context.getImages().isEmpty()) {
                return "报修失败：未找到报修图片，请重新上传";
            }

            // 3) 处理联系人信息（为空则回填用户默认信息）
            if (!StringUtils.hasText(contactName) || !StringUtils.hasText(contactPhone)) {
                UserInfo userInfo = userInfoService.getById(userId);
                if (userInfo == null) {
                    throw new LeaseException(ResultCodeEnum.DATA_ERROR.getCode(), "用户信息不存在");
                }
                if (!StringUtils.hasText(contactName)) {
                    contactName = StringUtils.hasText(userInfo.getNickname())
                            ? userInfo.getNickname()
                            : userInfo.getPhone();
                }
                if (!StringUtils.hasText(contactPhone)) {
                    contactPhone = userInfo.getPhone();
                }
            }

            if (!StringUtils.hasText(contactName) || !StringUtils.hasText(contactPhone)) {
                return "报修失败：联系人信息不完整，请补充姓名和电话";
            }

            // 4) 上传图片到 MinIO，获取 URL 列表
            List<String> imageUrls = new ArrayList<>();
            for (RepairAiContextStore.RepairImagePayload image : context.getImages()) {
                String url = fileService.upload(image.getBase64(), image.getOriginalFilename());
                imageUrls.add(url);
            }

            // 5) 创建报修工单
            RepairApplyDto applyDto = new RepairApplyDto();
            applyDto.setLeaseAgreementId(leaseAgreementId);
            applyDto.setCategoryId(context.getSuggestion().getCategoryId());
            applyDto.setDescription(description.trim());
            applyDto.setImageUrls(imageUrls);
            applyDto.setPreferredVisitTime(preferredDate);
            applyDto.setContactName(contactName.trim());
            applyDto.setContactPhone(contactPhone.trim());

            repairOrderService.applyRepair(userId, applyDto);

            // 6) 清理上下文
            contextStore.clear(userId);

            return "报修已提交成功！请前往“我的报修”查看进度。";
        } catch (LeaseException e) {
            return "报修失败：" + e.getMessage();
        } catch (Exception e) {
            return "报修失败：请稍后重试或联系客服";
        }
    }
}
