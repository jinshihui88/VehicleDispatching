package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.service.SystemHealthAdminService;
import com.fsd.admin.vo.AdminDetailedMetricsResponse;
import com.fsd.admin.vo.AdminHealthTimelineResponse;
import com.fsd.admin.vo.AdminSystemHealthResponse;
import com.fsd.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/system")
@Tag(name = "系统健康", description = "依赖组件与子系统健康快照")
@SecurityRequirement(name = "adminToken")
public class AdminSystemHealthController {

    private final SystemHealthAdminService systemHealthAdminService;

    public AdminSystemHealthController(SystemHealthAdminService systemHealthAdminService) {
        this.systemHealthAdminService = systemHealthAdminService;
    }

    @GetMapping("/health")
    @Operation(summary = "系统健康检查", description = "返回 MySQL、Redis、RabbitMQ 等依赖组件的健康状态")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回健康状态"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminSystemHealthResponse> health(HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(systemHealthAdminService.getHealth());
    }

    @GetMapping("/health/metrics")
    @Operation(summary = "系统详细指标")
    public ApiResponse<AdminDetailedMetricsResponse> metrics(HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(systemHealthAdminService.getDetailedMetrics());
    }

    @GetMapping("/health/timeline")
    @Operation(summary = "系统健康时间线")
    public ApiResponse<AdminHealthTimelineResponse> timeline(HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(AdminHealthTimelineResponse.builder()
                .items(List.of())
                .build());
    }
}
