package com.fsd.dispatch.geo;

import com.fsd.dispatch.geo.ParkGeoTransformService.GeoPoint;
import com.fsd.dispatch.geo.local.LocalPilotRoadGraphService;
import com.fsd.dispatch.geo.local.OsmPilotGeoRepository;
import com.fsd.dispatch.geo.local.PilotForbiddenZones;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

/**
 * 路线碰撞校验：空/零长度/顶点数 &lt; 2 折线判 invalid；按 {@link VehicleRoutingProfile} 膨胀建筑 Polygon，
 * 检查中心线、车辆包络及起终点是否在建筑内。
 */
@Service
@ConditionalOnExpression("${fsd.park.geo.enabled:true}")
public class RoadRouteCollisionValidator {

    private static final double OFF_ROAD_THRESHOLD_METERS = 45D;

    private final LocalPilotRoadGraphService localPilotRoadGraphService;
    private final OsmPilotGeoRepository osmPilotGeoRepository;

    public RoadRouteCollisionValidator(LocalPilotRoadGraphService localPilotRoadGraphService,
                                       OsmPilotGeoRepository osmPilotGeoRepository) {
        this.localPilotRoadGraphService = localPilotRoadGraphService;
        this.osmPilotGeoRepository = osmPilotGeoRepository;
    }

    /**
     * 校验路线中心线碰撞（向后兼容入口）。
     * 等价于 {@code validate(polyline, VehicleRoutingProfile.unknown(null))}。
     */
    public RoadRouteValidation validate(List<GeoPoint> polyline) {
        return validate(polyline, VehicleRoutingProfile.unknown(null));
    }

    /**
     * 校验路线中心线 + 车辆包络碰撞：空/顶点数 &lt; 2 或 &lt; 4 直接 invalid；
     * 起终点在膨胀建筑内、中心线穿建筑/河道或离路超阈值均判 invalid/crosses*。
     */
    public RoadRouteValidation validate(List<GeoPoint> polyline, VehicleRoutingProfile profile) {
        // P0-3.2 修复：空折线 / 顶点数 < 2 必须是无效，而不是有效
        if (polyline == null || polyline.isEmpty()) {
            return RoadRouteValidation.invalid(false, false, 0D);
        }
        if (polyline.size() < 2) {
            return RoadRouteValidation.invalid(false, false, 0D);
        }
        if (polyline.size() < 4) {
            double nearest = maxNearestRoadDistance(polyline);
            return RoadRouteValidation.invalid(false, false, nearest);
        }

        // P0-4.2：车辆包络膨胀（按车辆宽度 + 安全缓冲）
        double expansionBuffer = resolveExpansionBuffer(profile);

        // P0-4.2：起点/终点位于建筑物膨胀区内 → 不可执行
        boolean crossesBuilding = crossesBuilding(polyline, expansionBuffer);
        boolean crossesRiver = crossesRiver(polyline);
        double nearest = maxNearestRoadDistance(polyline);
        boolean offRoad = nearest > OFF_ROAD_THRESHOLD_METERS;

        // P0-4.2：起点或终点位于建筑内部 → 不可执行
        boolean startOrEndInsideBuilding = isStartOrEndInsideBuilding(polyline, expansionBuffer);

        if (crossesBuilding || crossesRiver || offRoad || startOrEndInsideBuilding) {
            return RoadRouteValidation.invalid(crossesBuilding, crossesRiver, nearest);
        }
        return RoadRouteValidation.valid(nearest);
    }

    public RoadRouteResult applyValidation(RoadRouteResult result) {
        return applyValidation(result, VehicleRoutingProfile.unknown(null));
    }

    /**
     * 应用碰撞校验（V43：携带 VehicleRoutingProfile）。
     * 当 source = STRAIGHT_LINE 时，强制 invalid（P0-3.1：禁止直线回退）。
     */
    public RoadRouteResult applyValidation(RoadRouteResult result, VehicleRoutingProfile profile) {
        if (result == null) {
            return result;
        }
        RoadRouteValidation validation = validate(result.polyline(), profile);
        if (result.source() == RoadRouteSource.STRAIGHT_LINE) {
            // P0-3.1：禁止 STRAIGHT_LINE 进入执行队列
            validation = RoadRouteValidation.invalid(
                    validation.crossesBuilding(),
                    validation.crossesRiver(),
                    validation.nearestRoadDistanceMeters());
        }
        return result.withValidation(validation);
    }

    private double resolveExpansionBuffer(VehicleRoutingProfile profile) {
        if (profile == null) {
            return VehicleRoutingProfile.DEFAULT_SAFETY_BUFFER_METERS;
        }
        return profile.safetyBufferMeters();
    }

    private boolean crossesBuilding(List<GeoPoint> polyline, double expansionBuffer) {
        for (int i = 1; i < polyline.size(); i++) {
            GeoPoint a = polyline.get(i - 1);
            GeoPoint b = polyline.get(i);
            for (List<GeoPoint> block : buildingBlocks()) {
                if (block.size() < 3) {
                    continue;
                }
                // V43：按车辆宽度 + 安全缓冲膨胀建筑物边界
                List<GeoPoint> expanded = expansionBuffer > 0
                        ? GeoPolygonUtils.expandPolygon(block, expansionBuffer)
                        : block;
                if (GeoPolygonUtils.segmentIntersectsPolygon(a, b, expanded)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isStartOrEndInsideBuilding(List<GeoPoint> polyline, double expansionBuffer) {
        if (polyline.isEmpty()) {
            return false;
        }
        GeoPoint start = polyline.get(0);
        GeoPoint end = polyline.get(polyline.size() - 1);
        for (List<GeoPoint> block : buildingBlocks()) {
            if (block.size() < 3) {
                continue;
            }
            List<GeoPoint> expanded = expansionBuffer > 0
                    ? GeoPolygonUtils.expandPolygon(block, expansionBuffer)
                    : block;
            if (GeoPolygonUtils.pointInPolygon(start, expanded)
                    || GeoPolygonUtils.pointInPolygon(end, expanded)) {
                return true;
            }
        }
        return false;
    }

    private List<List<GeoPoint>> buildingBlocks() {
        if (osmPilotGeoRepository.isLoaded()) {
            return osmPilotGeoRepository.buildings();
        }
        return PilotForbiddenZones.BUILDING_BLOCKS;
    }

    private boolean crossesRiver(List<GeoPoint> polyline) {
        for (int i = 1; i < polyline.size(); i++) {
            GeoPoint a = polyline.get(i - 1);
            GeoPoint b = polyline.get(i);
            for (List<GeoPoint> river : PilotForbiddenZones.RIVER_ZONES) {
                if (GeoPolygonUtils.segmentIntersectsPolygon(a, b, river)) {
                    return true;
                }
            }
        }
        return false;
    }

    private double maxNearestRoadDistance(List<GeoPoint> polyline) {
        List<List<GeoPoint>> roadSegments = localPilotRoadGraphService.allRoadSegments();
        double max = 0D;
        for (GeoPoint point : samplePoints(polyline)) {
            double nearest = nearestRoadDistanceMeters(point, roadSegments);
            if (nearest > max) {
                max = nearest;
            }
        }
        return max;
    }

    private static List<GeoPoint> samplePoints(List<GeoPoint> polyline) {
        List<GeoPoint> samples = new ArrayList<>(polyline);
        for (int i = 1; i < polyline.size(); i++) {
            GeoPoint a = polyline.get(i - 1);
            GeoPoint b = polyline.get(i);
            samples.add(midpoint(a, b));
        }
        return samples;
    }

    private static GeoPoint midpoint(GeoPoint a, GeoPoint b) {
        double lng = (a.longitude().doubleValue() + b.longitude().doubleValue()) / 2D;
        double lat = (a.latitude().doubleValue() + b.latitude().doubleValue()) / 2D;
        return PilotForbiddenZones.g(lng, lat);
    }

    private static double nearestRoadDistanceMeters(GeoPoint point, List<List<GeoPoint>> roadSegments) {
        double min = Double.MAX_VALUE;
        for (List<GeoPoint> segment : roadSegments) {
            for (int i = 1; i < segment.size(); i++) {
                double dist = GeoPolygonUtils.distancePointToSegmentMeters(
                        point, segment.get(i - 1), segment.get(i));
                if (dist < min) {
                    min = dist;
                }
            }
        }
        return min == Double.MAX_VALUE ? 0D : min;
    }
}
