package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 调度事件 Outbox 表（可靠事件投递）（对应数据库表 {@code t_dispatch_event_outbox}）。
 */
@Data
@TableName("t_dispatch_event_outbox")
public class DispatchEventOutboxEntity {

    /** 主键 ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 事件唯一 ID。 */
    private String eventId;

    /** 事件类型。 */
    private String eventType;

    /** 业务键。 */
    private String businessKey;

    /** 序列化的事件载荷。 */
    private String payload;

    /** 发布状态：PENDING（待发布）/ PUBLISHED（已发布）/ FAILED（发布失败）。 */
    private String status;

    /** 重试次数。 */
    private Integer retryCount;

    /** 最近一次发布失败的错误信息。 */
    private String lastError;

    /** 下次重试时间。 */
    private LocalDateTime nextRetryTime;

    /** 当前发布者的租约令牌。 */
    private String claimToken;

    /** 租约获取时间。 */
    private LocalDateTime claimedAt;

    /** 租约到期时间。 */
    private LocalDateTime leaseUntil;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
