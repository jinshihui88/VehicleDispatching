package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 服务位预约/锁定记录（P1-10）。
 * 防止多车同时占用同一服务位；支持预约超时自动释放。
 */
@Data
@TableName("t_station_service_position_reservation")
public class StationServicePositionReservationEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 服务位ID。 */
    private Long positionId;

    /** 所属站点ID（冗余，便于查询）。 */
    private Long stationId;

    /** 预约车辆ID。 */
    private Long vehicleId;

    /** 关联任务ID。 */
    private Long taskId;

    /** 类型：LOCK（瞬时锁）/ RESERVATION（预约） */
    private String reservationType;

    /** 状态：ACTIVE/RELEASED/EXPIRED/CANCELLED */
    private String status;

    /** 预约时间。 */
    private LocalDateTime reservedAt;

    /** 预约失效时间（NULL=永久锁定）。 */
    private LocalDateTime expiresAt;

    /** 实际释放时间。 */
    private LocalDateTime releasedAt;

    /** 释放原因：COMPLETED/TIMEOUT/CANCELLED/REASSIGN */
    private String releaseReason;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;


    /** 逻辑删除标记。 */
    private Integer deleted;
}
