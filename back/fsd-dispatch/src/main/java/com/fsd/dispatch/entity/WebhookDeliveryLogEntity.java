package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Webhook投递日志（对应数据库表 {@code t_webhook_delivery_log}）。
 */
@Data
@TableName("t_webhook_delivery_log")
public class WebhookDeliveryLogEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订阅ID。 */
    private Long subscriptionId;

    /** 事件类型。 */
    private String eventType;

    /** 业务键。 */
    private String businessKey;

    /** HTTP状态码。 */
    private Integer httpStatus;

    /** 是否成功。 */
    private Integer success;

    /** 尝试次数。 */
    private Integer attemptNo;

    /** payload摘要。 */
    private String payloadSummary;

    /** 错误信息。 */
    private String errorMessage;

    /** 投递时间。 */
    private LocalDateTime deliveredAt;
}
