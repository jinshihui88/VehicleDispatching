package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 车端指令表（对应数据库表 {@code t_vehicle_command}）。
 */
@Data
@TableName("t_vehicle_command")
public class VehicleCommandEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 车辆ID。 */
    private Long vehicleId;

    /** 调度任务ID。 */
    private Long taskId;

    /** 订单ID。 */
    private Long orderId;

    /** 指令类型。 */
    private String commandType;

    /** 指令状态。 */
    private String commandStatus;

    /** 指令载荷JSON。 */
    private String payloadJson;

    /** 失败原因。 */
    private String failReason;

    /** 下发时间。 */
    private LocalDateTime issuedAt;

    /** 车端拉取时间。 */
    private LocalDateTime deliveredAt;

    /** 确认时间。 */
    private LocalDateTime ackedAt;

    /** 失败时间。 */
    private LocalDateTime failedAt;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
