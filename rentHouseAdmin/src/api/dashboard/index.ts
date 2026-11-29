import http from '@/utils/http'
import { DashboardOverview } from '@/api/dashboard/types'

/**
 * @description 获取首页运营看板
 */
export function getDashboardOverview(days?: 7 | 30) {
  return http.get<DashboardOverview>(`/admin/dashboard/overview`, { days })
}
