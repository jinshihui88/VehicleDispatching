package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 换电会话（对应数据库表 {@code t_battery_swap_session}）。
 */
@Data
@TableName("t_battery_swap_session")
public class BatterySwapSessionEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 车辆ID。 */
    private Long vehicleId;

    /** 换电柜ID。 */
    private Long cabinetId;

    /** 园区ID。 */
    private Long parkId;

    /** IN_PROGRESS/COMPLETED/CANCELLED。 */
    private String status;

    /** 开始时间。 */
    private LocalDateTime startedAt;

    /** 结束时间。 */
    private LocalDateTime finishedAt;

    /** 创建时间。 */
    private LocalDateTime createdAt;
}
