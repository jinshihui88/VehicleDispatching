package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminUserCreateRequest;
import com.fsd.admin.dto.AdminUserUpdateRequest;
import com.fsd.admin.service.AdminUserService;
import com.fsd.admin.vo.AdminUserResponse;
import com.fsd.common.model.ApiResponse;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@Tag(name = "用户管理", description = "管理端用户与 RBAC 角色")
@SecurityRequirement(name = "adminToken")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    @Operation(summary = "查询管理员用户列表")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回用户列表"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<List<AdminUserResponse>> listUsers(HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(adminUserService.listUsers());
    }

    @PostMapping
    @Operation(summary = "创建管理员用户")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "用户已创建"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败或用户名已被占用"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<AdminUserResponse> createUser(@Valid @RequestBody AdminUserCreateRequest body,
                                                     HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(adminUserService.createUser(body));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "更新管理员用户")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "用户已更新"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<AdminUserResponse> updateUser(@PathVariable Long userId,
                                                       @Valid @RequestBody AdminUserUpdateRequest body,
                                                       HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(adminUserService.updateUser(userId, body));
    }

    @PostMapping("/{userId}/disable")
    @Operation(summary = "禁用管理员用户")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "用户已禁用"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<Void> disableUser(@PathVariable Long userId, HttpServletRequest request) {
        AdminAuthSupport.requireAdmin(request);
        adminUserService.disableUser(userId);
        return ApiResponse.success(null);
    }
}
