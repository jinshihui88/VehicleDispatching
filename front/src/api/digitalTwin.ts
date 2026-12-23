import request from '@/utils/request'
import type { ApiResponse } from '@/types/api'
import type {
  DigitalTwinComparisonResult,
  DigitalTwinSimulateResult,
  DigitalTwinSnapshot,
} from '@/types/phase10'

export function getDigitalTwinSnapshot(parkId?: number | null) {
  const params: Record<string, number> = {}
  if (parkId != null && Number.isFinite(parkId) && parkId > 0) {
    params.parkId = parkId
  }
  return request.get<any, ApiResponse<DigitalTwinSnapshot>>('/admin/digital-twin/snapshot', { params })
}

export function simulateDigitalTwin(data: {
  parkId?: number | null
  scenario: string
  pendingTaskCount?: number
  speed?: number
  orderInterval?: number
  vehicleCount?: number
}) {
  return request.post<any, ApiResponse<DigitalTwinSimulateResult>>('/admin/digital-twin/simulate', data)
}

/**
 * A/B 对比仿真。
 * 后端暂未提供 `/admin/digital-twin/compare`：并行调用两次 `/simulate`，在前端汇总为对比结果，
 * 指标胜负口径与页面逐行比较保持一致（效率/完成单数越高越好，等待/SOC/耗时越低越好）。
 */
export async function compareSimulateDigitalTwin(data: {
  parkId?: number | null
  scenarioA: string
  paramsA: { speed: number; orderInterval: number; vehicleCount: number }
  scenarioB: string
  paramsB: { speed: number; orderInterval: number; vehicleCount: number }
  pendingTaskCount?: number
}): Promise<ApiResponse<DigitalTwinComparisonResult>> {
  const base = { parkId: data.parkId, pendingTaskCount: data.pendingTaskCount }
  const [resA, resB] = await Promise.all([
    simulateDigitalTwin({ ...base, scenario: data.scenarioA, ...data.paramsA }),
    simulateDigitalTwin({ ...base, scenario: data.scenarioB, ...data.paramsB }),
  ])
  const ra = resA.data
  const rb = resB.data

  let winsA = 0
  let winsB = 0
  const judge = (a: number | undefined, b: number | undefined, higherIsBetter: boolean) => {
    if (typeof a !== 'number' || typeof b !== 'number' || a === b) return
    if ((a > b) === higherIsBetter) winsA += 1
    else winsB += 1
  }
  judge(ra.dispatchEfficiency, rb.dispatchEfficiency, true)
  judge(ra.completedOrders, rb.completedOrders, true)
  judge(ra.avgWaitTime, rb.avgWaitTime, false)
  judge(ra.socConsumption, rb.socConsumption, false)
  judge(ra.estimatedMinutes, rb.estimatedMinutes, false)

  const winner: 'A' | 'B' | 'TIE' = winsA === winsB ? 'TIE' : winsA > winsB ? 'A' : 'B'
  const describe = (name: string, r: DigitalTwinSimulateResult) => {
    const parts: string[] = [`预估 ${r.estimatedMinutes} 分钟`]
    if (typeof r.dispatchEfficiency === 'number') parts.push(`派车效率 ${r.dispatchEfficiency}%`)
    if (typeof r.avgWaitTime === 'number') parts.push(`平均等待 ${r.avgWaitTime} 分钟`)
    if (typeof r.completedOrders === 'number') parts.push(`完成 ${r.completedOrders} 单`)
    return `${name}（${parts.join(' · ')}）`
  }
  const overallRecommendation =
    winner === 'TIE'
      ? `两方案综合表现接近（${winsA} : ${winsB}），建议结合现场运力选择。${describe('方案A', ra)}；${describe('方案B', rb)}`
      : `方案 ${winner} 综合更优（${Math.max(winsA, winsB)} : ${Math.min(winsA, winsB)}）。${
          winner === 'A' ? describe('方案A', ra) : describe('方案B', rb)
        }`

  return {
    success: true,
    code: 'SUCCESS',
    message: 'OK',
    data: {
      scenarioA: { scenario: data.scenarioA, params: data.paramsA, result: ra },
      scenarioB: { scenario: data.scenarioB, params: data.paramsB, result: rb },
      winner,
      overallRecommendation,
    },
  }
}