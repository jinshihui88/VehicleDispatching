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
        /**
         * SEC-01 修复：已移除静态 YAML token 映射。所有管理端认证必须
         * 通过 AdminAuthService 管理的、基于数据库的会话完成。保留该字段
         * 只是为了吸收旧的 YAML 配置项，避免老配置绑定失败，
         * 任何拦截器都不会再读取它。
         */
        private java.util.Map<String, String> tokens = new java.util.HashMap<>();
    }

    @Data
    public static class VehicleGatewaySecurity {
        private boolean enabled = true;
    }
}
