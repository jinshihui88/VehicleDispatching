package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminAssistantRequest;
import com.fsd.admin.service.DispatchAssistantAdminService;
import com.fsd.admin.vo.AdminAssistantResponse;
import com.fsd.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/assistant")
@Tag(name = "指令助手", description = "基于规则的语音/文本指令解析")
@SecurityRequirement(name = "adminToken")
public class AdminDispatchAssistantController {

    private final DispatchAssistantAdminService dispatchAssistantAdminService;

    public AdminDispatchAssistantController(DispatchAssistantAdminService dispatchAssistantAdminService) {
        this.dispatchAssistantAdminService = dispatchAssistantAdminService;
    }

    @PostMapping("/interpret")
    @Operation(summary = "解析调度指令", description = "把自然语言或简写指令解析为结构化调度动作")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回指令解析结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "无法识别的指令"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminAssistantResponse> interpret(@Valid @RequestBody AdminAssistantRequest request,
                                                        HttpServletRequest httpRequest) {
        AdminAuthSupport.requireAuth(httpRequest);
        return ApiResponse.success(dispatchAssistantAdminService.interpret(request));
    }
}
