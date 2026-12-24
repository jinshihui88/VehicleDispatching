package com.fsd.order.dto;

import java.math.BigDecimal;

/**
 * 受理阶段解析出的可派单端点，由派单侧算好后交下单侧落库；与 {@link OrderCreateRequest} 分开以防外部自称已吸附。
 * @param pickupNodeCode / dropoffNodeCode 吸附到的路网节点（null 表示走站点）
 * @param pickupSnapMeters / dropoffSnapMeters 吸附距离（米），用于事后校准
 */
public record OrderEndpointResolution(
        String pickupNodeCode,
        String dropoffNodeCode,
        BigDecimal pickupSnapMeters,
        BigDecimal dropoffSnapMeters) {
}
