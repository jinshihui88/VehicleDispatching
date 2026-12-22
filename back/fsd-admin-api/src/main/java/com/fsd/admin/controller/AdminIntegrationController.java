package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminApiKeyCreateRequest;
import com.fsd.admin.dto.AdminWebhookUpsertRequest;
import com.fsd.admin.service.IntegrationAdminService;
import com.fsd.admin.vo.AdminExternalApiKeyResponse;
import com.fsd.admin.vo.AdminWebhookDeliveryLogResponse;
import com.fsd.admin.vo.AdminWebhookResponse;
import com.fsd.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/integration")
@Tag(name = "集成管理", description = "Webhook、API Key 与投递日志")
@SecurityRequirement(name = "adminToken")
public class AdminIntegrationController {

    private final IntegrationAdminService integrationAdminService;

    public AdminIntegrationController(IntegrationAdminService integrationAdminService) {
        this.integrationAdminService = integrationAdminService;
    }

    @GetMapping("/webhooks")
    @Operation(summary = "查询 Webhook 列表")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回 Webhook 列表"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<List<AdminWebhookResponse>> listWebhooks(HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(integrationAdminService.listWebhooks());
    }

    @PostMapping("/webhooks")
    @Operation(summary = "创建或更新 Webhook")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Webhook 已保存"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<AdminWebhookResponse> saveWebhook(@Valid @RequestBody AdminWebhookUpsertRequest body,
                                                         HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(integrationAdminService.saveWebhook(body));
    }

    @GetMapping("/webhooks/{id}/deliveries")
    @Operation(summary = "查询 Webhook 投递日志")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回投递日志"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<List<AdminWebhookDeliveryLogResponse>> listDeliveries(@PathVariable Long id,
                                                                             @RequestParam(defaultValue = "50") int limit,
                                                                             HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(integrationAdminService.listDeliveryLogs(id, limit));
    }

    @DeleteMapping("/webhooks/{id}")
    @Operation(summary = "删除 Webhook")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Webhook 已删除"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<Void> deleteWebhook(@PathVariable Long id, HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        integrationAdminService.deleteWebhook(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/api-keys")
    @Operation(summary = "查询外部 API Key 列表")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回 API Key 列表"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<List<AdminExternalApiKeyResponse>> listApiKeys(HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(integrationAdminService.listApiKeys());
    }

    @PostMapping("/api-keys")
    @Operation(summary = "创建外部 API Key")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "API Key 已创建"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<AdminExternalApiKeyResponse> createApiKey(@RequestBody AdminApiKeyCreateRequest body,
                                                                 HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(integrationAdminService.createApiKey(body.getKeyName(), body.getRateLimitPerMinute()));
    }

    @PostMapping("/api-keys/{id}/disable")
    @Operation(summary = "禁用 API Key")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "API Key 已禁用"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<Void> disableApiKey(@PathVariable Long id, HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        integrationAdminService.disableApiKey(id);
        return ApiResponse.success(null);
    }
}
