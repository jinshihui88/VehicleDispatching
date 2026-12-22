package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthContext;
import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminAutomationRuleUpsertRequest;
import com.fsd.admin.dto.AdminDispatchRouteUpsertRequest;
import com.fsd.admin.dto.AdminPeakModeUpsertRequest;
import com.fsd.admin.service.OpsSnapshotAdminService;
import com.fsd.admin.service.VerticalAdminService;
import com.fsd.admin.vo.AdminAutomationRuleAuditResponse;
import com.fsd.admin.vo.AdminAutomationRuleResponse;
import com.fsd.admin.vo.AdminDispatchRouteResponse;
import com.fsd.admin.vo.AdminHubOverviewResponse;
import com.fsd.admin.vo.AdminOpsSnapshotResponse;
import com.fsd.admin.vo.AdminPeakModeResponse;
import com.fsd.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/vertical")
@Tag(name = "垂直场景", description = "家纺园区线路、高峰模式、总仓、自动化规则与运营快照")
@SecurityRequirement(name = "adminToken")
public class AdminVerticalController {

    private final VerticalAdminService verticalAdminService;
    private final OpsSnapshotAdminService opsSnapshotAdminService;

    public AdminVerticalController(VerticalAdminService verticalAdminService,
                                   OpsSnapshotAdminService opsSnapshotAdminService) {
        this.verticalAdminService = verticalAdminService;
        this.opsSnapshotAdminService = opsSnapshotAdminService;
    }

    @GetMapping("/routes")
    @Operation(summary = "查询调度线路列表")
    public ApiResponse<List<AdminDispatchRouteResponse>> listRoutes(@RequestParam(required = false) Long parkId,
                                                                    HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(verticalAdminService.listRoutes(parkId));
    }

    @PostMapping("/routes")
    @Operation(summary = "创建调度线路")
    public ApiResponse<AdminDispatchRouteResponse> createRoute(@Valid @RequestBody AdminDispatchRouteUpsertRequest body,
                                                               HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(verticalAdminService.createRoute(body));
    }

    @PutMapping("/routes/{routeId}")
    @Operation(summary = "更新调度线路")
    public ApiResponse<AdminDispatchRouteResponse> updateRoute(@PathVariable Long routeId,
                                                               @Valid @RequestBody AdminDispatchRouteUpsertRequest body,
                                                               HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(verticalAdminService.updateRoute(routeId, body));
    }

    @PostMapping("/routes/{routeId}/toggle-status")
    @Operation(summary = "切换线路启用状态")
    public ApiResponse<AdminDispatchRouteResponse> toggleRoute(@PathVariable Long routeId,
                                                               HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(verticalAdminService.toggleRouteStatus(routeId));
    }

    @GetMapping("/peak-mode")
    @Operation(summary = "获取高峰模式配置")
    public ApiResponse<AdminPeakModeResponse> getPeakMode(@RequestParam Long parkId,
                                                          HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(verticalAdminService.getPeakMode(parkId));
    }

    @PutMapping("/peak-mode")
    @Operation(summary = "更新高峰模式配置")
    public ApiResponse<AdminPeakModeResponse> updatePeakMode(@Valid @RequestBody AdminPeakModeUpsertRequest body,
                                                             HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(verticalAdminService.updatePeakMode(body));
    }

    @GetMapping("/hub-overview")
    @Operation(summary = "获取总仓概览")
    public ApiResponse<AdminHubOverviewResponse> getHubOverview(@RequestParam(required = false) Long parkId,
                                                                  HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(verticalAdminService.getHubOverview(parkId));
    }

    @GetMapping("/ops-snapshot")
    @Operation(summary = "获取运营快照")
    public ApiResponse<AdminOpsSnapshotResponse> getOpsSnapshot(@RequestParam(required = false) Long parkId,
                                                                HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(opsSnapshotAdminService.getSnapshot(parkId));
    }

    @GetMapping("/automation-rules")
    @Operation(summary = "查询自动化规则列表")
    public ApiResponse<List<AdminAutomationRuleResponse>> listRules(@RequestParam(required = false) Long parkId,
                                                                    HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(verticalAdminService.listAutomationRules(parkId));
    }

    @PostMapping("/automation-rules")
    @Operation(summary = "创建自动化规则")
    public ApiResponse<AdminAutomationRuleResponse> createRule(@Valid @RequestBody AdminAutomationRuleUpsertRequest body,
                                                               HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        AdminAuthContext ctx = AdminAuthSupport.fromRequest(request);
        return ApiResponse.success(verticalAdminService.createAutomationRule(body, ctx.getUsername()));
    }

    @PutMapping("/automation-rules/{ruleId}")
    @Operation(summary = "更新自动化规则")
    public ApiResponse<AdminAutomationRuleResponse> updateRule(@PathVariable Long ruleId,
                                                               @Valid @RequestBody AdminAutomationRuleUpsertRequest body,
                                                               HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        AdminAuthContext ctx = AdminAuthSupport.fromRequest(request);
        return ApiResponse.success(verticalAdminService.updateAutomationRule(ruleId, body, ctx.getUsername()));
    }

    @DeleteMapping("/automation-rules/{ruleId}")
    @Operation(summary = "删除自动化规则")
    public ApiResponse<Void> deleteRule(@PathVariable Long ruleId, HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        AdminAuthContext ctx = AdminAuthSupport.fromRequest(request);
        verticalAdminService.deleteAutomationRule(ruleId, ctx.getUsername());
        return ApiResponse.success(null);
    }

    @PostMapping("/automation-rules/{ruleId}/toggle")
    @Operation(summary = "启用/禁用自动化规则")
    public ApiResponse<AdminAutomationRuleResponse> toggleRule(@PathVariable Long ruleId,
                                                               HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        AdminAuthContext ctx = AdminAuthSupport.fromRequest(request);
        return ApiResponse.success(verticalAdminService.toggleAutomationRule(ruleId, ctx.getUsername()));
    }

    @GetMapping("/automation-rules/{ruleId}/audit")
    @Operation(summary = "查询自动化规则审计日志")
    public ApiResponse<List<AdminAutomationRuleAuditResponse>> listRuleAudit(@PathVariable Long ruleId,
                                                                             HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(verticalAdminService.listAutomationRuleAudit(ruleId));
    }
}
