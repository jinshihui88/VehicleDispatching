package com.fsd.dispatch.geo;

import java.time.Duration;
import java.util.List;

/** 路线指标：总长（米）、预计行驶/等待/充电时间（秒）、风险点（节点编码）、不可达原因。 */
public record RouteMetrics(
        double totalLengthMeters,
        long estimatedTravelSeconds,
        long waitingSeconds,
        long chargingSeconds,
        List<String> riskPoints,
        RouteUnreachableReason unreachableReason,
        String unreachableDetail) {

    public static RouteMetrics empty() {
        return new RouteMetrics(0D, 0L, 0L, 0L, List.of(), null, null);
    }

    public static RouteMetrics unreachable(RouteUnreachableReason reason, String detail) {
        return new RouteMetrics(0D, 0L, 0L, 0L, List.of(), reason, detail);
    }

    public boolean isReachable() {
        return unreachableReason == null;
    }

    /** Total trip time including travel + waiting + charging. */
    public Duration totalTripDuration() {
        return Duration.ofSeconds(estimatedTravelSeconds + waitingSeconds + chargingSeconds);
    }
}
