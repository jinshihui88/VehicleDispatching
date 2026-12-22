package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthContext;
import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminChangePasswordRequest;
import com.fsd.admin.dto.AdminLoginRequest;
import com.fsd.admin.dto.AdminTotpCodeRequest;
import com.fsd.admin.service.AdminAuthService;
import com.fsd.admin.vo.AdminLoginResponse;
import com.fsd.admin.vo.AdminUserResponse;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/auth")
@Tag(name = "管理端认证", description = "登录、登出、密码与 TOTP 双因素认证")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @PostMapping("/login")
    @Operation(summary = "管理员登录", description = "在 `X-Admin-Token` 响应头和响应体中返回会话令牌")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "登录成功"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "凭据无效或缺少 TOTP 验证码")
    })
    public ApiResponse<AdminLoginResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        return ApiResponse.success(adminAuthService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "退出当前会话")
    @SecurityRequirement(name = "adminToken")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "登出成功")
    })
    public ApiResponse<Void> logout(HttpServletRequest request) {
        String token = request.getHeader("X-Admin-Token");
        adminAuthService.logout(token);
        return ApiResponse.success(null);
    }

    @GetMapping("/me")
    @Operation(summary = "当前管理员信息")
    @SecurityRequirement(name = "adminToken")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回策略配置"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminUserResponse> me(HttpServletRequest request) {
        AdminAuthContext context = AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(adminAuthService.getCurrentUser(context.getUserId()));
    }

    @PostMapping("/change-password")
    @Operation(summary = "修改当前用户密码")
    @SecurityRequirement(name = "adminToken")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "密码已修改"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "旧密码错误或新密码强度不足"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<Void> changePassword(@Valid @RequestBody AdminChangePasswordRequest request,
                                            HttpServletRequest httpRequest) {
        AdminAuthContext context = AdminAuthSupport.requireAuth(httpRequest);
        adminAuthService.changePassword(context.getUserId(), request);
        return ApiResponse.success(null);
    }

    @PostMapping("/totp/enroll")
    @Operation(summary = "绑定 TOTP 双因素认证", description = "返回验证器 App 使用的共享密钥与配置 URI")
    @SecurityRequirement(name = "adminToken")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回 TOTP 绑定数据"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<java.util.Map<String, String>> enrollTotp(HttpServletRequest request) {
        AdminAuthContext context = AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(adminAuthService.enrollTotp(context.getUserId()));
    }

    @PostMapping("/totp/enable")
    @Operation(summary = "启用 TOTP 双因素认证", description = "使用验证器 App 的有效验证码校验并激活 TOTP")
    @SecurityRequirement(name = "adminToken")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "TOTP 已启用"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "TOTP 验证码错误"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<Void> enableTotp(@Valid @RequestBody AdminTotpCodeRequest body, HttpServletRequest request) {
        AdminAuthContext context = AdminAuthSupport.requireAuth(request);
        adminAuthService.enableTotp(context.getUserId(), body.getCode());
        return ApiResponse.success(null);
    }

    @PostMapping("/totp/disable")
    @Operation(summary = "关闭 TOTP 双因素认证", description = "提供有效 TOTP 验证码以关闭双因素认证")
    @SecurityRequirement(name = "adminToken")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "TOTP 已关闭"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "TOTP 验证码错误"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<Void> disableTotp(@Valid @RequestBody AdminTotpCodeRequest body, HttpServletRequest request) {
        AdminAuthContext context = AdminAuthSupport.requireAuth(request);
        adminAuthService.disableTotp(context.getUserId(), body.getCode());
        return ApiResponse.success(null);
    }
}
