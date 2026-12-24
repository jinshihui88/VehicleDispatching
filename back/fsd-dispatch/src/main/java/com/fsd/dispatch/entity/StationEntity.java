package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 园区站点表（对应数据库表 {@code t_station}）。
 */
@Data
@TableName("t_station")
public class StationEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属园区ID。 */
    private Long parkId;

    /** 站点编码。 */
    private String stationCode;

    /** 站点名称。 */
    private String stationName;

    /** 站点类型: PICKUP/DROPOFF/GENERAL。 */
    private String stationType;

    /** 园区坐标X。 */
    private BigDecimal coordX;

    /** 园区坐标Y。 */
    private BigDecimal coordY;

    /** GCJ-02 经度。 */
    private BigDecimal coordLng;

    /** GCJ-02 纬度。 */
    private BigDecimal coordLat;

    /** 区域标识。 */
    private String area;

    /** 状态: ACTIVE/INACTIVE。 */
    private String status;

    /** 排序。 */
    private Integer sortOrder;

    /** 枢纽/缓冲容量上限，NULL=不限。 */
    private Integer capacityLimit;

    /** 营业时间窗口，例如 "06:00-22:00" */
    private String serviceHours;

    /** 平均服务时长（秒），用于 ETA 与队列估算 */
    private Integer avgServiceSeconds;

    /** 站点接入的道路节点编码（吸附到 road_node.node_code）；NULL=未配置，需现场核验 */
    private String anchorNodeCode;

    /** 车辆到站服务方向：FORWARD/REVERSE/BIDIRECTIONAL */
    private String serviceDirection;

    /** 允许服务的车辆类型（逗号分隔，NULL=全部） */
    private String allowedVehicleTypes;

    /** 不可达原因：ROAD_CLOSED/NO_SERVICE_POSITION/VEHICLE_TYPE_NOT_ALLOWED/CAPACITY_FULL/
     * MAINTENANCE/OFFLINE/GATE_CLOSED/OUT_OF_RANGE */
    private String unreachableReason;

    /** 不可达失效时间（NULL=永久或正常） */
    private java.time.LocalDateTime unreachableUntil;

    /** V43: 站点可信度：A=公开POI核验/B=候选待核验/C=合成点 */
    private String stationConfidence;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 逻辑删除标记。 */
    private Integer deleted;
}
