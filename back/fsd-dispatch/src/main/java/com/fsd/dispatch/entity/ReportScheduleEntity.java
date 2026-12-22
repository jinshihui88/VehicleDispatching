package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 定时报表邮件（对应数据库表 {@code t_report_schedule}）。
 */
@Data
@TableName("t_report_schedule")
public class ReportScheduleEntity {

    /** 主键 ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** NULL=全园区。 */
    private Long parkId;

    /** Spring Cron 表达式。 */
    private String cronExpression;

    /** 逗号分隔邮箱。 */
    private String recipients;

    /** 是否启用（0=未启用，1=已启用）。 */
    private Integer enabled;

    /** 最后发送时间。 */
    private LocalDateTime lastSentAt;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
