package com.fsd.dispatch.infra;

import io.lettuce.core.metrics.MicrometerCommandLatencyRecorder;
import io.lettuce.core.metrics.MicrometerOptions;
import io.lettuce.core.resource.ClientResources;
import io.lettuce.core.resource.DefaultClientResources;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Lettuce 命令延迟接入 Micrometer：暴露 {@code lettuce.command.latency*} 供压测观测 Redis RTT。
 * 复用 Spring Boot 自动装配的 {@link ClientResources}；lettuce-core 6.3.2 须用 {@link MicrometerOptions}。
 */
@Configuration
public class RedisObservabilityConfig {

    @Bean
    public ClientResources clientResources(MeterRegistry registry) {
        return DefaultClientResources.builder()
                .commandLatencyRecorder(new MicrometerCommandLatencyRecorder(
                        registry, MicrometerOptions.builder().enable().build()))
                .build();
    }
}
