package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminReportScheduleUpsertRequest;
import com.fsd.admin.service.ReportScheduleAdminService;
import com.fsd.admin.vo.AdminReportScheduleResponse;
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
@RequestMapping("/api/admin/report-schedules")
@Tag(name = "定时报表", description = "定时分析报表邮件投递")
@SecurityRequirement(name = "adminToken")
public class AdminReportScheduleController {

    private final ReportScheduleAdminService reportScheduleAdminService;

    public AdminReportScheduleController(ReportScheduleAdminService reportScheduleAdminService) {
        this.reportScheduleAdminService = reportScheduleAdminService;
    }

    @GetMapping
    @Operation(summary = "查询定时报表列表")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回定时报表列表"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<List<AdminReportScheduleResponse>> list(
            @RequestParam(required = false) Long parkId, HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(parkId == null
                ? reportScheduleAdminService.list()
                : reportScheduleAdminService.list(parkId));
    }

    public ApiResponse<List<AdminReportScheduleResponse>> list(HttpServletRequest request) {
        return list(null, request);
    }

    @PostMapping
    @Operation(summary = "创建或更新定时报表")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "定时报表已保存"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<AdminReportScheduleResponse> upsert(@Valid @RequestBody AdminReportScheduleUpsertRequest body,
                                                           @RequestParam(required = false) Long parkId,
                                                           HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(parkId == null
                ? reportScheduleAdminService.upsert(body)
                : reportScheduleAdminService.upsert(body, parkId));
    }

    public ApiResponse<AdminReportScheduleResponse> upsert(@Valid @RequestBody AdminReportScheduleUpsertRequest body,
                                                           HttpServletRequest request) {
        return upsert(body, null, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除定时报表")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "定时报表已删除"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<Void> delete(@PathVariable Long id,
                                    @RequestParam(required = false) Long parkId,
                                    HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        if (parkId == null) {
            reportScheduleAdminService.delete(id);
        } else {
            reportScheduleAdminService.delete(id, parkId);
        }
        return ApiResponse.success(null);
    }

    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        return delete(id, null, request);
    }
}
