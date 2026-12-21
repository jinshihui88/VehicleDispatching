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

/**
 * 管理端接口鉴权拦截器。
 *
 * <p>只拦截 {@code /api/admin/**} 路径，按以下顺序处理：登录、移动下单等可选鉴权路径放行
 * （带 token 时仍尝试绑定身份）→ SSE 流路径放行（由 Controller 用一次性 ticket 校验）→
 * 鉴权关闭时直接放行（有 token 仍绑定）→ 校验 {@code X-Admin-Token} 并绑定用户 →
 * 写操作时拦截 VIEWER 角色。
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    /**
     * 把关闭鉴权的开关限制在显式 JVM 参数之后，避免一个误配的环境变量
     * 在生产环境静默关闭所有 /api/admin/** 接口的认证。
     * 该属性必须在命令行显式设置（-Dfsd.admin.unsafe-no-auth=true），
     * 并且在生产 Spring profile 下运行时会被忽略。
     */
    private static final String UNSAFE_NO_AUTH_PROP = "fsd.admin.unsafe-no-auth";

    private final SecurityProperties securityProperties;
    private final AdminAuthService adminAuthService;

    /**
     * 构造注入安全配置与管理端认证服务。
     *
     * @param securityProperties 安全配置，提供 {@code fsd.security.admin.enabled} 开关
     * @param adminAuthService   管理端认证服务，用于按 token 解析数据库会话
     */
    public AdminAuthInterceptor(SecurityProperties securityProperties, AdminAuthService adminAuthService) {
        this.securityProperties = securityProperties;
        this.adminAuthService = adminAuthService;
    }

    /**
     * 请求预处理：对 {@code /api/admin/**} 执行管理端鉴权与角色校验。
     *
     * <p>非 {@code /api/admin/} 路径直接放行；可选鉴权路径与 SSE 流路径直接放行；
     * 鉴权开启时必须携带有效的 {@code X-Admin-Token}；观察员（VIEWER）不能执行写操作
     * （退出登录、修改密码除外）。
     *
     * @param request  当前 HTTP 请求
     * @param response 当前 HTTP 响应
     * @param handler  被调用的处理器
     * @return 恒为 true（校验不通过时抛出 BusinessException，由全局异常处理器转为对应状态码）
     * @throws BusinessException 缺少 token（ADMIN_AUTH_REQUIRED）、token 无效（ADMIN_AUTH_FAILED）
     *                           或观察员执行写操作（ADMIN_FORBIDDEN）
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

    /**
     * 尝试用 token 解析会话并绑定到请求属性；token 为空或无效时静默返回 false。
     *
     * @param request 当前 HTTP 请求，校验通过后会写入管理员身份属性
     * @param token   请求头中的 X-Admin-Token，可为空
     * @return token 有效且成功绑定用户信息时返回 true，否则返回 false
     */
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

    /**
     * 判断路径是否为无需强制登录的路径；凭证在 Controller 内校验（管理员 token 或 X-Mobile-Api-Key）。
     *
     * <p>包括：登录接口；移动端下单相关接口（POST/GET {@code /api/admin/park/orders}）；
     * 移动端需要的园区、布局、围栏、站点、轨迹、车辆等只读 GET 接口。
     *
     * @param path    请求路径
     * @param request 当前 HTTP 请求，用于判断请求方法
     * @return 属于可选鉴权路径时返回 true
     */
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

    /**
     * 判断是否为 SSE 流路径：EventSource 无法携带 X-Admin-Token Header，
     * 拦截器放行后由 Controller 内通过一次性 ticket 校验。见 AdminStreamController#stream。
     *
     * @param path 请求路径
     * @return 属于 SSE 流路径时返回 true
     */
    private boolean isStreamPath(String path) {
        return "/api/admin/dispatch/stream".equals(path)
                || "/api/admin/fleet/telemetry/stream".equals(path);
    }

    /**
     * 从请求头 {@code X-Admin-Token} 中读取管理端会话令牌。
     *
     * @param request 当前 HTTP 请求
     * @return 令牌字符串，请求头不存在时返回 null
     */
    private static String resolveAdminToken(HttpServletRequest request) {
        return request.getHeader("X-Admin-Token");
    }

    /**
     * 判断路径是否允许只读角色（VIEWER）执行写操作，目前仅退出登录与修改密码两个接口。
     *
     * @param path 请求路径
     * @return 允许 VIEWER 执行写操作时返回 true
     */
    private boolean isViewerWritablePath(String path) {
        return "/api/admin/auth/logout".equals(path)
                || "/api/admin/auth/change-password".equals(path);
    }

    /**
     * 将已认证管理员的身份信息写入请求属性，供后续 Controller/Service 通过
     * {@link AdminAuthSupport} 中的属性名读取。
     *
     * @param request     当前 HTTP 请求
     * @param userId      管理员用户 ID
     * @param username    登录用户名
     * @param displayName 显示名称
     * @param role        角色（VIEWER/OPERATOR/ADMIN）
     */
    private void bindRequest(HttpServletRequest request, Long userId, String username, String displayName, AdminRole role) {
        request.setAttribute(AdminAuthSupport.ADMIN_ROLE_ATTRIBUTE, role.name());
        request.setAttribute(AdminAuthSupport.ADMIN_USER_ID_ATTRIBUTE, userId);
        request.setAttribute(AdminAuthSupport.ADMIN_USERNAME_ATTRIBUTE, username);
        request.setAttribute(AdminAuthSupport.ADMIN_DISPLAY_NAME_ATTRIBUTE, displayName);
    }

    /**
     * 判断 HTTP 方法是否为写操作（POST、PUT、PATCH、DELETE）。
     *
     * @param method HTTP 方法名
     * @return 写操作方法返回 true，GET/HEAD/OPTIONS 等返回 false
     */
    private boolean isWriteMethod(String method) {
        return HttpMethod.POST.matches(method)
                || HttpMethod.PUT.matches(method)
                || HttpMethod.PATCH.matches(method)
                || HttpMethod.DELETE.matches(method);
    }
}
