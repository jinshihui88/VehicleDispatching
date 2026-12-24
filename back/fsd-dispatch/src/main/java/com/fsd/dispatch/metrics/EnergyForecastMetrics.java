package com.fsd.dispatch.metrics;

import com.fsd.dispatch.service.EnergyForecastService.ForecastAvailability;
import com.fsd.dispatch.service.EnergyForecastService.ForecastStatus;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 预测不可用与错峰回退的可观测出口：计数器 {@code vehicledispatching.energy_forecast.availability{park,state}}
 * 持续非 FRESH 即日作业失效（按速率告警）；同一 (park,state) 限速 2 分钟一条 WARN，内容见 {@link ForecastStatus#explain()}。
 * 基数有界：状态枚举 5 × 园区数。
 */
@Component
public class EnergyForecastMetrics {

    private static final Logger log = LoggerFactory.getLogger(EnergyForecastMetrics.class);

    static final String AVAILABILITY_METRIC = "vehicledispatching.energy_forecast.availability";

    static final String FLAT_PROFILE_METRIC = "vehicledispatching.energy_forecast.flat_profile";

    private static final Duration WARN_INTERVAL = Duration.ofMinutes(2);

    private final MeterRegistry registry;
    private final Map<String, Instant> lastWarnAt = new ConcurrentHashMap<>();

    public EnergyForecastMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    /** 记录一次可用性解析；FRESH 只进计数器不打日志；@return 是否产出 WARN。 */
    public boolean observe(Long parkId, ForecastStatus status) {
        registry.counter(AVAILABILITY_METRIC,
                "park", String.valueOf(parkId),
                "state", status.availability().name()).increment();

        if (status.usable()) {
            return false;
        }
        if (!shouldWarn(parkId + "#" + status.availability())) {
            return false;
        }
        log.warn("补能预测不可用，错峰返充已回退纯阈值策略：park={} {}", parkId, status.explain());
        return true;
    }

    /** 记录"绝对阈值已过但当日剖面太平"：判据失去区分力，需与"未触发推迟"区分；@return 是否产出 WARN。 */
    public boolean observeFlatProfile(Long parkId, ForecastStatus status) {
        registry.counter(FLAT_PROFILE_METRIC, "park", String.valueOf(parkId)).increment();
        if (!shouldWarn(parkId + "#FLAT_PROFILE")) {
            return false;
        }
        log.warn("补能高峰判据不成立：park={} 压力 {} 已过绝对阈值，但仅为当日逐小时中位的 {}x，"
                        + "低于 min-peak-pressure-ratio —— 剖面太平，按无高峰处理（不推迟返充）。{}",
                parkId, String.format("%.2f", status.pressure()),
                String.format("%.2f", status.peakRatio()), status.explain());
        return true;
    }

    /** 限速只作用于日志；计数器每次都记，否则 rate() 告警会失真。 */
    private boolean shouldWarn(String key) {
        Instant now = Instant.now();
        Instant previous = lastWarnAt.get(key);
        if (previous != null && Duration.between(previous, now).compareTo(WARN_INTERVAL) < 0) {
            return false;
        }
        lastWarnAt.put(key, now);
        return true;
    }
}
