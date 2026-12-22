package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthContext;
import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminVehicleMaintenanceUpsertRequest;
import com.fsd.admin.dto.AdminVehicleUpsertRequest;
import com.fsd.admin.service.VehicleAdminManageService;
import com.fsd.admin.service.VehicleHealthAdminService;
import com.fsd.admin.service.VehicleTrajectoryAdminService;
import com.fsd.admin.vo.AdminTrajectoryDwellResponse;
import com.fsd.admin.vo.AdminTrajectoryPointResponse;
import com.fsd.admin.vo.AdminVehicleHealthResponse;
import com.fsd.admin.vo.AdminVehicleCredentialResponse;
import com.fsd.admin.vo.AdminVehicleMaintenanceResponse;
import com.fsd.common.model.ApiResponse;
import com.fsd.vehicle.vo.VehicleAdminDetailResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin/vehicles/manage")
@Tag(name = "车辆管理", description = "车辆 CRUD、凭证、维保、健康与轨迹")
@SecurityRequirement(name = "adminToken")
public class AdminVehicleManageController {

    private final VehicleAdminManageService vehicleAdminManageService;
    private final VehicleHealthAdminService vehicleHealthAdminService;
    private final VehicleTrajectoryAdminService vehicleTrajectoryAdminService;

    public AdminVehicleManageController(VehicleAdminManageService vehicleAdminManageService,
                                        VehicleHealthAdminService vehicleHealthAdminService,
                                        VehicleTrajectoryAdminService vehicleTrajectoryAdminService) {
        this.vehicleAdminManageService = vehicleAdminManageService;
        this.vehicleHealthAdminService = vehicleHealthAdminService;
        this.vehicleTrajectoryAdminService = vehicleTrajectoryAdminService;
    }

    @PostMapping
    @Operation(summary = "创建车辆")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "车辆已创建"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<VehicleAdminDetailResponse> createVehicle(@Valid @RequestBody AdminVehicleUpsertRequest body,
                                                                 HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(vehicleAdminManageService.createVehicle(body));
    }

    @PutMapping("/{vehicleId}")
    @Operation(summary = "更新车辆")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "车辆已更新"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<VehicleAdminDetailResponse> updateVehicle(@PathVariable Long vehicleId,
                                                                 @Valid @RequestBody AdminVehicleUpsertRequest body,
                                                                 HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(vehicleAdminManageService.updateVehicle(vehicleId, body));
    }

    @PostMapping("/{vehicleId}/disable")
    @Operation(summary = "禁用车辆")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "车辆已禁用"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<Void> disableVehicle(@PathVariable Long vehicleId, HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        vehicleAdminManageService.disableVehicle(vehicleId);
        return ApiResponse.success(null);
    }

    @GetMapping("/{vehicleId}/credentials")
    @Operation(summary = "查询车辆凭证列表")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回凭证列表"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<List<AdminVehicleCredentialResponse>> listCredentials(@PathVariable Long vehicleId,
                                                                             HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(vehicleAdminManageService.listCredentials(vehicleId));
    }

    @PostMapping("/{vehicleId}/credentials")
    @Operation(summary = "创建车辆凭证")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "凭证已创建"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<AdminVehicleCredentialResponse> createCredential(@PathVariable Long vehicleId,
                                                                          HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(vehicleAdminManageService.createCredential(vehicleId));
    }

    @PostMapping("/credentials/{credentialId}/disable")
    @Operation(summary = "禁用车辆凭证")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "凭证已禁用"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<Void> disableCredential(@PathVariable Long credentialId, HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        vehicleAdminManageService.disableCredential(credentialId);
        return ApiResponse.success(null);
    }

    @GetMapping("/{vehicleId}/maintenance")
    @Operation(summary = "查询车辆维保记录")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回维保记录"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<List<AdminVehicleMaintenanceResponse>> listMaintenance(@PathVariable Long vehicleId,
                                                                              HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(vehicleAdminManageService.listMaintenanceRecords(vehicleId));
    }

    @PostMapping("/maintenance")
    @Operation(summary = "创建维保记录")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "记录已创建"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<AdminVehicleMaintenanceResponse> createMaintenance(
            @Valid @RequestBody AdminVehicleMaintenanceUpsertRequest body,
            HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        AdminAuthContext context = AdminAuthSupport.requireAuth(request);
        String operatorName = context.getDisplayName() != null ? context.getDisplayName() : context.getUsername();
        return ApiResponse.success(vehicleAdminManageService.createMaintenanceRecord(body, operatorName));
    }

    @GetMapping("/{vehicleId}/health")
    @Operation(summary = "车辆健康状态")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回健康状态"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<AdminVehicleHealthResponse> health(@PathVariable Long vehicleId, HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(vehicleHealthAdminService.getHealth(vehicleId));
    }

    @GetMapping("/{vehicleId}/trajectory")
    @Operation(summary = "车辆轨迹", description = "历史位置轨迹，可按时间范围与来源过滤")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回轨迹数据"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<List<AdminTrajectoryPointResponse>> trajectory(@PathVariable Long vehicleId,
                                                                      @RequestParam(required = false) String source,
                                                                      @RequestParam(required = false)
                                                                      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                                      LocalDateTime from,
                                                                      @RequestParam(required = false)
                                                                      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                                      LocalDateTime to,
                                                                      HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(vehicleTrajectoryAdminService.getTrajectory(vehicleId, from, to, source));
    }

    @GetMapping("/{vehicleId}/trajectory/dwell")
    @Operation(summary = "车辆停留点", description = "车辆长时间停留的位置")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回停留点"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<List<AdminTrajectoryDwellResponse>> dwellPoints(@PathVariable Long vehicleId,
                                                                       @RequestParam(required = false)
                                                                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                                       LocalDateTime from,
                                                                       @RequestParam(required = false)
                                                                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                                       LocalDateTime to,
                                                                       HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(vehicleTrajectoryAdminService.getDwellPoints(vehicleId, from, to));
    }
}
