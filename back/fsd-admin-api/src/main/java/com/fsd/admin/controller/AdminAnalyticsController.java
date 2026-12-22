package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAction;
import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.auth.AdminPermissionService;
import com.fsd.admin.auth.AdminResource;
import com.fsd.admin.service.AnalyticsAdminService;
import com.fsd.admin.vo.AdminPeakCompareResponse;
import com.fsd.admin.vo.AdminAnalyticsChainKpiResponse;
import com.fsd.admin.vo.AdminAnalyticsChargingOverviewResponse;
import com.fsd.admin.vo.AdminAnalyticsDailySummaryResponse;
import com.fsd.admin.vo.AdminAnalyticsEfficiencyResponse;
import com.fsd.admin.vo.AdminAnalyticsEnergyForecastResponse;
import com.fsd.admin.vo.AdminAnalyticsExceptionResponse;
import com.fsd.admin.vo.AdminAnalyticsParkCompareItem;
import com.fsd.admin.vo.AdminAnalyticsStationHourResponse;
import java.util.List;
import com.fsd.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/analytics")
@Tag(name = "运营分析", description = "效率、KPI、高峰对比与报表导出")
@SecurityRequirement(name = "adminToken")
public class AdminAnalyticsController {

    private final AnalyticsAdminService analyticsAdminService;
    private final AdminPermissionService adminPermissionService;

    public AdminAnalyticsController(AnalyticsAdminService analyticsAdminService,
                                    AdminPermissionService adminPermissionService) {
        this.analyticsAdminService = analyticsAdminService;
        this.adminPermissionService = adminPermissionService;
    }

    @GetMapping("/efficiency")
    @Operation(summary = "效率指标", description = "按周期统计任务完成率、平均耗时与利用率")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回效率数据"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAnalyticsEfficiencyResponse> efficiency(
            @RequestParam(defaultValue = "week") String period,
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(analyticsAdminService.getEfficiency(period, parkId));
    }

    @GetMapping("/station-hourly")
    @Operation(summary = "站点分时段需求", description = "P1-1：按取货站点与一天中的小时聚合的订单需求")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回站点分时段需求"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAnalyticsStationHourResponse> stationHourly(
            @RequestParam(defaultValue = "week") String period,
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(analyticsAdminService.getStationHourlyDemand(period, parkId));
    }

    @GetMapping("/exceptions")
    @Operation(summary = "异常分析", description = "异常数量、趋势与严重级别分布")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回异常分析"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAnalyticsExceptionResponse> exceptions(
            @RequestParam(defaultValue = "week") String period,
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(analyticsAdminService.getExceptionAnalysis(period, parkId));
    }

    @GetMapping("/daily-summary")
    @Operation(summary = "每日汇总", description = "单日汇总指标")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回每日汇总"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAnalyticsDailySummaryResponse> dailySummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(analyticsAdminService.getDailySummary(date, parkId));
    }

    @GetMapping("/charging")
    @Operation(summary = "充电概览", description = "充电桩利用率与会话统计")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回充电概览"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAnalyticsChargingOverviewResponse> chargingOverview(
            @RequestParam(required = false) Long parkId, HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(parkId == null
                ? analyticsAdminService.getChargingOverview()
                : analyticsAdminService.getChargingOverview(parkId));
    }

    public ApiResponse<AdminAnalyticsChargingOverviewResponse> chargingOverview(HttpServletRequest request) {
        return chargingOverview(null, request);
    }

    @GetMapping("/park-comparison")
    @Operation(summary = "跨园区对比", description = "所有园区效率指标并排对比")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回对比数据"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<List<AdminAnalyticsParkCompareItem>> parkComparison(
            @RequestParam(defaultValue = "week") String period,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(analyticsAdminService.getParkComparison(period));
    }

    @GetMapping("/chain-kpi")
    @Operation(summary = "调度链条 KPI", description = "端到端调度链条关键绩效指标")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回链条 KPI"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAnalyticsChainKpiResponse> chainKpi(
            @RequestParam(defaultValue = "week") String period,
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(analyticsAdminService.getChainKpi(period, parkId));
    }

    @GetMapping("/peak-compare")
    @Operation(summary = "高峰时段对比", description = "对比高峰与平峰时段指标")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回高峰对比"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminPeakCompareResponse> peakCompare(
            @RequestParam(defaultValue = "week") String period,
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(analyticsAdminService.getPeakCompare(period, parkId));
    }

    @GetMapping("/energy-forecast")
    @Operation(summary = "补能需求预测",
            description = "按站点返回只读的 24 小时补能需求曲线（ALG-FC），带数据过期标记")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回预测曲线"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAnalyticsEnergyForecastResponse> energyForecast(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(analyticsAdminService.getEnergyForecast(date, parkId));
    }

    @GetMapping("/export/pdf")
    @Operation(summary = "导出日报为 PDF")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回 PDF 文件"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public void exportPdf(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                          @RequestParam(required = false) Long parkId,
                          HttpServletRequest httpRequest,
                          HttpServletResponse response) throws IOException {
        AdminAuthSupport.requireAuth(httpRequest);
        byte[] pdf = analyticsAdminService.exportPdf(date, parkId);
        String filename = "daily-report-" + (date == null ? LocalDate.now() : date) + ".pdf";
        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        response.getOutputStream().write(pdf);
    }

    @GetMapping("/export/csv")
    @Operation(summary = "导出分析数据集为 CSV")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回 CSV 文件"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public void exportCsv(@RequestParam String dataset,
                          @RequestParam(defaultValue = "week") String period,
                          @RequestParam(required = false) Long parkId,
                          HttpServletRequest httpRequest,
                          HttpServletResponse response) throws IOException {
        adminPermissionService.check(httpRequest, AdminResource.ANALYTICS_EXPORT, AdminAction.EXECUTE);
        String csv = analyticsAdminService.exportCsv(dataset, period, parkId);
        String filename = dataset + "-" + period + ".csv";
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        response.getWriter().write(csv);
    }
}
