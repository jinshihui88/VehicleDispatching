package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 路线审计表（V43 / P0-3.1 / P2-11）。
 * 每次路线规划保存审计信息，支持规划路线与实际轨迹对比。
 */
@Data
@TableName("t_route_audit")
public class RouteAuditEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 路线ID（UUID 或业务编码） */
    private String routeId;

    /** 关联任务ID。 */
    private Long taskId;

    /** 关联车辆ID。 */
    private Long vehicleId;

    /** 所属园区ID。 */
    private Long parkId;

    /** 地图数据版本ID。 */
    private Long mapVersionId;

    /** 地图版本编码（冗余）。 */
    private String mapVersionCode;

    /** 路线模式：REAL_ROAD/STRAIGHT_LINE */
    private String routeMode;

    /** 路线来源：AMAP/LOCAL_GRAPH/STRAIGHT_LINE */
    private String source;

    /** 起点经度（GCJ-02）。 */
    private BigDecimal originLng;

    /** 起点纬度（GCJ-02）。 */
    private BigDecimal originLat;

    /** 终点经度（GCJ-02）。 */
    private BigDecimal destinationLng;

    /** 终点纬度（GCJ-02）。 */
    private BigDecimal destinationLat;

    /** 规划路线 polyline（GCJ-02 坐标点 JSON 数组） */
    private String plannedPolyline;

    /** 实际轨迹 polyline（运行后回填） */
    private String actualPolyline;

    /** 规划路线长度（米）。 */
    private BigDecimal plannedLengthMeters;

    /** 实际轨迹长度（米）。 */
    private BigDecimal actualLengthMeters;

    /** 最大偏航距离（米） */
    private BigDecimal deviationMeters;

    /** 重规划次数。 */
    private Integer rerouteCount;

    /** 是否经过碰撞校验（1=是） */
    private Integer collisionChecked;

    /** 是否穿越建筑（1=是）。 */
    private Integer crossesBuilding;

    /** 是否穿越河道（1=是）。 */
    private Integer crossesRiver;

    /** 不可达原因编码（RouteUnreachableReason） */
    private String unreachableReason;

    /** 状态：PLANNED/EXECUTING/COMPLETED/FAILED/DEVIATED */
    private String status;

    /** 规划时间。 */
    private LocalDateTime plannedAt;

    /** 执行开始时间。 */
    private LocalDateTime executedAt;

    /** 完成时间。 */
    private LocalDateTime completedAt;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;


    /** 逻辑删除标记。 */
    private Integer deleted;
}
