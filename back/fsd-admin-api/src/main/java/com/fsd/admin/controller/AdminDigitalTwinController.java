package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminDigitalTwinSimulateRequest;
import com.fsd.admin.service.DigitalTwinAdminService;
import com.fsd.admin.vo.AdminDigitalTwinSimulateResponse;
import com.fsd.admin.vo.AdminDigitalTwinSnapshotResponse;
import com.fsd.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/digital-twin")
@Tag(name = "数字孪生", description = "园区快照与 what-if 推演")
@SecurityRequirement(name = "adminToken")
public class AdminDigitalTwinController {

    private final DigitalTwinAdminService digitalTwinAdminService;

    public AdminDigitalTwinController(DigitalTwinAdminService digitalTwinAdminService) {
        this.digitalTwinAdminService = digitalTwinAdminService;
    }

    @GetMapping("/snapshot")
    @Operation(summary = "获取园区数字孪生快照", description = "园区内全部车辆、站点与任务的当前估算状态")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回快照"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminDigitalTwinSnapshotResponse> snapshot(@RequestParam(required = false) Long parkId,
                                                                  HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(digitalTwinAdminService.getSnapshot(parkId));
    }

    @PostMapping("/simulate")
    @Operation(summary = "运行 what-if 推演", description = "基于当前园区状态评估场景变更")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回推演结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "推演参数无效"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminDigitalTwinSimulateResponse> simulate(@Valid @RequestBody AdminDigitalTwinSimulateRequest request,
                                                                  HttpServletRequest httpRequest) {
        AdminAuthSupport.requireAuth(httpRequest);
        return ApiResponse.success(digitalTwinAdminService.simulate(request));
    }
}
