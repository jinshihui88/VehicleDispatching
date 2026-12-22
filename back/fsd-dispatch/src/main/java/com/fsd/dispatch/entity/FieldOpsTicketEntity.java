package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 现场运维工单（对应数据库表 {@code t_field_ops_ticket}）。
 */
@Data
@TableName("t_field_ops_ticket")
public class FieldOpsTicketEntity {

    /** 主键 ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联的调度异常 ID。 */
    private Long exceptionId;

    /** 指派的处理人用户 ID。 */
    private Long assigneeUserId;

    /** OPEN/IN_PROGRESS/DONE。 */
    private String status;

    /** 处理备注。 */
    private String notes;

    /** 创建人。 */
    private String createdBy;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
