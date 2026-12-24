package com.fsd.dispatch.integration;

/**
 * 至少有一个匹配订阅未收到投递（HTTP 失败、SSRF 拦截或熔断）时抛出，供 {@code WebhookDispatchListener} 决定 nack。
 * 在所有订阅都尝试过后才抛，逐次原因已落 {@code t_webhook_delivery_log}，此处只带聚合计数。
 */
public class WebhookDeliveryException extends RuntimeException {

    /** {@code cause} 只在异常从投递内部冒出来时带上；HTTP 失败的原因已逐条落库，不必重复。 */
    public WebhookDeliveryException(int matchedSubscriptions, int failedSubscriptions, Throwable cause) {
        super("Webhook delivery failed for " + failedSubscriptions + " of " + matchedSubscriptions
                + " matched subscriptions", cause);
    }
}
