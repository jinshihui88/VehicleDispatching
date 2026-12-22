package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.service.DispatchAssistantService;
import com.fsd.admin.vo.AdminAssistantBriefingResponse;
import com.fsd.admin.vo.AdminAssistantDecisionExplanationResponse;
import com.fsd.admin.vo.AdminAssistantDigestResponse;
import com.fsd.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * P2-1：只读调度助手端点。
 *
 * <p>只有 GET——派车/重派/阈值修改是确定性操作，助手层永远不提供（面试路线图 P2-1 第 4 条）。
 * 数据口径与运营分析同源（见 {@link DispatchAssistantService}）。
 */
@RestController
@RequestMapping("/admin/assistant")
@Tag(name = "调度助手", description = "只读调度助手（运营简报 / 决策解释 / 运营摘要）")
@SecurityRequirement(name = "Authorization")
public class AdminAssistantController {

    private final DispatchAssistantService dispatchAssistantService;

    public AdminAssistantController(DispatchAssistantService dispatchAssistantService) {
        this.dispatchAssistantService = dispatchAssistantService;
    }

    @GetMapping("/briefing")
    @Operation(summary = "运营简报", description = "车队指标、预测可用性、快照统计与异常概览")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回运营简报"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAssistantBriefingResponse> briefing(
            @RequestParam(defaultValue = "week") String period,
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(dispatchAssistantService.getBriefing(period, parkId));
    }

    @GetMapping("/decisions/{orderId}")
    @Operation(summary = "决策解释", description = "确定性解释订单为何按当时方式派单")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回决策解释"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAssistantDecisionExplanationResponse> explain(
            @PathVariable Long orderId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(dispatchAssistantService.explainDecision(orderId));
    }

    @GetMapping("/digest")
    @Operation(summary = "每日运营摘要", description = "异常摘要与每日运营摘要")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回运营摘要"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAssistantDigestResponse> digest(
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(dispatchAssistantService.getDigest(date, parkId));
    }
}
