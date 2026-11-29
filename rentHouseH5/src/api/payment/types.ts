import type { PayBizType, PayOrderStatus } from "@/enums/constEnums";

// 支付订单列表项
export interface PaymentOrderItemInterface {
  id: number | string;
  orderNo: string;
  userId: string;
  leaseAgreementId: number | string;
  roomId: number | string;
  apartmentId: number | string;
  bizType: PayBizType;
  amount: number | string;
  status: PayOrderStatus;
  payChannel: number;
  payTime: string | null;
  mockTradeNo: string | null;
  remark: string | null;
  createTime: string;
  // 关联信息
  apartmentName: string;
  roomNumber: string;
  roomGraphUrl: string | null;
}

// 查询订单列表参数
export interface PaymentOrderQueryInterface {
  bizType?: PayBizType;
  status?: PayOrderStatus;
}
