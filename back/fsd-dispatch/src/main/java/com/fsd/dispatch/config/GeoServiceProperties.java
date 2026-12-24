package com.fsd.dispatch.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** PostGIS 地理服务配置：默认关闭走 {@code GeoPolygonUtils} 手算；开启后失败自动降级回手算（已验证 100% 一致）。 */
@Data
@Component
@ConfigurationProperties(prefix = "fsd.geo-service")
public class GeoServiceProperties {

    /** PostGIS 地理服务总开关，默认关闭。 */
    private boolean enabled = false;

    /** 服务基址。 */
    private String baseUrl = "http://127.0.0.1:8090";

    /** 单次请求超时（毫秒）。超时即降级，不拖慢派单热路径。 */
    private long timeoutMs = 200L;

    /** 最近站点召回的默认半径（米）。 */
    private double defaultRadiusM = 5000.0D;

    /** 连续失败多少次后临时熔断、直接走本地手算。0 表示不熔断。 */
    private int circuitBreakAfter = 3;

    /** 熔断冷却时间（毫秒），冷却后半开重试一次。 */
    private long circuitCooldownMs = 30_000L;
}
