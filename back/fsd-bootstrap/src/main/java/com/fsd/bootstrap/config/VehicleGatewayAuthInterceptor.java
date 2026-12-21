package com.fsd.bootstrap.config;

import com.fsd.dispatch.controller.VehicleGatewayAuthContext;
import com.fsd.vehicle.entity.VehicleEntity;
import com.fsd.vehicle.service.VehicleCredentialService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 车端网关接口鉴权拦截器。
 *
 * <p>拦截 {@code /api/vehicle-gateway/**} 路径：开启鉴权时校验请求头
 * {@code X-Vehicle-Code} 与 {@code X-Vehicle-Token} 对应的车辆凭证，
 * 并把认证通过的车辆编码写入 {@link VehicleGatewayAuthContext}（线程级上下文），
 * 供 Controller 识别当前上报车辆；请求结束后清理该上下文，避免线程复用造成串号。
 */
@Component
public class VehicleGatewayAuthInterceptor implements HandlerInterceptor {

    private final SecurityProperties securityProperties;
    private final VehicleCredentialService vehicleCredentialService;

    /**
     * 构造注入安全配置与车辆凭证服务。
     *
     * @param securityProperties       安全配置，提供 {@code fsd.security.vehicle-gateway.enabled} 开关
     * @param vehicleCredentialService 车辆凭证服务，用于校验车辆编码与 API Key
     */
    public VehicleGatewayAuthInterceptor(SecurityProperties securityProperties,
                                         VehicleCredentialService vehicleCredentialService) {
        this.securityProperties = securityProperties;
        this.vehicleCredentialService = vehicleCredentialService;
    }

    /**
     * 请求预处理：对车端网关请求执行车辆身份认证，并把车辆编码写入线程上下文。
     *
     * <p>鉴权关闭时不做凭证校验，仅在请求头带有 {@code X-Vehicle-Code} 时写入上下文；
     * 鉴权开启时必须同时提供 {@code X-Vehicle-Code} 与 {@code X-Vehicle-Token}，
     * 校验失败由 {@code VehicleCredentialService.authenticate} 抛出 BusinessException。
     *
     * @param request  当前 HTTP 请求
     * @param response 当前 HTTP 响应
     * @param handler  被调用的处理器
     * @return 恒为 true（认证失败时抛异常，由全局异常处理器返回对应错误）
     * @throws com.fsd.common.exception.BusinessException 缺少凭证（VEHICLE_AUTH_REQUIRED）
     *                                                    或凭证无效（VEHICLE_AUTH_FAILED）
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!securityProperties.getVehicleGateway().isEnabled()) {
            String vehicleCode = request.getHeader("X-Vehicle-Code");
            if (vehicleCode != null && !vehicleCode.isBlank()) {
                VehicleGatewayAuthContext.setVehicleCode(vehicleCode);
            }
            return true;
        }
        String vehicleCode = request.getHeader("X-Vehicle-Code");
        String apiKey = request.getHeader("X-Vehicle-Token");
        VehicleEntity vehicle = vehicleCredentialService.authenticate(vehicleCode, apiKey);
        VehicleGatewayAuthContext.setVehicleCode(vehicle.getVehicleCode());
        return true;
    }

    /**
     * 请求完成（含异常）后清理线程上下文中的车辆编码，防止线程池复用导致车辆身份串用。
     *
     * @param request  当前 HTTP 请求
     * @param response 当前 HTTP 响应
     * @param handler  被调用的处理器
     * @param ex       处理过程中抛出的异常，正常结束时为 null
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        VehicleGatewayAuthContext.clear();
    }
}
