package com.fsd.admin.vo;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

/**
 * 路线校验请求：园区路网、坐标系（GCJ02/WGS84）、起终点类型与接入节点、
 * 路线模式（REAL_ROAD/STRAIGHT_LINE）、避让项、吸附阈值及车辆通行档案。
 * allowStraightLine=false 时禁止直线回退。
 */
@Data
public class RoadRouteValidateRequest {

    private BigDecimal originLng;

    private BigDecimal originLat;

    private BigDecimal destinationLng;

    private BigDecimal destinationLat;

    /** Optional explicit polyline (GCJ-02). When empty, plans route from origin/destination. */
    private List<RoadRoutePointDto> polyline;

    // ===== V43 路线契约字段（路线图 §7.1） =====

    /** 园区ID，用于加载对应路网 */
    private Long parkId;

    /** 地图数据版本编码 */
    private String mapVersion;

    /** 坐标系：GCJ02 / WGS84（默认 GCJ02） */
    private String coordSystem;

    /** 起点类型：VEHICLE_POSITION / SERVICE_POSITION / ROAD_NODE */
    private String originType;

    /** 终点类型：PICKUP / DELIVERY / CHARGING / PARKING / SERVICE_POSITION */
    private String destinationType;

    /** 路线模式：REAL_ROAD / STRAIGHT_LINE（默认 REAL_ROAD） */
    private String routeMode;

    /** 是否允许直线回退（false=禁止 STRAIGHT_LINE 进入执行队列，P0-3.1） */
    private Boolean allowStraightLine;

    /** 是否避让建筑物（默认 true） */
    private Boolean avoidBuilding;

    /** 是否避让河道（默认 true） */
    private Boolean avoidRiver;

    /** 是否避让步行区（默认 true） */
    private Boolean avoidPedestrianZone;

    /** 起终点吸附阈值（米），超过则拒绝规划 */
    private Double snapDistanceMeters;

    /** 车辆ID，用于加载 VehicleRoutingProfile */
    private Long vehicleId;

    /** 起点接入道路节点编码（若已知） */
    private String originAccessNodeCode;

    /** 终点接入道路节点编码（若已知） */
    private String destinationAccessNodeCode;

    @Data
    public static class RoadRoutePointDto {
        private BigDecimal longitude;
        private BigDecimal latitude;
    }
}
