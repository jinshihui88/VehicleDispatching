package com.fsd.dispatch.config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "fsd.park")
public class ParkPilotProperties {

    private boolean enabled = true;

    private String defaultParkCode = "DEFAULT";

    private Integer width = 1200;

    private Integer height = 800;

    private Integer minZoom = -1;

    private Integer maxZoom = 3;

    private BigDecimal vehicleSpeedPxPerSecond = new BigDecimal("8");

    private String xFieldAlias = "currentLongitude";

    private String yFieldAlias = "currentLatitude";

    private List<StationConfig> stations = new ArrayList<>();

    private List<PointConfig> parkingSpots = new ArrayList<>();

    private List<RoadNodeConfig> roadNodes = new ArrayList<>();

    private List<RoadSegmentConfig> roadSegments = new ArrayList<>();

    private SimulationConfig simulation = new SimulationConfig();

    private GeoConfig geo = new GeoConfig();

    /** 路网寻路算法配置（A* / Dijkstra 切换，ALG-A*）。 */
    private RoutePlanConfig routePlan = new RoutePlanConfig();

    @Data
    public static class RoutePlanConfig {

        /** A* 开关（默认开）；关闭回退 Dijkstra。节点 GPS 覆盖不一致时强制回退 Dijkstra 以保证最优性。 */
        private boolean aStarEnabled = true;

        /**
         * 加权 A* 启发权重 w：f(n)=g(n)+w·h(n)。1.0 为标准 A*（保证最优）；>1.0 牺牲最优性换搜索规模，
         * 解代价上界 w×最优代价；<1.0 夹取为 1.0。
         */
        private double aStarWeight = 1.0D;

        /**
         * 路网图 JVM 缓存存活时间（毫秒）；≤0 每次全量重查（仅回滚用）。
         * 缓存避免选车热路径重复查询；代价是封路时间窗与围栏变更最多滞后一个 TTL，需过期或 invalidateGraphCache 生效。
         */
        private long graphCacheTtlMs = 60_000L;
    }

    @Data
    public static class GeoConfig {

        /** Map park schematic x/y to GCJ-02 around 叠石桥家纺产业带. */
        private boolean enabled = true;

        private BigDecimal anchorLng = new BigDecimal("121.080354");

        private BigDecimal anchorLat = new BigDecimal("31.961977");

        /** 画布米制宽/高，类型必须 BigDecimal（真值 2215.50 × 1891.50m，Integer 会因小数配置启动失败）。 */
        private BigDecimal parkWidthMeters = new BigDecimal("2215.50");

        private BigDecimal parkHeightMeters = new BigDecimal("1891.50");

        private String scenario = "ZJF_DIESHIQIAO_PILOT";

        /** Path to pilot_osm_geo.json; empty = auto-detect data/pilot_osm_geo.json */
        private String osmGeoPath = "";

        /**
         * Phase 4：4 点仿射变换参考点。至少 3 个非共线点可计算最小二乘仿射变换，
         * 替代单点锚点+均匀缩放，消除 schematic→GPS 转换的旋转/倾斜误差。
         * 验收：围栏内/外判定误差 < 10 米。
         */
        private List<GeoReferencePoint> referencePoints = new ArrayList<>();

        /**
         * 任意点下单吸附半径（米，按 GPS 大圆距离量，不按示意 px）。
         * 超半径一律拒单并给原因，不静默兜底为穿墙直线。
         */
        private double orderSnapMeters = 250D;

        /**
         * 画线/仿真路线规划源：true（默认）优先查现役 DB 路网，不通再退回老折线与手工走廊；
         * false 仅用旧 pilot_osm_geo.json（3.195 km²），留作回滚开关。
         */
        private boolean routeSourceFromGraph = true;

        /** {@code routeSourceFromGraph=true} 时用哪个园区的图规划。演示口径：单园区。 */
        private Long routePlanParkId = 1L;

        /**
         * W2-b：路线门禁总开关。{@code false}（默认）= 一条都不判，行为与今天完全一致。
         * {@code true} 且 {@code routeGateRejects=false} = <b>只度量与告警</b>，先看看会撞上多少条路线。
         */
        private boolean routeGateEnabled = false;

        /**
         * W2-b：真正把线撤掉（返回空折线 ⇒ {@code routeInvalid} ⇒ 地图不画）。
         * 依赖 {@code routeGateEnabled=true} 才生效 —— 拒单是本人看得见的行为，必须两把钥匙一起拧。
         */
        private boolean routeGateRejects = false;
    }

    @Data
    public static class GeoReferencePoint {
        /** Schematic x (与 t_park_station.coord_x 一致) */
        private BigDecimal x;
        /** Schematic y */
        private BigDecimal y;
        /** GCJ-02 经度 */
        private BigDecimal lng;
        /** GCJ-02 纬度 */
        private BigDecimal lat;
    }

    @Data
    public static class StationConfig {

        private Long id;

        private String code;

        private String name;

        private BigDecimal x;

        private BigDecimal y;

        private String area;
    }

    @Data
    public static class PointConfig {

        private String code;

        private BigDecimal x;

        private BigDecimal y;
    }

    @Data
    public static class SimulationConfig {

        private boolean enabled = true;

        /** 叠石桥地理仿真车队数量（ZJF-AV-*）。示意池 PARK-* 已随 §7.6 删除，只剩这一条池。 */
        private int geoVehicleCount = 20;

        private int maxTrailSize = 30;

        private int offlineDurationSeconds = 8;

        private double offlineProbability = 0.005D;

        /** SOC at or below this value is treated as low battery (must charge). */
        private int lowBatteryThreshold = 25;

        /** Vehicles below this SOC are excluded from auto-assign. */
        private int minAssignableBattery = 30;

        /** Target SOC before leaving the charging pile. */
        private int fullChargeLevel = 100;

        /** Battery points recovered per simulation tick while CHARGING. */
        private int chargeRatePerTick = 4;

        /** Minimum displayed SOC while discharging. */
        private int reserveBatteryFloor = 8;

        /** Busy drain: subtract 1% every N movement ticks (1 = every tick). */
        private int busyDrainIntervalTicks = 4;

        /** Idle drain probability per tick (0-1). */
        private double idleDrainProbability = 0.06D;

        /** TO_PICKUP 阶段最大时长（秒），超过后自动转入 EMERGENCY_PARKING。 */
        private int toPickupTimeoutSeconds = 300;
    }

    @Data
    public static class RoadNodeConfig {

        private String code;

        private BigDecimal x;

        private BigDecimal y;
    }

    @Data
    public static class RoadSegmentConfig {

        private String from;

        private String to;
    }
}
