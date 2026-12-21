package com.fsd.bootstrap.config;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 安全相关配置。
 *
 * <p>把三个鉴权拦截器按路径前缀注册到 Spring MVC，并根据
 * {@code fsd.security.cors.allowed-origins} 配置跨域规则：
 * 开放接口 → {@code /api/open/**}，车端网关 → {@code /api/vehicle-gateway/**}，
 * 管理端 → {@code /api/admin/**}。CORS 未配置白名单时不注册任何跨域映射。
 */
@Configuration
public class WebMvcSecurityConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;
    private final VehicleGatewayAuthInterceptor vehicleGatewayAuthInterceptor;
    private final OpenApiAuthInterceptor openApiAuthInterceptor;

    @Value("${fsd.security.cors.allowed-origins:}")
    private String allowedOrigins;

    /**
     * 构造注入三个鉴权拦截器。
     *
     * @param adminAuthInterceptor          管理端接口鉴权拦截器
     * @param vehicleGatewayAuthInterceptor 车端网关接口鉴权拦截器
     * @param openApiAuthInterceptor        开放接口鉴权与限流拦截器
     */
    public WebMvcSecurityConfig(AdminAuthInterceptor adminAuthInterceptor,
                                VehicleGatewayAuthInterceptor vehicleGatewayAuthInterceptor,
                                OpenApiAuthInterceptor openApiAuthInterceptor) {
        this.adminAuthInterceptor = adminAuthInterceptor;
        this.vehicleGatewayAuthInterceptor = vehicleGatewayAuthInterceptor;
        this.openApiAuthInterceptor = openApiAuthInterceptor;
    }

    /**
     * 按路径前缀注册三个鉴权拦截器。
     *
     * <p>各拦截器只作用于自己的路径范围，互不重叠：
     * {@code /api/open/**}、{@code /api/vehicle-gateway/**}、{@code /api/admin/**}。
     *
     * @param registry Spring MVC 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(openApiAuthInterceptor)
                .addPathPatterns("/api/open/**");
        registry.addInterceptor(vehicleGatewayAuthInterceptor)
                .addPathPatterns("/api/vehicle-gateway/**");
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/api/admin/**");
    }

    /**
     * 注册跨域（CORS）规则。
     *
     * <p>从 {@code fsd.security.cors.allowed-origins} 读取逗号分隔的来源白名单；
     * 为空或全是空白项时不注册任何跨域映射。配置了白名单时，对 {@code /api/**}
     * 允许指定来源携带凭据访问，允许的请求头覆盖管理端、开放接口、车端网关与移动端下单的鉴权头。
     *
     * @param registry Spring MVC 跨域规则注册表
     */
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
