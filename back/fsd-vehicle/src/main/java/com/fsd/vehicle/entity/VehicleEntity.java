package com.fsd.vehicle.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 车辆表（对应数据库表 {@code t_vehicle}）。
 */
@Data
@TableName("t_vehicle")
public class VehicleEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属园区ID。 */
    private Long parkId;

    /** 车辆编码。 */
    private String vehicleCode;

    /** 车辆名称。 */
    private String vehicleName;

    /** 车辆类型。 */
    private String vehicleType;

    /** 接入模式 SIM/REAL。 */
    private String linkMode;

    /** VDA5050 manufacturer。 */
    private String vdaManufacturer;

    /** VDA5050 serialNumber。 */
    private String vdaSerialNumber;

    /** VDA5050 interfaceName。 */
    private String vdaInterfaceName;

    /** 在线状态。 */
    private String onlineStatus;

    /** 调度状态。 */
    private String dispatchStatus;

    /** 当前任务ID。 */
    private Long currentTaskId;

    /** 当前订单ID。 */
    private Long currentOrderId;

    /** 当前纬度。 */
    private BigDecimal currentLatitude;

    /** 当前经度。 */
    private BigDecimal currentLongitude;

    /** 电量百分比。 */
    private Integer batteryLevel;

    /** 最后上报时间。 */
    private LocalDateTime lastReportTime;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 最大载重(kg) */
    private Integer maxLoadCapacity;

    /** 当前载重(kg) */
    private Integer currentLoad;

    /** 车辆宽度（厘米），用于道路宽度可用性检查 */
    private Integer widthCm;

    /** 车辆长度（厘米） */
    private Integer lengthCm;

    /** V43: 车辆高度（厘米），用于限高检查 */
    private Integer heightCm;

    /** 最小转弯半径（米），用于窄路/急弯过滤 */
    private java.math.BigDecimal turningRadiusM;

    /** 允许道路等级（逗号分隔，NULL=全部；如 ARTERIAL,SECONDARY） */
    private String allowedRoadClasses;

    /** V43: 最大速度（km/h），用于 ETA 估算 */
    private Integer maxSpeedKmh;

    /** V43: 当前速度（km/h），运行态上报 */
    private java.math.BigDecimal currentSpeedKmh;

    /** V43: 当前车头朝向（度，0=北，顺时针） */
    private java.math.BigDecimal currentHeading;

    /** V43: 人工接管状态（1=人工接管，0=自动） */
    private Integer manualOverride;

    /** V43: 紧急模式（1=紧急停车，0=正常） */
    private Integer emergencyMode;

    /** V43: 安全缓冲（米），车辆包络膨胀，用于碰撞检查 */
    private java.math.BigDecimal safetyBufferMeters;

    /** V43: 当前地图数据版本ID（关联 t_map_data_version.id） */
    private Long currentMapVersionId;

    /** 逻辑删除标记。 */
    private Integer deleted;
}
