package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 站点服务位子表（P0-5 / P1-7 / P1-10）。
 * 一个站点可配置多个服务位，避免「全部放在道路中心线上」造成排队外溢。
 */
@Data
@TableName("t_station_service_position")
public class StationServicePositionEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属站点ID。 */
    private Long stationId;

    /** 服务位编码（站内唯一）。 */
    private String positionCode;

    /** 服务位名称。 */
    private String positionName;

    /** 服务位经度（GCJ-02）。 */
    private BigDecimal coordLng;

    /** 服务位纬度（GCJ-02）。 */
    private BigDecimal coordLat;

    /** 示意图坐标X（向后兼容）。 */
    private BigDecimal coordX;

    /** 示意图坐标Y（向后兼容）。 */
    private BigDecimal coordY;

    /** 接入道路节点编码 */
    private String accessNodeCode;

    /** 服务方向：FORWARD/REVERSE/BIDIRECTIONAL */
    private String serviceDirection;

    /** V43: 到站车头朝向（度，0=北，顺时针；NULL=不限制） */
    private java.math.BigDecimal stopHeading;

    /** V43: 进入方向：FORWARD/REVERSE/LEFT/RIGHT */
    private String enterDirection;

    /** V43: 离开方向：FORWARD/REVERSE/LEFT/RIGHT */
    private String leaveDirection;

    /** 允许车辆类型（逗号分隔，NULL=全部） */
    private String allowedVehicleTypes;

    /** 服务位容量（同时停靠车辆数） */
    private Integer capacityLimit;

    /** 状态：ACTIVE/OCCUPIED/RESERVED/MAINTENANCE/OUT_OF_SERVICE */
    private String status;

    /** 当前预约车辆ID。 */
    private Long reservedVehicleId;

    /** 预约保留至（超时自动释放）。 */
    private LocalDateTime reservedUntil;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;


    /** 逻辑删除标记。 */
    private Integer deleted;
}
