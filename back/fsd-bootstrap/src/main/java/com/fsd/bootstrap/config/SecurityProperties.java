package com.fsd.bootstrap.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "fsd.security")
public class SecurityProperties {

    private final AdminSecurity admin = new AdminSecurity();
    private final VehicleGatewaySecurity vehicleGateway = new VehicleGatewaySecurity();

    @Data
    public static class AdminSecurity {
        /**
         * 生产默认值：必须开启认证。仅在本地开发时通过 YAML profile 设为 false。
         * SEC-02 加固：即使设为 false，也必须显式设置 JVM 参数
         * （-Dfsd.admin.unsafe-no-auth=true）才会真正关闭。
         */
        private boolean enabled = true;
        /** 兼容旧 YAML 配置的空字段；已停用静态 token，认证统一走数据库会话（SEC-01）。 */
        private java.util.Map<String, String> tokens = new java.util.HashMap<>();
    }

    @Data
    public static class VehicleGatewaySecurity {
        private boolean enabled = true;
    }
}
