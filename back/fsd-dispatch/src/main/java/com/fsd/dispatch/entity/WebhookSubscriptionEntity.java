package com.fsd.dispatch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Webhook 订阅（对应数据库表 {@code t_webhook_subscription}）。
 */
@Data
@TableName("t_webhook_subscription")
public class WebhookSubscriptionEntity {

    /** 主键ID。 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订阅名称。 */
    private String name;

    /** 回调地址。 */
    private String callbackUrl;

    /** 渠道类型: GENERIC/WECHAT_BOT/DINGTALK_BOT/FEISHU_BOT。 */
    private String channelType;

    /** 签名密钥。 */
    private String secretToken;

    /** 事件类型，逗号分隔。 */
    private String eventTypes;

    /** 是否启用。 */
    private Integer enabled;

    /** 连续失败次数。 */
    private Integer failureCount;

    /** 最近一次投递失败时间：熔断冷却窗口的起点（V53）。 */
    private LocalDateTime lastFailureAt;

    /** 最后投递时间。 */
    private LocalDateTime lastDeliveryAt;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 逻辑删除标记（0=未删除，1=已删除）。 */
    private Integer deleted;
}
