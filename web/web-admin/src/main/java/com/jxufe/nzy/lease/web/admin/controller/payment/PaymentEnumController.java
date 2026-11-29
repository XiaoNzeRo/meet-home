package com.jxufe.nzy.lease.web.admin.controller.payment;

import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.enums.BaseEnum;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayChannel;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import com.jxufe.nzy.lease.web.admin.vo.common.EnumOptionVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 支付相关枚举字典接口（管理端）。
 * 前端统一通过该接口获取 label，避免硬编码。
 */
@Tag(name = "支付枚举管理")
@RestController
@RequestMapping("/admin/payment")
public class PaymentEnumController {

    @Operation(summary = "获取支付业务类型枚举列表")
    @GetMapping("bizType/options")
    public Result<List<EnumOptionVo>> listBizTypeOptions() {
        return Result.ok(buildOptions(PayBizType.values()));
    }

    @Operation(summary = "获取支付订单状态枚举列表")
    @GetMapping("orderStatus/options")
    public Result<List<EnumOptionVo>> listOrderStatusOptions() {
        return Result.ok(buildOptions(PayOrderStatus.values()));
    }

    @Operation(summary = "获取支付渠道枚举列表")
    @GetMapping("payChannel/options")
    public Result<List<EnumOptionVo>> listPayChannelOptions() {
        return Result.ok(buildOptions(PayChannel.values()));
    }

    /**
     * 将 BaseEnum 转换为前端可直接使用的选项列表。
     */
    private <T extends BaseEnum> List<EnumOptionVo> buildOptions(T[] enums) {
        return Arrays.stream(enums)
                .map(item -> {
                    EnumOptionVo option = new EnumOptionVo();
                    option.setValue(item.getCode());
                    option.setLabel(item.getName());
                    return option;
                })
                .collect(Collectors.toList());
    }
}
