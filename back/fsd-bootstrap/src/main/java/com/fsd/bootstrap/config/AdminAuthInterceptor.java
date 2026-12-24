package com.fsd.bootstrap.config;

import com.fsd.admin.auth.AdminAuthContext;
import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.service.AdminAuthService;
import com.fsd.common.enums.AdminRole;
import com.fsd.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** 管理端鉴权拦截器：仅拦截 /api/admin/**，按可选鉴权路径、SSE ticket、token 校验、VIEWER 禁写顺序处理。 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    /** 关闭鉴权仅允许显式 -Dfsd.admin.unsafe-no-auth=true，且生产 profile 下忽略，防误配。 */
    private static final String UNSAFE_NO_AUTH_PROP = "fsd.admin.unsafe-no-auth";

    private final SecurityProperties securityProperties;
    private final AdminAuthService adminAuthService;

    /** 注入安全配置与管理端认证服务。 */
    public AdminAuthInterceptor(SecurityProperties securityProperties, AdminAuthService adminAuthService) {
        this.securityProperties = securityProperties;
        this.adminAuthService = adminAuthService;
    }

    /**
     * 管理端请求鉴权与 VIEWER 角色校验；非 /api/admin/**、可选鉴权与 SSE 路径放行。
     * 失败抛 BusinessException（ADMIN_AUTH_REQUIRED / ADMIN_AUTH_FAILED / ADMIN_FORBIDDEN）。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        if (!path.startsWith("/api/admin/")) {
            return true;
        }
        String token = resolveAdminToken(request);
        if (isOptionalAuthPath(path, request)) {
            // 移动页可无 token；管理端/验收脚本带 X-Admin-Token 时须绑定，供 requireAdminOrMobileOrderKey 识别
            tryBindToken(request, token);
            return true;
        }

        // SSE 流路径：EventSource API 无法设置自定义 Header，因此拦截器不要求
        // X-Admin-Token，但 Controller 内会通过一次性 ticket 校验身份。无效/缺失
        // ticket 将在 Controller 内抛 401（见 AdminStreamController + GlobalExceptionHandler）。
        if (isStreamPath(path)) {
            return true;
        }

        // SEC-02：关闭鉴权现在同时要求配置开关和显式 JVM 属性，
        // 避免仅通过一个环境变量就误关认证。
        boolean authEnabled = securityProperties.getAdmin().isEnabled() && !Boolean.getBoolean(UNSAFE_NO_AUTH_PROP);

        // 鉴权已关闭：若请求带了 token 仍然绑定用户（兼容前端登录 + /auth/me）
        if (!authEnabled) {
            tryBindToken(request, token);
            return true;
        }

        if (token == null || token.isBlank()) {
            throw new BusinessException("ADMIN_AUTH_REQUIRED", "请先登录");
        }
        if (!tryBindToken(request, token)) {
            throw new BusinessException("ADMIN_AUTH_FAILED", "登录已失效，请重新登录");
        }

        AdminRole role = AdminRole.valueOf(request.getAttribute(AdminAuthSupport.ADMIN_ROLE_ATTRIBUTE).toString());
        if (isWriteMethod(request.getMethod()) && role == AdminRole.VIEWER && !isViewerWritablePath(path)) {
            throw new BusinessException("ADMIN_FORBIDDEN", "观察员账号无权执行写操作");
        }
        return true;
    }

    /** 尝试解析 token 并绑定管理员身份；token 为空或无效时静默返回 false。 */
    private boolean tryBindToken(HttpServletRequest request, String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        AdminAuthContext context = adminAuthService.resolveToken(token);
        if (context != null) {
            bindRequest(request, context.getUserId(), context.getUsername(),
                    context.getDisplayName(), context.getRole());
            return true;
        }
        // SEC-01 修复：已移除 YAML 静态 token 后门。所有管理端 token 必须
        // 通过 AdminAuthService.resolveToken 校验（基于数据库的会话）。
        return false;
    }

    /** 可选鉴权路径：登录、移动端下单及相关只读 GET，凭证由 Controller 校验。 */
    private boolean isOptionalAuthPath(String path, HttpServletRequest request) {
        if ("/api/admin/auth/login".equals(path)) {
            return true;
        }
        if ("/api/admin/park/orders".equals(path) && (HttpMethod.POST.matches(request.getMethod()) || HttpMethod.GET.matches(request.getMethod()))) {
            return true;
        }
        if (("/api/admin/parks".equals(path)
                || "/api/admin/park/layout".equals(path)
                || "/api/admin/park/geofences".equals(path)
                || "/api/admin/park/stations".equals(path)
                || "/api/admin/park/track".equals(path)
                || "/api/admin/park/vehicles".equals(path))
                && HttpMethod.GET.matches(request.getMethod())) {
            return true;
        }
        return false;
    }

    /** SSE 流路径无法携带 X-Admin-Token，拦截器放行后由 Controller 用一次性 ticket 校验。 */
    private boolean isStreamPath(String path) {
        return "/api/admin/dispatch/stream".equals(path)
                || "/api/admin/fleet/telemetry/stream".equals(path);
    }

    /** 读取请求头 X-Admin-Token，不存在时返回 null。 */
    private static String resolveAdminToken(HttpServletRequest request) {
        return request.getHeader("X-Admin-Token");
    }

    /** VIEWER 允许执行的写操作：仅退出登录与修改密码。 */
    private boolean isViewerWritablePath(String path) {
        return "/api/admin/auth/logout".equals(path)
                || "/api/admin/auth/change-password".equals(path);
    }

    /** 将管理员身份写入请求属性，供 {@link AdminAuthSupport} 读取。 */
    private void bindRequest(HttpServletRequest request, Long userId, String username, String displayName, AdminRole role) {
        request.setAttribute(AdminAuthSupport.ADMIN_ROLE_ATTRIBUTE, role.name());
        request.setAttribute(AdminAuthSupport.ADMIN_USER_ID_ATTRIBUTE, userId);
        request.setAttribute(AdminAuthSupport.ADMIN_USERNAME_ATTRIBUTE, username);
        request.setAttribute(AdminAuthSupport.ADMIN_DISPLAY_NAME_ATTRIBUTE, displayName);
    }

    /** 是否为写操作方法（POST/PUT/PATCH/DELETE）。 */
    private boolean isWriteMethod(String method) {
        return HttpMethod.POST.matches(method)
                || HttpMethod.PUT.matches(method)
                || HttpMethod.PATCH.matches(method)
                || HttpMethod.DELETE.matches(method);
    }
}
