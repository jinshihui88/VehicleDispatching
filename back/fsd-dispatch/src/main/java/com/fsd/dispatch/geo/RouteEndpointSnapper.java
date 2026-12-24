package com.fsd.dispatch.geo;

import com.fsd.dispatch.entity.RoadNodeEntity;
import com.fsd.dispatch.geo.ParkGeoTransformService.GeoPoint;
import com.fsd.dispatch.mapper.RoadNodeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

/**
 * 起终点吸附：优先用请求指定的接入节点，否则在园区 ACTIVE 节点中取最近（haversine）；
 * 超过 snapDistanceMeters 返回 null。
 */
@Service
@ConditionalOnExpression("${fsd.park.geo.enabled:true}")
public class RouteEndpointSnapper {

    private static final double DEFAULT_SNAP_THRESHOLD_METERS = 50D;

    private final RoadNodeMapper roadNodeMapper;

    public RouteEndpointSnapper(RoadNodeMapper roadNodeMapper) {
        this.roadNodeMapper = roadNodeMapper;
    }

    /** 将 GCJ-02 坐标吸附到最近道路节点；accessNodeCode 非空时直接返回；snapDistanceMeters 默认 50m；无法吸附返回 null。 */
    public SnapResult snapToRoadNode(GeoPoint point, Long parkId, String accessNodeCode,
                                      Double snapDistanceMeters) {
        if (point == null) {
            return null;
        }

        double threshold = snapDistanceMeters != null ? snapDistanceMeters : DEFAULT_SNAP_THRESHOLD_METERS;

        // 1. 若已指定接入节点，直接使用
        if (accessNodeCode != null && !accessNodeCode.isBlank()) {
            RoadNodeEntity node = findByCode(parkId, accessNodeCode);
            if (node != null && node.getCoordLng() != null && node.getCoordLat() != null) {
                double distance = GeoPolygonUtils.haversineMeters(point,
                        new GeoPoint(node.getCoordLng(), node.getCoordLat()));
                return new SnapResult(node.getNodeCode(),
                        new GeoPoint(node.getCoordLng(), node.getCoordLat()),
                        distance, distance <= threshold);
            }
        }

        // 2. 在园区内查找最近的道路节点
        if (parkId == null) {
            return null;
        }
        LambdaQueryWrapper<RoadNodeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoadNodeEntity::getParkId, parkId)
                .eq(RoadNodeEntity::getStatus, "ACTIVE")
                .eq(RoadNodeEntity::getDeleted, 0)
                .isNotNull(RoadNodeEntity::getCoordLng)
                .isNotNull(RoadNodeEntity::getCoordLat);
        List<RoadNodeEntity> nodes = roadNodeMapper.selectList(wrapper);
        if (nodes.isEmpty()) {
            return null;
        }

        RoadNodeEntity nearest = nodes.stream()
                .min(Comparator.comparingDouble(n -> GeoPolygonUtils.haversineMeters(point,
                        new GeoPoint(n.getCoordLng(), n.getCoordLat()))))
                .orElse(null);
        if (nearest == null) {
            return null;
        }
        double distance = GeoPolygonUtils.haversineMeters(point,
                new GeoPoint(nearest.getCoordLng(), nearest.getCoordLat()));
        return new SnapResult(nearest.getNodeCode(),
                new GeoPoint(nearest.getCoordLng(), nearest.getCoordLat()),
                distance, distance <= threshold);
    }

    private RoadNodeEntity findByCode(Long parkId, String code) {
        LambdaQueryWrapper<RoadNodeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoadNodeEntity::getParkId, parkId)
                .eq(RoadNodeEntity::getNodeCode, code)
                .eq(RoadNodeEntity::getDeleted, 0)
                .last("LIMIT 1");
        return roadNodeMapper.selectOne(wrapper);
    }

    /** 吸附结果：nodeCode 道路节点、snappedPoint 吸附坐标、distanceMeters 距离、withinThreshold 是否在阈值内。 */
    public record SnapResult(String nodeCode, GeoPoint snappedPoint, double distanceMeters, boolean withinThreshold) {
    }
}
