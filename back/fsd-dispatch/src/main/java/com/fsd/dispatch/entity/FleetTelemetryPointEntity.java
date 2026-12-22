package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 车队遥测历史点（对应数据库表 {@code t_fleet_telemetry_point}）。
 */
@Data
@TableName("t_fleet_telemetry_point")
public class FleetTelemetryPointEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 车辆ID。 */
    private Long vehicleId;

    /** 园区ID。 */
    private Long parkId;

    /** X坐标。 */
    private BigDecimal coordX;

    /** Y坐标。 */
    private BigDecimal coordY;

    /** 电量。 */
    private Integer soc;

    /** 记录时间。 */
    private LocalDateTime recordedAt;

    /** 创建时间。 */
    private LocalDateTime createdAt;
}
