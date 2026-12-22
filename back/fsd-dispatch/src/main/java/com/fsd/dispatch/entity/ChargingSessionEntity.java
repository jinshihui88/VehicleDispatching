package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 充电会话表（对应数据库表 {@code t_charging_session}）。
 */
@Data
@TableName("t_charging_session")
public class ChargingSessionEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 园区ID。 */
    private Long parkId;

    /** 车辆ID。 */
    private Long vehicleId;

    /** 充电桩ID。 */
    private Long chargingPileId;

    /** 车位ID。 */
    private Long parkingSlotId;

    /** ACTIVE/COMPLETED。 */
    private String sessionStatus;

    /** 开始SOC。 */
    private Integer startSoc;

    /** 结束SOC。 */
    private Integer endSoc;

    /** 开始时间。 */
    private LocalDateTime startTime;

    /** 结束时间。 */
    private LocalDateTime endTime;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;


    /** 逻辑删除标记。 */
    private Integer deleted;
}
