package com.fsd.dispatch.geo;

import com.fsd.dispatch.config.ParkPilotProperties;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 路线门禁：只判空折线 / 直线来源 / 明确压建筑，不判 off-road（旧几何 bbox 仅 3.195 km²，直接判死会误伤真路线）。
 * 建筑未覆盖时 crossesBuilding=false 属弱通过。
 * 两开关分开：route-gate-enabled 仅度量告警，route-gate-rejects 才撤线。
 */
@Component
public class RoadRouteGate {

    /** 每次判定都记一笔，tag 区分过与不过的原因。 */
    public static final String METRIC = "vehicledispatching.route.gate";

    private static final Logger log = LoggerFactory.getLogger(RoadRouteGate.class);

    private final MeterRegistry registry;
    private final ParkPilotProperties properties;

    public RoadRouteGate(MeterRegistry registry, ParkPilotProperties properties) {
        this.registry = registry;
        this.properties = properties;
    }

    /**
     * @param rejected {@code true} 时调用方必须<b>别把这条线画出去</b>，并按 {@code reasonCode} 说明原因
     */
    public record Verdict(boolean rejected, String reasonCode) {
    }

    public Verdict evaluate(RoadRouteResult route, String context) {
        String reason = reasonCodeOf(route);
        registry.counter(METRIC, "outcome", reason == null ? "pass" : reason).increment();
        if (reason == null || !properties.getGeo().isRouteGateEnabled()) {
            return new Verdict(false, reason);
        }
        boolean rejects = properties.getGeo().isRouteGateRejects();
        log.warn("路线门禁命中：reason={} reject={} context={}", reason, rejects, context);
        return new Verdict(rejects, reason);
    }

    /** 不判 off-road / 不判 crossesRiver（原因见类注释）。{@code null} = 通过。 */
    public static String reasonCodeOf(RoadRouteResult route) {
        if (route == null) {
            return "ROUTE_RESULT_MISSING";
        }
        if (route.polyline().isEmpty()) {
            return "ROUTE_GEOMETRY_EMPTY";
        }
        if (route.source() == RoadRouteSource.STRAIGHT_LINE) {
            return "ROUTE_SOURCE_STRAIGHT_LINE";
        }
        if (route.crossesBuilding()) {
            return "ROUTE_CROSSES_BUILDING";
        }
        return null;
    }
}
