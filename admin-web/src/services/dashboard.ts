import { request } from "./request";

export interface DashboardSummary {
  totalProducts: number;
  publishedProducts: number;
  totalOrders: number;
  pendingPaymentOrders: number;
  paidOrders: number;
  recentSevenDaysAmount: number;
  newDemandCount: number;
  pendingContactCount: number;
  totalDemandCount: number;
}

export async function getDashboardSummary(): Promise<DashboardSummary> {
  return request.get("/admin/dashboard/summary");
}
