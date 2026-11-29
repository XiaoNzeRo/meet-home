export interface RepairCategoryTree {
  id: number;
  name: string;
  children?: RepairCategoryTree[];
}

export interface RepairLeaseOption {
  leaseAgreementId: number;
  apartmentId: number;
  apartmentName: string;
  roomId: number;
  roomNumber: string;
  contactName: string;
  contactPhone: string;
  leaseStartDate?: string;
  leaseEndDate?: string;
  leaseStatus?: number;
  leaseStatusName?: string;
}

export interface RepairOrderItem {
  id: number;
  categoryId: number;
  categoryName: string;
  status: number;
  statusName: string;
  preferredVisitTime?: string;
  scheduledTime?: string;
  apartmentName: string;
  roomNumber: string;
  coverUrl?: string;
  createTime?: string;
}

export interface RepairOrderDetail {
  id: number;
  leaseAgreementId: number;
  apartmentId: number;
  roomId: number;
  contactName: string;
  contactPhone: string;
  categoryId: number;
  categoryName: string;
  description: string;
  preferredVisitTime?: string;
  scheduledTime?: string;
  status: number;
  statusName: string;
  auditRemark?: string;
  maintainerName?: string;
  maintainerPhone?: string;
  finishTime?: string;
  acceptTime?: string;
  apartmentName: string;
  roomNumber: string;
  imageUrls: string[];
  createTime?: string;
}

export interface RepairApplyParams {
  leaseAgreementId: number;
  categoryId: number;
  description: string;
  imageUrls: string[];
  preferredVisitTime: string;
  contactName?: string;
  contactPhone?: string;
}

export interface RepairStatusOption {
  value: number;
  label: string;
}
