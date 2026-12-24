package com.fsd.common.enums;

/**
 * Structured auto-assign failure codes (P2-07).
 */
public enum DispatchAssignFailReason {
    NO_VEHICLE,
    LOW_SOC,
    /** SOC 够但维保/车型/车队池/配送区/载重等约束均不满足；与 LOW_SOC 拆开以免失败原因分布失真。 */
    NO_MATCHING_VEHICLE,
    UNREACHABLE,
    /** 取货点落在人工挂起的管制/暂停区；与 UNREACHABLE（路网不连通）区分，避免排查方向被带偏。 */
    ZONE_PAUSED,
    HUB_CAPACITY_FULL,
    ROUTE_OCCUPANCY_FULL,
    CONFLICT,
    /** 遥测过期或缺失：数据年龄超过统一阈值，禁止派车（路线图 5.1）。 */
    TELEMETRY_STALE
}
