package com.fsd.dispatch.event;

public interface DispatchEventConsumeIdempotencyService {

    boolean markIfFirstConsume(String eventId);

    /** 只读判重：供"先投递、成功后落标记"的消费者使用；新消费者一律用 isConsumed + markConsumed，避免投递前崩溃导致事件静默丢失。 */
    boolean isConsumed(String eventId);

    void markConsumed(String eventId);
}
