package com.fsd.bootstrap.config;

import com.fsd.dispatch.controller.VehicleGatewayAuthContext;
import com.fsd.vehicle.entity.VehicleEntity;
import com.fsd.vehicle.service.VehicleCredentialService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** 车端网关鉴权：校验 X-Vehicle-Code 与 X-Vehicle-Token，写入 {@link VehicleGatewayAuthContext}，请求结束清理防串号。 */
@Component
public class VehicleGatewayAuthInterceptor implements HandlerInterceptor {

    private final SecurityProperties securityProperties;
    private final VehicleCredentialService vehicleCredentialService;

    /** 注入安全配置与车辆凭证服务。 */
    public VehicleGatewayAuthInterceptor(SecurityProperties securityProperties,
                                         VehicleCredentialService vehicleCredentialService) {
        this.securityProperties = securityProperties;
        this.vehicleCredentialService = vehicleCredentialService;
    }

    /**
     * 车端网关身份认证并写入线程上下文；鉴权关闭时仅按 X-Vehicle-Code 绑定。
     * 失败抛 VEHICLE_AUTH_REQUIRED / VEHICLE_AUTH_FAILED。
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

    /** 请求结束后清理线程上下文中的车辆编码，防止线程池复用导致身份串用。 */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        VehicleGatewayAuthContext.clear();
    }
}
