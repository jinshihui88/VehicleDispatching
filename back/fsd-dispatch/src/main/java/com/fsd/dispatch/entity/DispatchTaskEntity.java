package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 调度任务表（对应数据库表 {@code t_dispatch_task}）。
 */
@Data
@TableName("t_dispatch_task")
public class DispatchTaskEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 调度任务号。 */
    private String taskNo;

    /** 订单ID。 */
    private Long orderId;

    /** 车辆ID。 */
    private Long vehicleId;

    /** 派单方式。 */
    private String dispatchType;

    /** 任务状态。 */
    private String status;

    /** 失败原因编码。 */
    private String failReasonCode;

    /** 失败原因说明。 */
    private String failReasonMsg;

    /** 派单时间。 */
    private LocalDateTime assignTime;

    /** 执行开始时间。 */
    private LocalDateTime startTime;

    /** 执行完成时间。 */
    private LocalDateTime finishTime;

    /** 任务完成时的高峰模式状态：NORMAL/PEAK。 */
    private String peakModeAtFinish;

    /** 是否人工处理任务。 */
    private Integer manualFlag;

    /** 重试次数。 */
    private Integer retryCount;

    /** 备注。 */
    private String remark;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;


    /** 逻辑删除标记。 */
    private Integer deleted;
}
