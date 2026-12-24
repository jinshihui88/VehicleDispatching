package com.fsd.bootstrap.config;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Web MVC 安全配置：按路径注册三个鉴权拦截器，并按 fsd.security.cors.allowed-origins 配置 CORS（未配置则不注册）。 */
@Configuration
public class WebMvcSecurityConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;
    private final VehicleGatewayAuthInterceptor vehicleGatewayAuthInterceptor;
    private final OpenApiAuthInterceptor openApiAuthInterceptor;

    @Value("${fsd.security.cors.allowed-origins:}")
    private String allowedOrigins;

    /** 注入三个鉴权拦截器。 */
    public WebMvcSecurityConfig(AdminAuthInterceptor adminAuthInterceptor,
                                VehicleGatewayAuthInterceptor vehicleGatewayAuthInterceptor,
                                OpenApiAuthInterceptor openApiAuthInterceptor) {
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.vehicleGatewayAuthInterceptor = vehicleGatewayAuthInterceptor;
        this.openApiAuthInterceptor = openApiAuthInterceptor;
    }

    /** 按路径前缀注册三个互不重叠的鉴权拦截器：/api/open/**、/api/vehicle-gateway/**、/api/admin/**。 */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(openApiAuthInterceptor)
                .addPathPatterns("/api/open/**");
        registry.addInterceptor(vehicleGatewayAuthInterceptor)
                .addPathPatterns("/api/vehicle-gateway/**");
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/api/admin/**");
    }

    /** 注册 CORS：白名单来自 fsd.security.cors.allowed-origins，为空则不注册；对 /api/** 允许携带凭据访问。 */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = (allowedOrigins == null || allowedOrigins.isBlank())
                ? new String[0]
                : Arrays.stream(allowedOrigins.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toArray(String[]::new);
        if (origins.length == 0) {
            return;
        }
        // 当 allowCredentials=true 时必须使用 allowedOriginPatterns（不能用 allowedOrigins("*")）
        registry.addMapping("/api/**")
                .allowedOriginPatterns(origins)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("Content-Type", "X-Admin-Token", "X-Api-Key",
                        "X-Vehicle-Code", "X-Vehicle-Token", "X-Mobile-Api-Key")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
