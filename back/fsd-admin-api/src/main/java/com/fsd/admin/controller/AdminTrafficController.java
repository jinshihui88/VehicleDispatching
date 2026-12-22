package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminTrafficPauseZoneRequest;
import com.fsd.admin.service.TrafficAdminService;
import com.fsd.admin.vo.AdminTrafficPauseZoneResponse;
import com.fsd.admin.vo.AdminTrafficSegmentImpactResponse;
import com.fsd.admin.vo.AdminTrafficSegmentResponse;
import com.fsd.admin.vo.AdminTrafficSummaryResponse;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/traffic")
@Tag(name = "交通管制", description = "拥堵总览、路段控制与暂停区")
@SecurityRequirement(name = "adminToken")
public class AdminTrafficController {

    private final TrafficAdminService trafficAdminService;

    public AdminTrafficController(TrafficAdminService trafficAdminService) {
        this.trafficAdminService = trafficAdminService;
    }

    @GetMapping("/overview")
    @Operation(summary = "路段交通总览")
    public ApiResponse<List<AdminTrafficSegmentResponse>> overview(@RequestParam(required = false) Long parkId,
                                                                   HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(trafficAdminService.getTrafficOverview(parkId));
    }

    @GetMapping("/summary")
    @Operation(summary = "交通汇总")
    public ApiResponse<AdminTrafficSummaryResponse> summary(@RequestParam(required = false) Long parkId, HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(trafficAdminService.getSummary(parkId));
    }

    @PostMapping("/refresh-congestion")
    @Operation(summary = "刷新拥堵数据")
    public ApiResponse<Void> refresh(@RequestParam(required = false) Long parkId, HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        trafficAdminService.refreshCongestion(parkId);
        return ApiResponse.success(null);
    }

    @GetMapping("/segments/{segmentId}/impact")
    @Operation(summary = "获取路段影响分析")
    public ApiResponse<AdminTrafficSegmentImpactResponse> segmentImpact(@PathVariable Long segmentId,
                                                                      HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(trafficAdminService.getSegmentImpact(segmentId));
    }

    @PostMapping("/segments/{segmentId}/disable")
    @Operation(summary = "禁用路段")
    public ApiResponse<AdminTrafficSegmentResponse> disableSegment(@PathVariable Long segmentId,
                                                                   HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(trafficAdminService.disableSegment(segmentId));
    }

    @PostMapping("/segments/{segmentId}/downgrade-congestion")
    @Operation(summary = "降低路段拥堵等级")
    public ApiResponse<AdminTrafficSegmentResponse> downgradeCongestion(@PathVariable Long segmentId,
                                                                          HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(trafficAdminService.downgradeCongestion(segmentId));
    }

    @GetMapping("/pause-zones")
    @Operation(summary = "查询交通管制暂停区")
    public ApiResponse<List<AdminTrafficPauseZoneResponse>> listPauseZones(@RequestParam(required = false) Long parkId,
                                                                           HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(trafficAdminService.listPauseZones(parkId));
    }

    @PostMapping("/pause-zones")
    @Operation(summary = "新增交通管制暂停区")
    public ApiResponse<AdminTrafficPauseZoneResponse> addPauseZone(@Valid @RequestBody AdminTrafficPauseZoneRequest body,
                                                                   HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(trafficAdminService.addPauseZone(body));
    }

    @DeleteMapping("/pause-zones")
    @Operation(summary = "清空交通管制暂停区")
    public ApiResponse<Void> clearPauseZones(@RequestParam(required = false) Long parkId,
                                             HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        trafficAdminService.clearPauseZones(parkId);
        return ApiResponse.success(null);
    }
}
