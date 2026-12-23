import request from '@/utils/request'
import type { ApiResponse } from '@/types/api'
import type { AdminReportSchedule, ScheduleExecutionHistoryResponse, ScheduleExecutionRecord } from '@/types/reportSchedule'

export function fetchReportSchedules(parkId?: number) {
  return request.get<any, ApiResponse<AdminReportSchedule[]>>('/admin/report-schedules', { params: { parkId } })
}

export function upsertReportSchedule(payload: AdminReportSchedule, parkId?: number) {
  return request.post<any, ApiResponse<AdminReportSchedule>>('/admin/report-schedules', payload, { params: { parkId } })
}

export function deleteReportSchedule(id: number, parkId?: number) {
  return request.delete<any, ApiResponse<void>>(`/admin/report-schedules/${id}`, { params: { parkId } })
}

/**
 * V5-S4: 获取计划执行历史。
 * 后端暂未提供该端点：静默探测并返回空记录（不伪造执行结果），由页面展示空态。
 */
export async function fetchScheduleExecutionHistory(
  scheduleId: number,
): Promise<ApiResponse<ScheduleExecutionHistoryResponse>> {
  try {
    return await request.get<any, ApiResponse<ScheduleExecutionHistoryResponse>>(
      `/admin/report-schedules/${scheduleId}/executions`,
      { skipErrorToast: true },
    )
  } catch {
    return {
      success: true,
      code: 'SUCCESS',
      message: 'NOT_IMPLEMENTED',
      data: { total: 0, records: [] },
    }
  }
}

/**
 * V5-S4: 立即触发计划执行。
 * 后端暂未提供该端点：不伪造成功，直接抛出由调用方提示。
 */
export async function triggerScheduleExecution(
  scheduleId: number,
): Promise<ApiResponse<ScheduleExecutionRecord>> {
  return request.post<any, ApiResponse<ScheduleExecutionRecord>>(
    `/admin/report-schedules/${scheduleId}/trigger`,
    undefined,
    { skipErrorToast: true },
  )
}
