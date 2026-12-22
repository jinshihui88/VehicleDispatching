package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminOperateLogQueryRequest;
import com.fsd.admin.service.OperateLogAdminService;
import com.fsd.admin.vo.AdminOperateLogResponse;
import com.fsd.common.model.ApiResponse;
import com.fsd.common.model.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/operate-logs")
@Tag(name = "操作日志", description = "审计轨迹查询与导出")
@SecurityRequirement(name = "adminToken")
public class AdminOperateLogController {

    private final OperateLogAdminService operateLogAdminService;

    public AdminOperateLogController(OperateLogAdminService operateLogAdminService) {
        this.operateLogAdminService = operateLogAdminService;
    }

    @PostMapping("/query")
    @Operation(summary = "分页查询操作日志")
    public ApiResponse<PageResponse<AdminOperateLogResponse>> queryLogs(
            @RequestBody AdminOperateLogQueryRequest request,
            HttpServletRequest httpRequest) {
        AdminAuthSupport.requireAdmin(httpRequest);
        return ApiResponse.success(operateLogAdminService.queryLogs(request));
    }

    @GetMapping("/tasks/{taskId}")
    @Operation(summary = "按任务查询操作日志")
    public ApiResponse<List<AdminOperateLogResponse>> listByTask(@PathVariable Long taskId,
                                                                 @RequestParam(required = false) Long parkId,
                                                                 HttpServletRequest httpRequest) {
        AdminAuthSupport.requireAdmin(httpRequest);
        return ApiResponse.success(parkId == null
                ? operateLogAdminService.listByTaskId(taskId)
                : operateLogAdminService.listByTaskId(taskId, parkId));
    }

    @GetMapping("/vehicles/{vehicleId}")
    @Operation(summary = "按车辆查询操作日志")
    public ApiResponse<List<AdminOperateLogResponse>> listByVehicle(@PathVariable Long vehicleId,
                                                                    @RequestParam(required = false) Long parkId,
                                                                    HttpServletRequest httpRequest) {
        AdminAuthSupport.requireAdmin(httpRequest);
        return ApiResponse.success(parkId == null
                ? operateLogAdminService.listByVehicleId(vehicleId)
                : operateLogAdminService.listByVehicleId(vehicleId, parkId));
    }

    @PostMapping("/export")
    @Operation(summary = "导出操作日志为 CSV")
    public ApiResponse<String> exportCsv(@RequestBody AdminOperateLogQueryRequest request,
                                         HttpServletRequest httpRequest) {
        AdminAuthSupport.requireAdmin(httpRequest);
        return ApiResponse.success(operateLogAdminService.exportCsv(request));
    }
}
