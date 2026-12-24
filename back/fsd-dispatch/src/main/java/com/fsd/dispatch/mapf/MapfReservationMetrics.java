package com.fsd.dispatch.mapf;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * MAPF 预约结果计数器，result 取值：reserved（已预约）/ conflict（重规划用尽后返回未预约路线）/ disabled（未启用）。
 * 三者之和为 planAndReserve 总调用数，可用于计算冲突率。
 */
@Component
public class MapfReservationMetrics {

    static final String RESERVATION_METRIC = "vehicledispatching.mapf.reservation";

    private final MeterRegistry registry;

    public MapfReservationMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    public void reserved() {
        registry.counter(RESERVATION_METRIC, "result", "reserved").increment();
    }

    public void conflict() {
        registry.counter(RESERVATION_METRIC, "result", "conflict").increment();
    }

    public void disabled() {
        registry.counter(RESERVATION_METRIC, "result", "disabled").increment();
    }
}
