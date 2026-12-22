package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 调度异常记录表（对应数据库表 {@code t_dispatch_exception_record}）。
 */
@Data
@TableName("t_dispatch_exception_record")
public class DispatchExceptionRecordEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 调度任务ID。 */
    private Long taskId;

    /** 订单ID。 */
    private Long orderId;

    /** 车辆ID。 */
    private Long vehicleId;

    /** 异常类型。 */
    private String exceptionType;

    /** 异常处理状态。 */
    private String exceptionStatus;

    /** 异常说明。 */
    private String exceptionMsg;

    /** 严重级别：INFO/WARN/ERROR/CRITICAL。 */
    private String severity;

    /** 聚合计数: 同一车辆同类异常聚合次数。 */
    private Integer aggCount;

    /** 处置动作：REASSIGN（改派）/ MARK_FAILED（标记失败）/ CLOSE（关闭）/ VEHICLE_OFFLINE（车辆离线）。 */
    private String resolveAction;

    /** 异常发生时间。 */
    private LocalDateTime occurTime;

    /** 处理完成时间。 */
    private LocalDateTime resolvedTime;

    /** 超时未处理升级为 ADMIN 的时间。 */
    private LocalDateTime escalatedAt;

    /** 处理人ID。 */
    private String resolverId;

    /** 处理备注。 */
    private String resolveRemark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
