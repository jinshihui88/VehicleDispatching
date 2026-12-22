package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.service.GlobalSearchAdminService;
import com.fsd.admin.vo.AdminGlobalSearchResponse;
import com.fsd.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/search")
@Tag(name = "全局搜索", description = "面向管理控制台的跨实体关键字搜索")
@SecurityRequirement(name = "adminToken")
public class AdminGlobalSearchController {

    private final GlobalSearchAdminService globalSearchAdminService;

    public AdminGlobalSearchController(GlobalSearchAdminService globalSearchAdminService) {
        this.globalSearchAdminService = globalSearchAdminService;
    }

    @GetMapping
    @Operation(summary = "全局关键字搜索", description = "跨订单、任务、车辆与异常搜索")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回搜索结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminGlobalSearchResponse> search(@RequestParam String keyword,
                                                        @RequestParam(defaultValue = "20") int limit,
                                                        @RequestParam(required = false) Long parkId,
                                                        HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(globalSearchAdminService.search(keyword, limit, parkId));
    }
}
