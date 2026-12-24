package com.fsd.dispatch.service;

import com.fsd.vehicle.entity.VehicleEntity;
import java.math.BigDecimal;

public interface GeofenceBreachService {

    void evaluateVehiclePosition(Long parkId, VehicleEntity vehicle, BigDecimal longitude, BigDecimal latitude);

    /** 检查车辆是否在允许运行范围内；@return true 表示在范围内。 */
    boolean isWithinAllowedArea(Long vehicleId, BigDecimal longitude, BigDecimal latitude);
}
