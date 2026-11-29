package com.jxufe.nzy.lease.web.app.controller.payment;

import com.jxufe.nzy.lease.common.login.LoginUser;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import com.jxufe.nzy.lease.web.app.service.PaymentOrderService;
import com.jxufe.nzy.lease.web.app.vo.payment.PaymentOrderItemVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

@Tag(name = "支付订单接口")
@RestController
@RequestMapping("/app/payment/order")
public class PaymentOrderController {

    private final PaymentOrderService paymentOrderService;

    @Autowired
    public PaymentOrderController(PaymentOrderService paymentOrderService) {
        this.paymentOrderService = paymentOrderService;
    }

    @Operation(summary = "创建签约首付订单", description = "根据租约ID创建签约首付订单，幂等处理")
    @PostMapping("createSigningRent")
    public Result<PaymentOrderItemVo> createSigningRentOrder(@RequestParam Long agreementId) {
        LoginUser loginUser = LoginUserHolder.get();
        String userId = String.valueOf(loginUser.getUserId());

        PaymentOrderItemVo result = paymentOrderService.createSigningRentOrder(agreementId, userId);
        return Result.ok(result);
    }

    @Operation(summary = "查询当前用户支付订单列表", description = "可根据业务类型和状态筛选（传递枚举code）")
    @GetMapping("list")
    public Result<List<PaymentOrderItemVo>> listOrders(
            @RequestParam(required = false) Integer bizType,
            @RequestParam(required = false) Integer status) {
        LoginUser loginUser = LoginUserHolder.get();
        String userId = String.valueOf(loginUser.getUserId());

        PayBizType bizTypeEnum = PayBizType.parseBizType(bizType);
        PayOrderStatus statusEnum = PayOrderStatus.parseStatus(status);

        List<PaymentOrderItemVo> result = paymentOrderService.listByUserId(userId,
                bizTypeEnum,
                statusEnum);

        return Result.ok(result);
    }

    @Operation(summary = "查询房租相关订单列表", description = "包括签约首付、月租等房租相关订单")
    @GetMapping("listRentOrders")
    public Result<List<PaymentOrderItemVo>> listRentOrders(
            @RequestParam(required = false) Integer status) {
        LoginUser loginUser = LoginUserHolder.get();
        String userId = String.valueOf(loginUser.getUserId());

        PayOrderStatus statusEnum = PayOrderStatus.parseStatus(status);

        // 房租相关业务类型，后续新增类型只需要在这里追加
        List<PayBizType> rentBizTypes = Arrays.asList(
                PayBizType.SIGNING_RENT,
                PayBizType.MONTHLY_RENT
        );
        // 单次查询后在内存中过滤，减少数据库请求次数
        List<PaymentOrderItemVo> result = paymentOrderService.listByUserId(userId,
                null, statusEnum).stream()
                .filter(item -> rentBizTypes.contains(item.getBizType()))
                .collect(Collectors.toList());

        return Result.ok(result);
    }

    @Operation(summary = "根据订单号查询订单详情")
    @GetMapping("getByOrderNo")
    public Result<PaymentOrderItemVo> getByOrderNo(@RequestParam String orderNo) {
        PaymentOrderItemVo result = paymentOrderService.getDetailByOrderNo(orderNo);

        return Result.ok(result);
    }

    @Operation(summary = "模拟支付成功", description = "将订单状态置为已支付，并更新关联租约状态")
    @PostMapping("mockPaySuccess")
    public Result<Void> mockPaySuccess(@RequestParam String orderNo) {
        LoginUser loginUser = LoginUserHolder.get();
        String userId = String.valueOf(loginUser.getUserId());

        paymentOrderService.mockPaySuccess(orderNo, userId);
        return Result.ok();
    }

    @Operation(summary = "根据租约 ID 获取待支付订单", description = "返回该租约下最新的待支付订单（不区分biz_type）")
    @GetMapping("getPendingByAgreementId")
    public Result<PaymentOrderItemVo> getPendingByAgreementId(@RequestParam Long agreementId) {
        LoginUser loginUser = LoginUserHolder.get();
        String userId = String.valueOf(loginUser.getUserId());

        PaymentOrderItemVo result = paymentOrderService.getPendingByAgreementId(agreementId, userId);
        return Result.ok(result);
    }

}
