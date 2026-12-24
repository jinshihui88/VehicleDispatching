package com.fsd.dispatch.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;

/** 派单任务锁指标：以 Micrometer 仪表为唯一存储，面板三个数（count/max/avg）由 Timer 派生。 */
@Component
public class DispatchLockMetrics {

    private final Counter acquireFailure;
    private final Timer heldDuration;
    /** P1-3 仪表化：acquire（SET NX）的 Redis 往返耗时——单次尝试锁的"等待"就是这次 RTT。 */
    private final Timer acquireLatency;
    private final Timer releaseLatency;

    public DispatchLockMetrics(MeterRegistry registry) {
        acquireFailure = Counter.builder("vehicledispatching.dispatch.lock.acquire.failed")
                .description("Task lock acquisitions rejected because the task is already locked")
                .register(registry);
        heldDuration = Timer.builder("vehicledispatching.dispatch.lock.held")
                .description("How long dispatch task locks are held")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
        acquireLatency = Timer.builder("vehicledispatching.dispatch.lock.acquire.latency")
                .description("Redis roundtrip of task lock acquisition (SET NX)")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
        releaseLatency = Timer.builder("vehicledispatching.dispatch.lock.release.latency")
                .description("Redis roundtrip of task lock release (compare-and-del script)")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
    }

    public void recordAcquireFailure() {
        acquireFailure.increment();
    }

    public void recordHeldDuration(Duration duration) {
        long durationMs = Math.max(0L, duration.toMillis());
        heldDuration.record(durationMs, TimeUnit.MILLISECONDS);
    }

    public void recordAcquireLatency(Duration duration) {
        acquireLatency.record(duration);
    }

    public void recordReleaseLatency(Duration duration) {
        releaseLatency.record(duration);
    }

    public long getAcquireFailureCount() {
        return (long) acquireFailure.count();
    }

    public long getHeldDurationCount() {
        return heldDuration.count();
    }

    public long getAverageHeldDurationMs() {
        long count = heldDuration.count();
        if (count == 0) {
            return 0L;
        }
        long totalMs = TimeUnit.NANOSECONDS.toMillis((long) heldDuration.totalTime(TimeUnit.NANOSECONDS));
        return totalMs / count;
    }

    public long getMaxHeldDurationMs() {
        return (long) heldDuration.max(TimeUnit.MILLISECONDS);
    }
}
