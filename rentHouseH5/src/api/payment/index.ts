import http from "@/utils/http";
import { PayBizType } from "@/enums/constEnums";
import type { PayOrderStatus } from "@/enums/constEnums";
import type {
  PaymentOrderItemInterface,
  PaymentOrderQueryInterface
} from "@/api/payment/types";

/**
 * @description 创建签约首付订单
 * @param agreementId 租约ID
 */
export function createSigningRentOrder(agreementId: number | string) {
  return http.post<PaymentOrderItemInterface>(
    `/app/payment/order/createSigningRent?agreementId=${agreementId}`
  );
}

/**
 * @description 查询当前用户支付订单列表
 * @param params 查询参数
 */
export function getPaymentOrderList(params?: PaymentOrderQueryInterface) {
  return http.get<PaymentOrderItemInterface[]>(
    `/app/payment/order/list`,
    params
  );
}

/**
 * @description 查询房租相关订单列表
 * @param status 订单状态（可选）
 */
export function getRentOrderList(status?: number) {
  const params = status !== undefined ? { status } : {};
  return http.get<PaymentOrderItemInterface[]>(
    `/app/payment/order/listRentOrders`,
    params
  );
}

/**
 * @description 查询水费订单列表
 * @param status 订单状态（可选）
 */
export function getWaterOrderList(status?: PayOrderStatus) {
  const params: PaymentOrderQueryInterface = {
    bizType: PayBizType.WATER
  };
  if (status !== undefined) {
    params.status = status;
  }
  return getPaymentOrderList(params);
}

/**
 * @description 查询电费订单列表
 * @param status 订单状态（可选）
 */
export function getElectricOrderList(status?: PayOrderStatus) {
  const params: PaymentOrderQueryInterface = {
    bizType: PayBizType.ELECTRIC
  };
  if (status !== undefined) {
    params.status = status;
  }
  return getPaymentOrderList(params);
}

/**
 * @description 根据订单号查询订单详情
 * @param orderNo 订单号
 */
export function getPaymentOrderByOrderNo(orderNo: string) {
  return http.get<PaymentOrderItemInterface>(
    `/app/payment/order/getByOrderNo?orderNo=${orderNo}`
  );
}

/**
 * @description 模拟支付成功
 * @param orderNo 订单号
 */
export function mockPaySuccess(orderNo: string) {
  return http.post(`/app/payment/order/mockPaySuccess?orderNo=${orderNo}`);
}

/**
 * @description 根据租约ID获取待支付订单（不区分biz_type）
 * @param agreementId 租约ID
 */
export function getPendingOrderByAgreementId(agreementId: number | string) {
  return http.get<PaymentOrderItemInterface>(
    `/app/payment/order/getPendingByAgreementId?agreementId=${agreementId}`
  );
}
