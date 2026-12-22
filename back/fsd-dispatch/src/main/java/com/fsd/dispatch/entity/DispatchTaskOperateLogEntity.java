package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 调度任务操作日志表（对应数据库表 {@code t_dispatch_task_operate_log}）。
 */
@Data
@TableName("t_dispatch_task_operate_log")
public class DispatchTaskOperateLogEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 调度任务ID。 */
    private Long taskId;

    /** 操作类型。 */
    private String operateType;

    /** 变更前状态。 */
    private String beforeStatus;

    /** 变更后状态。 */
    private String afterStatus;

    /** 操作人类型。 */
    private String operatorType;

    /** 操作人ID。 */
    private String operatorId;

    /** 操作人名称。 */
    private String operatorName;

    /** 操作备注。 */
    private String operateRemark;

    /** 创建时间。 */
    private LocalDateTime createdAt;
}
