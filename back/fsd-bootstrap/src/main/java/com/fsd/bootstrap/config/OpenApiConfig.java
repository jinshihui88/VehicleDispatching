package com.fsd.bootstrap.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String ADMIN_TOKEN_SCHEME = "adminToken";

    @Bean
    public OpenAPI vehicleDispatchingOpenApi(@Value("${server.port:8080}") int serverPort) {
        return new OpenAPI()
                .info(new Info()
                        .title("VehicleDispatching API")
                        .description("""
                                无人车调度平台 —— 提供管理后台、核心调度、车队网关与开放集成 API。
                                管理端接口（`/api/admin/auth/login` 除外）需要携带登录响应返回的 `X-Admin-Token` 请求头。
                                SSE 流需要先用 `X-Admin-Token` 换取短时效的一次性 ticket；请勿把长期有效的管理端令牌放在 URL 中。
                                """)
                        .version("1.0")
                        .contact(new Contact().name("VehicleDispatching").url("https://github.com/jinshihui88/VehicleDispatching"))
                        .license(new License().name("Proprietary")))
                .components(new Components()
                        .addSecuritySchemes(ADMIN_TOKEN_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-Admin-Token")
                                .description("POST /api/admin/auth/login 返回的管理端会话令牌")))
                .addServersItem(new Server().url("http://localhost:" + serverPort).description("本地环境"));
    }
}
