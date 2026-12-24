package com.fsd.dispatch.event;

import com.fsd.dispatch.config.DispatchMessagingConfig;
import com.fsd.dispatch.integration.WebhookDeliveryService;
import com.rabbitmq.client.Channel;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * webhook 事件消费：手动 ack + 先投递成功后落幂等标记 + 同段 try 内失败显式 basicNack(requeue=false)。
 * 手动模式下容器不结算投递标签，未 nack 会挂成 unacked 既不进 DLQ 也不重投。
 * 投递失败由 {@link WebhookDeliveryService#deliver} 抛出；标记写失败进 DLQ，人工重放可能收到重复通知（at-least-once）。
 */
@Component
public class WebhookDispatchListener {

    private static final Logger log = LoggerFactory.getLogger(WebhookDispatchListener.class);

    private final WebhookDeliveryService webhookDeliveryService;
    private final DispatchEventConsumeIdempotencyService consumeIdempotencyService;

    public WebhookDispatchListener(WebhookDeliveryService webhookDeliveryService,
                                   DispatchEventConsumeIdempotencyService consumeIdempotencyService) {
        this.webhookDeliveryService = webhookDeliveryService;
        this.consumeIdempotencyService = consumeIdempotencyService;
    }

    @RabbitListener(queues = DispatchMessagingConfig.DISPATCH_WEBHOOK_QUEUE, ackMode = "MANUAL")
    public void onEvent(DispatchDomainEvent event, Channel channel,
                        @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        if (event == null || event.getEventId() == null || event.getEventId().isBlank()) {
            log.warn("Ignore webhook event without eventId");
            channel.basicAck(deliveryTag, false);   // 无主消息：ack 丢掉，别 nack 成热循环
            return;
        }
        if (process(event)) {
            channel.basicAck(deliveryTag, false);
            return;
        }
        // requeue=false ⇒ 进 DLQ（fsd.dispatch.webhook.dlq）等人处置，既不热循环也不丢。
        channel.basicNack(deliveryTag, false, false);
    }

    /** {@code false} = 这次没能交付，必须让消息进 DLQ；异常一律在这里变成结论，不外溢。 */
    private boolean process(DispatchDomainEvent event) {
        try {
            if (consumeIdempotencyService.isConsumed(event.getEventId())) {
                log.info("Ignore duplicate webhook dispatch event, eventId={}", event.getEventId());
                return true;
            }
            webhookDeliveryService.deliver(event);
        } catch (RuntimeException ex) {
            log.error("Webhook consumption failed, sending to DLQ. eventId={}", event.getEventId(), ex);
            return false;
        }
        // 标记放在投递之后：进程若在 deliver 前崩溃，消息仍在队列里可重投，不会被判成重复而消失。
        try {
            consumeIdempotencyService.markConsumed(event.getEventId());
        } catch (RuntimeException ex) {
            log.error("Webhook delivered but idempotency mark failed, sending to DLQ. eventId={}",
                    event.getEventId(), ex);
            return false;
        }
        return true;
    }
}
